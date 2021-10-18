package com.inttra.mercury.watermill.booking.type;

import com.inttra.mercury.booking.model.INTTRACommon.Types.ChargeType;

public enum ChargeTypeMap {
    ADDITIONAL(ChargeType.Additional, com.e2open.watermill.proto.logistics.ChargeType.CHARGE_TYPE_ADDITIONAL),
    OCEAN_FREIGHT(ChargeType.OceanFreight, com.e2open.watermill.proto.logistics.ChargeType.CHARGE_TYPE_OCEAN_FREIGHT),
    DESTINATION_HAULAGE(ChargeType.DestinationHaulage, com.e2open.watermill.proto.logistics.ChargeType.CHARGE_TYPE_DESTINATION_HAULAGE),
    DESTINATION_TERMINAL_HANDLING(ChargeType.DestinationTerminalHandling, com.e2open.watermill.proto.logistics.ChargeType.CHARGE_TYPE_DESTINATION_TERMINAL_HANDLING),
    ORIGIN_HAULAGE(ChargeType.OriginHaulage, com.e2open.watermill.proto.logistics.ChargeType.CHARGE_TYPE_ORIGIN_HAULAGE),
    ORIGIN_TERMINAL_HANDLING(ChargeType.OriginTerminalHandling, com.e2open.watermill.proto.logistics.ChargeType.CHARGE_TYPE_ORIGIN_TERMINAL_HANDLING),
    ALL_CHARGES(ChargeType.AllCharges, com.e2open.watermill.proto.logistics.ChargeType.CHARGE_TYPE_ALL_CHARGES),
    DEFAULT(null, com.e2open.watermill.proto.logistics.ChargeType.CHARGE_TYPE_UNSPECIFIED);

    private final ChargeType value;
    private final com.e2open.watermill.proto.logistics.ChargeType protobufValue;

    ChargeTypeMap(ChargeType value, com.e2open.watermill.proto.logistics.ChargeType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.ChargeType resolve(ChargeType airFlowType) {
        ChargeTypeMap[] values = ChargeTypeMap.values();
        for (ChargeTypeMap val : values) {
            if (val.value == airFlowType)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

