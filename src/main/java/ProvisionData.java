import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Plain Java representation of a ProvisionRequest, holding every field of provision.proto. */
public class ProvisionData {

  public String requestHash;
  public String action;
  public List<EquipmentData> equipments = new ArrayList<>();
  public String messageVersion;
  public Map<String, String> extraParams = new LinkedHashMap<>();

  public static class EquipmentData {
    public String equipmentType;
    public AuthNodeData authNode;
    public GatewayNodeData gatewayNode;
  }

  public static class AuthNodeData {
    public String assetCode;
    public String authProfile;
    public String authServiceId;
    public long subscriberId;
    public String ipAddress;
    public String environmentName;
    public Map<String, String> extraParams = new LinkedHashMap<>();
  }

  public static class GatewayNodeData {
    public Map<Integer, Integer> routeMaps = new LinkedHashMap<>();
    public Map<String, String> gatewayParams = new LinkedHashMap<>();
    public String assetPrefix;
    public int packageSerial;
    public String assetCode;
    public String ownerCode;
    public String serialNo;
    public String registration;
    public String countryCode;
    public String assetTypeCode;
    public List<Integer> qosIds = new ArrayList<>();
    public List<Integer> routeIds = new ArrayList<>();
    public long primaryNumber;
    public long cardId;
    public String cardModule;
    public long subscriberId;
    public int authServiceId;
    public String billingStatus;
    public String customerId;
    public String accountRef;
    public int ratePlan;
    public String reseller;
    public Map<String, String> extraParams = new LinkedHashMap<>();
  }

  /** Sample data with every field filled; pairs = number of auth + gateway equipment pairs. */
  public static ProvisionData sample(int pairs) {
    ProvisionData d = new ProvisionData();
    d.requestHash = "1234_0123456789ABCDEF0123456789ABCDEF";
    d.action = "PROVISION";
    d.messageVersion = "V0";
    d.extraParams.put("display.name", "ASSET01 Acme Platform_1.0 ");

    for (int i = 0; i < pairs; i++) {
      AuthNodeData auth = new AuthNodeData();
      auth.assetCode = "ASSET01";
      auth.authProfile = "profile-gold";
      auth.authServiceId = "auth-service-42";
      auth.subscriberId = 100200300400500L + i;
      auth.ipAddress = "10.20.30." + (i % 250);
      auth.environmentName = "production";
      auth.extraParams.put("auth.node", "auth-" + i);
      EquipmentData authEq = new EquipmentData();
      authEq.equipmentType = "AUTH";
      authEq.authNode = auth;
      d.equipments.add(authEq);

      GatewayNodeData gw = new GatewayNodeData();
      gw.routeMaps.put(1, 10);
      gw.routeMaps.put(2, 20);
      gw.routeMaps.put(3, 30);
      gw.gatewayParams.put("param1", "value1");
      gw.gatewayParams.put("param2", "value2");
      gw.assetPrefix = "A";
      gw.packageSerial = 100000 + i;
      gw.assetCode = "ASSET01";
      gw.ownerCode = "OWNER01";
      gw.serialNo = "SN-445566";
      gw.registration = "REG-A1B2";
      gw.countryCode = "CA";
      gw.assetTypeCode = "TYPE-X";
      gw.qosIds.addAll(List.of(1, 2, 3));
      gw.routeIds.addAll(List.of(11, 12));
      gw.primaryNumber = 555000123456L + i;
      gw.cardId = 8900000000000000000L + i;
      gw.cardModule = "CARD-MODULE-A";
      gw.subscriberId = 100200300400500L + i;
      gw.authServiceId = 42;
      gw.billingStatus = "ACTIVE";
      gw.customerId = "CUST-998877";
      gw.accountRef = "ACCT-0001";
      gw.ratePlan = 7;
      gw.reseller = "PARTNER-X";
      gw.extraParams.put("gateway.node", "gw-" + i);
      EquipmentData gwEq = new EquipmentData();
      gwEq.equipmentType = "GATEWAY";
      gwEq.gatewayNode = gw;
      d.equipments.add(gwEq);
    }
    return d;
  }
}
