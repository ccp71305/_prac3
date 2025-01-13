package com.inttra.mercury.watermill.booking.type;

import com.inttra.mercury.booking.model.Common.Types.WeightType;

public enum WeightTypeMap {
    KGM(WeightType.KGM, com.e2open.watermill.proto.logistics.WeightType.WEIGHT_TYPE_KGM),
    LBR(WeightType.LBR, com.e2open.watermill.proto.logistics.WeightType.WEIGHT_TYPE_LBR),
    TNE(WeightType.TNE, com.e2open.watermill.proto.logistics.WeightType.WEIGHT_TYPE_TNE),
    DEFAULT(null, com.e2open.watermill.proto.logistics.WeightType.WEIGHT_TYPE_UNSPECIFIED);

    private final WeightType value;
    private final com.e2open.watermill.proto.logistics.WeightType protobufValue;

    WeightTypeMap(WeightType value, com.e2open.watermill.proto.logistics.WeightType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.WeightType resolve(WeightType weightType) {
        WeightTypeMap[] values = WeightTypeMap.values();
        for (WeightTypeMap val : values) {
            if (val.value == weightType)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

