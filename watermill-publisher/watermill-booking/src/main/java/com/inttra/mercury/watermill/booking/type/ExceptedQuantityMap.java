package com.inttra.mercury.watermill.booking.type;

import com.inttra.mercury.booking.model.INTTRACommon.Types.ExceptedQuantity;
import com.inttra.mercury.booking.model.INTTRACommon.Types.SegregationGroup;

public enum ExceptedQuantityMap {

    EO(ExceptedQuantity.EO,com.e2open.watermill.proto.logistics.ExceptedQuantity.EO),
    E1(ExceptedQuantity.E1,com.e2open.watermill.proto.logistics.ExceptedQuantity.E1),
    E2(ExceptedQuantity.E2,com.e2open.watermill.proto.logistics.ExceptedQuantity.E2),
    E3(ExceptedQuantity.E3,com.e2open.watermill.proto.logistics.ExceptedQuantity.E3),
    E4(ExceptedQuantity.E4,com.e2open.watermill.proto.logistics.ExceptedQuantity.E4),
    E5(ExceptedQuantity.E5,com.e2open.watermill.proto.logistics.ExceptedQuantity.E5),
    DEFAULT(null, com.e2open.watermill.proto.logistics.ExceptedQuantity.EXCEPTED_QUANTITY_UNSPECIFIED);


    private final ExceptedQuantity value;
    private final com.e2open.watermill.proto.logistics.ExceptedQuantity protobufValue;

    ExceptedQuantityMap(ExceptedQuantity value, com.e2open.watermill.proto.logistics.ExceptedQuantity protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.ExceptedQuantity resolve(ExceptedQuantity segregationGroup) {
        ExceptedQuantityMap[] values = ExceptedQuantityMap.values();
        for (ExceptedQuantityMap val : values) {
            if (val.value == segregationGroup)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

