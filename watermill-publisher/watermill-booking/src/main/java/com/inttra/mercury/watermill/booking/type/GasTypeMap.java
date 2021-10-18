package com.inttra.mercury.watermill.booking.type;

import com.inttra.mercury.booking.model.INTTRACommon.Types.GasType;

public enum GasTypeMap {
    NITROGEN(GasType.NITROGEN, com.e2open.watermill.proto.logistics.GasType.GAS_TYPE_NITROGEN),
    OXYGEN(GasType.OXYGEN, com.e2open.watermill.proto.logistics.GasType.GAS_TYPE_OXYGEN),
    CARBON_DIOXIDE(GasType.CARBON_DIOXIDE, com.e2open.watermill.proto.logistics.GasType.GAS_TYPE_CARBON_DIOXIDE),
    DEFAULT(null, com.e2open.watermill.proto.logistics.GasType.GAS_TYPE_UNSPECIFIED);

    private final GasType value;
    private final com.e2open.watermill.proto.logistics.GasType protobufValue;

    GasTypeMap(GasType value, com.e2open.watermill.proto.logistics.GasType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.GasType resolve(GasType airFlowType) {
        GasTypeMap[] values = GasTypeMap.values();
        for (GasTypeMap val : values) {
            if (val.value == airFlowType)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

