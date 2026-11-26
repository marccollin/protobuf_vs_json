# Protocol Buffers vs JSON

A small Java benchmark comparing Protocol Buffers and JSON (Jackson) for the same message: encoded size and serialization/deserialization speed.

## What it measures

A `ProvisionRequest` message, with every field filled, holding a list of equipments of two kinds (`AuthNode`, `GatewayNode`). Fields cover strings, int32/int64, enums, repeated fields and maps. Each size is tested with 1, 5 and 20 pairs of equipments (2, 10 and 40 entries).

Two paths are timed:
- **Object to bytes / bytes to object:** a plain Java object (`ProvisionData`) is converted to the format and back.
- **Message only:** the generated protobuf message alone, with no copying from a Java object.

## Results

Java 21, one machine, 500k iterations after warm-up. Treat the numbers as indicative, not universal.

### Size (bytes)

| Equipments | protobuf | json | saving | gzip protobuf | gzip json |
|---|---|---|---|---|---|
| 2 | 439 | 1130 | 61% | 401 | 611 |
| 10 | 1863 | 4946 | 62% | 521 | 737 |
| 40 | 7233 | 19286 | 63% | 920 | 1159 |

### Speed (average ns per operation, 2 equipments)

| Operation | protobuf | json | speedup |
|---|---|---|---|
| serialize (object to bytes) | 3360 | 3783 | 1.1x |
| deserialize (bytes to object) | 3123 | 6176 | 2.0x |
| serialize (message only) | 1160 | 3731 | 3.2x |
| deserialize (message only) | 2375 | 6709 | 2.8x |

## Takeaways

- Protobuf is about 60% smaller than JSON, and 25-35% smaller even after gzip.
- With the generated message used directly, it is about 3x faster to serialize and 2.7x faster to parse.
- Copying a business object into a protobuf message first removes most of the serialization advantage. Build the generated message directly.
- For very low latency (trading), formats such as SBE or FlatBuffers go further.

## Project layout

| File | Role |
|---|---|
| `src/main/proto/provision.proto` | The schema. Java classes are generated from it at build time |
| `ProvisionData.java` | Plain Java class holding every field, plus sample data |
| `ProvisionProtoMapper.java` | Converts `ProvisionData` to and from the generated message |
| `ProvisionMessageBenchmark.java` | The benchmark |
| `SchemaFromClass.java` | Shows Jackson generating a `.proto` from a Java class (Map fields are not supported) |

## Run it

Requires Java 21 and Gradle.

    gradle run                              # benchmark
    gradle run -PmainClass=SchemaFromClass  # schema generation example

## Notes

- Never reuse or renumber a protobuf field number; add new fields with new numbers.
- The benchmark is not a rigorous microbenchmark (no JMH). Use it to compare orders of magnitude.
