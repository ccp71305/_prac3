package com.inttra.mercury.watermill.booking.type;

import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;

public enum TransportStageTypeMap {
    PRE_CARRIAGE(TransportStageType.PreCarriage, com.e2open.watermill.proto.logistics.TransportStageType.TRANSPORT_STATE_TYPE_PRE_CARRIAGE),
    MAIN_CARRIAGE(TransportStageType.MainCarriage, com.e2open.watermill.proto.logistics.TransportStageType.TRANSPORT_STATE_TYPE_MAIN_CARRIAGE),
    ON_CARRIAGE(TransportStageType.OnCarriage, com.e2open.watermill.proto.logistics.TransportStageType.TRANSPORT_STATE_TYPE_ON_CARRIAGE),
    DEFAULT(null, com.e2open.watermill.proto.logistics.TransportStageType.TRANSPORT_STATE_TYPE_UNSPECIFIED);


    private final TransportStageType value;
    private final com.e2open.watermill.proto.logistics.TransportStageType protobufValue;

    TransportStageTypeMap(TransportStageType value, com.e2open.watermill.proto.logistics.TransportStageType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.TransportStageType resolve(TransportStageType transportStageType) {
        TransportStageTypeMap[] values = TransportStageTypeMap.values();
        for (TransportStageTypeMap val : values) {
            if (val.value == transportStageType)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

