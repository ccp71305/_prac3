package com.inttra.mercury.watermill.booking.type;

import com.e2open.watermill.proto.logistics.RadioactivityMeasureType;
import com.inttra.mercury.booking.model.Common.Types.RadioactivityType;

public enum RadioactivityMeasureTypeMap {
    MBQ(RadioactivityType.MBQ, com.e2open.watermill.proto.logistics.RadioactivityMeasureType.RADIOACTIVITY_TYPE_MBQ),
    DEFAULT(null, RadioactivityMeasureType.RADIOACTIVITY_TYPE_UNSPECIFIED);

    private final RadioactivityType value;
    private final com.e2open.watermill.proto.logistics.RadioactivityMeasureType protobufValue;

    RadioactivityMeasureTypeMap(RadioactivityType value, com.e2open.watermill.proto.logistics.RadioactivityMeasureType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.RadioactivityMeasureType resolve(RadioactivityType value) {
        RadioactivityMeasureTypeMap[] values = RadioactivityMeasureTypeMap.values();
        for (RadioactivityMeasureTypeMap val : values) {
            if (val.value == value)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

