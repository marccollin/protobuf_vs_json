import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.protobuf.ProtobufFactory;
import com.fasterxml.jackson.dataformat.protobuf.schema.ProtobufSchema;
import com.fasterxml.jackson.dataformat.protobuf.schemagen.ProtobufSchemaGenerator;

import java.util.List;

/**
 * Prints the .proto text that Jackson derives from a Java class.
 * The jackson protobuf module rejects Map fields, so this uses a map-free class
 * (ProvisionData itself fails with "'Map' type not supported").
 */
public class SchemaFromClass {

  public static class Node {
    public String assetCode;
    public long subscriberId;
    public int ratePlan;
    public List<Integer> qosIds;
  }

  public static class Request {
    public String requestHash;
    public List<Node> nodes;
  }

  public static void main(String[] args) throws Exception {
    ObjectMapper mapper = new ObjectMapper(new ProtobufFactory());
    ProtobufSchemaGenerator generator = new ProtobufSchemaGenerator();
    mapper.acceptJsonFormatVisitor(Request.class, generator);
    ProtobufSchema schema = generator.getGeneratedSchema();
    System.out.println(schema.getSource());
  }
}
