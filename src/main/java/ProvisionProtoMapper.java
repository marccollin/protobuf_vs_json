import bench.proto.ProvisionRequest;
import bench.proto.ProvisionRequest.Equipment;
import bench.proto.ProvisionRequest.Equipment.AuthNode;
import bench.proto.ProvisionRequest.Equipment.GatewayNode;

import com.google.protobuf.InvalidProtocolBufferException;

import java.util.Map;

/** Converts ProvisionData to and from the generated protobuf ProvisionRequest class. */
public class ProvisionProtoMapper {

  public byte[] toBytes(ProvisionData d) {
    return toProto(d).toByteArray();
  }

  public ProvisionData fromBytes(byte[] bytes) throws InvalidProtocolBufferException {
    return fromProto(ProvisionRequest.parseFrom(bytes));
  }

  public ProvisionRequest toProto(ProvisionData d) {
    ProvisionRequest.Builder msg = ProvisionRequest.newBuilder()
        .setRequestHash(d.requestHash)
        .setAction(ProvisionRequest.Action.valueOf(d.action))
        .setMessageVersion(ProvisionRequest.Version.valueOf(d.messageVersion))
        .putAllExtraParams(d.extraParams);

    for (ProvisionData.EquipmentData e : d.equipments) {
      Equipment.Builder eq = Equipment.newBuilder().setEquipmentType(e.equipmentType);
      if (e.authNode != null) {
        ProvisionData.AuthNodeData a = e.authNode;
        eq.setAuthNode(AuthNode.newBuilder()
            .setAssetCode(a.assetCode)
            .setAuthProfile(a.authProfile)
            .setAuthServiceId(a.authServiceId)
            .setSubscriberId(a.subscriberId)
            .setIpAddress(a.ipAddress)
            .setEnvironmentName(a.environmentName)
            .putAllExtraParams(a.extraParams));
      }
      if (e.gatewayNode != null) {
        ProvisionData.GatewayNodeData g = e.gatewayNode;
        eq.setGatewayNode(GatewayNode.newBuilder()
            .putAllRouteMaps(g.routeMaps)
            .putAllGatewayParams(g.gatewayParams)
            .setAssetPrefix(g.assetPrefix)
            .setPackageSerial(g.packageSerial)
            .setAssetCode(g.assetCode)
            .setOwnerCode(g.ownerCode)
            .setSerialNo(g.serialNo)
            .setRegistration(g.registration)
            .setCountryCode(g.countryCode)
            .setAssetTypeCode(g.assetTypeCode)
            .addAllQosIds(g.qosIds)
            .addAllRouteIds(g.routeIds)
            .setPrimaryNumber(g.primaryNumber)
            .setCardId(g.cardId)
            .setCardModule(g.cardModule)
            .setSubscriberId(g.subscriberId)
            .setAuthServiceId(g.authServiceId)
            .setBillingStatus(g.billingStatus)
            .setCustomerId(g.customerId)
            .setAccountRef(g.accountRef)
            .setRatePlan(g.ratePlan)
            .setReseller(g.reseller)
            .putAllExtraParams(g.extraParams));
      }
      msg.addEquipments(eq);
    }
    return msg.build();
  }

  public ProvisionData fromProto(ProvisionRequest m) {
    ProvisionData d = new ProvisionData();
    d.requestHash = m.getRequestHash();
    d.action = m.getAction().name();
    d.messageVersion = m.getMessageVersion().name();
    d.extraParams.putAll(m.getExtraParamsMap());

    for (Equipment e : m.getEquipmentsList()) {
      ProvisionData.EquipmentData ed = new ProvisionData.EquipmentData();
      ed.equipmentType = e.getEquipmentType();
      if (e.hasAuthNode()) {
        AuthNode a = e.getAuthNode();
        ProvisionData.AuthNodeData ad = new ProvisionData.AuthNodeData();
        ad.assetCode = a.getAssetCode();
        ad.authProfile = a.getAuthProfile();
        ad.authServiceId = a.getAuthServiceId();
        ad.subscriberId = a.getSubscriberId();
        ad.ipAddress = a.getIpAddress();
        ad.environmentName = a.getEnvironmentName();
        ad.extraParams.putAll(a.getExtraParamsMap());
        ed.authNode = ad;
      }
      if (e.hasGatewayNode()) {
        GatewayNode g = e.getGatewayNode();
        ProvisionData.GatewayNodeData gd = new ProvisionData.GatewayNodeData();
        for (Map.Entry<Integer, Integer> r : g.getRouteMapsMap().entrySet()) {
          gd.routeMaps.put(r.getKey(), r.getValue());
        }
        gd.gatewayParams.putAll(g.getGatewayParamsMap());
        gd.assetPrefix = g.getAssetPrefix();
        gd.packageSerial = g.getPackageSerial();
        gd.assetCode = g.getAssetCode();
        gd.ownerCode = g.getOwnerCode();
        gd.serialNo = g.getSerialNo();
        gd.registration = g.getRegistration();
        gd.countryCode = g.getCountryCode();
        gd.assetTypeCode = g.getAssetTypeCode();
        gd.qosIds.addAll(g.getQosIdsList());
        gd.routeIds.addAll(g.getRouteIdsList());
        gd.primaryNumber = g.getPrimaryNumber();
        gd.cardId = g.getCardId();
        gd.cardModule = g.getCardModule();
        gd.subscriberId = g.getSubscriberId();
        gd.authServiceId = g.getAuthServiceId();
        gd.billingStatus = g.getBillingStatus();
        gd.customerId = g.getCustomerId();
        gd.accountRef = g.getAccountRef();
        gd.ratePlan = g.getRatePlan();
        gd.reseller = g.getReseller();
        gd.extraParams.putAll(g.getExtraParamsMap());
        ed.gatewayNode = gd;
      }
      d.equipments.add(ed);
    }
    return d;
  }
}
