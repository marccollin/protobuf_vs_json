import bench.proto.ProvisionRequest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;

import java.io.ByteArrayOutputStream;
import java.util.zip.GZIPOutputStream;

/**
 * Compares protobuf (generated classes) and JSON encodings of ProvisionData.
 * Both formats go through the same path: ProvisionData -> bytes -> ProvisionData.
 * The last section times the generated protobuf message alone (no copying from ProvisionData).
 */
public class ProvisionMessageBenchmark {

  private static final int WARMUP = 50_000;
  private static final int ITERATIONS = 500_000;

  public static void main(String[] args) throws Exception {
    ProvisionProtoMapper protoMapper = new ProvisionProtoMapper();
    ObjectMapper json = new ObjectMapper()
        .setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);

    for (int pairs : new int[] {1, 5, 20}) {
      ProvisionData data = ProvisionData.sample(pairs);

      byte[] protoBytes = protoMapper.toBytes(data);
      byte[] jsonBytes = json.writeValueAsBytes(data);

      String expected = json.writeValueAsString(data);
      if (!expected.equals(json.writeValueAsString(protoMapper.fromBytes(protoBytes)))
          || !expected.equals(json.writeValueAsString(
              json.readValue(jsonBytes, ProvisionData.class)))) {
        throw new IllegalStateException("round trip mismatch");
      }

      System.out.println("=== " + pairs + " auth + " + pairs + " gateway (" + (pairs * 2)
          + " equipments) ===");
      System.out.printf("%-10s %8s %12s%n", "format", "bytes", "gzip bytes");
      System.out.printf("%-10s %8d %12d%n", "protobuf", protoBytes.length, gzip(protoBytes).length);
      System.out.printf("%-10s %8d %12d%n", "json", jsonBytes.length, gzip(jsonBytes).length);
      System.out.printf("protobuf is %.1f%% smaller than json (raw)%n",
          100.0 * (jsonBytes.length - protoBytes.length) / jsonBytes.length);

      ProvisionRequest message = protoMapper.toProto(data);

      System.out.printf("%-34s %10s %10s %8s%n", "avg ns/op", "protobuf", "json", "speedup");
      row("serialize (object -> bytes)",
          time(() -> protoMapper.toBytes(data)), time(() -> json.writeValueAsBytes(data)));
      row("deserialize (bytes -> object)",
          time(() -> protoMapper.fromBytes(protoBytes)),
          time(() -> json.readValue(jsonBytes, ProvisionData.class)));
      row("serialize (message only)",
          time(() -> message.toByteArray()), time(() -> json.writeValueAsBytes(data)));
      // Fair end-to-end case: each side builds its own structure from the same raw values,
      // then encodes it (protobuf: builder -> bytes, json: plain object -> bytes).
      row("build + serialize (raw values)",
          time(() -> ProvisionProtoMapper.sampleProto(pairs).toByteArray()),
          time(() -> json.writeValueAsBytes(ProvisionData.sample(pairs))));
      row("deserialize (message only)",
          time(() -> ProvisionRequest.parseFrom(protoBytes)),
          time(() -> json.readValue(jsonBytes, ProvisionData.class)));
      System.out.println();
    }
  }

  private static void row(String name, long proto, long json) {
    System.out.printf("%-34s %10d %10d %7.1fx%n", name, proto, json, (double) json / proto);
  }

  private interface Work {
    Object run() throws Exception;
  }

  private static long time(Work work) throws Exception {
    Object sink = null;
    for (int i = 0; i < WARMUP; i++) {
      sink = work.run();
    }
    long start = System.nanoTime();
    for (int i = 0; i < ITERATIONS; i++) {
      sink = work.run();
    }
    long elapsed = System.nanoTime() - start;
    if (sink == null) {
      throw new IllegalStateException();
    }
    return elapsed / ITERATIONS;
  }

  private static byte[] gzip(byte[] data) throws Exception {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    try (GZIPOutputStream gz = new GZIPOutputStream(out)) {
      gz.write(data);
    }
    return out.toByteArray();
  }
}
