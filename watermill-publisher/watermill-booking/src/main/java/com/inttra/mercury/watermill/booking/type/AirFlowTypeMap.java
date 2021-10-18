package com.inttra.mercury.watermill.booking.type;

import com.inttra.mercury.booking.model.INTTRACommon.Types.AirFlowType;

public enum AirFlowTypeMap {
    CBM(AirFlowType.CBM, com.e2open.watermill.proto.logistics.AirFlowType.AIR_FLOW_TYPE_CBM),
    CFT(AirFlowType.CFT, com.e2open.watermill.proto.logistics.AirFlowType.AIR_FLOW_TYPE_CFT),
    DEFAULT(null, com.e2open.watermill.proto.logistics.AirFlowType.AIR_FLOW_TYPE_UNSPECIFIED);

    private final AirFlowType value;
    private final com.e2open.watermill.proto.logistics.AirFlowType protobufValue;

    AirFlowTypeMap(AirFlowType value, com.e2open.watermill.proto.logistics.AirFlowType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.AirFlowType resolve(AirFlowType airFlowType) {
        AirFlowTypeMap[] values = AirFlowTypeMap.values();
        for (AirFlowTypeMap val : values) {
            if (val.value == airFlowType)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

