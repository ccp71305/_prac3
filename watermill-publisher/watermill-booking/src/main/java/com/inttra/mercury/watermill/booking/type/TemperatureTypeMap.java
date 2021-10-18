package com.inttra.mercury.watermill.booking.type;//import com.e2open.watermill.proto.logistics.TemperatureType;

import com.inttra.mercury.booking.model.Common.Types.TemperatureType;

public enum TemperatureTypeMap {
    CEL(TemperatureType.CEL, com.e2open.watermill.proto.logistics.TemperatureType.TEMPERATURE_TYPE_CEL),
    FAH(TemperatureType.FAH, com.e2open.watermill.proto.logistics.TemperatureType.TEMPERATURE_TYPE_FAH),
    DEFAULT(null, com.e2open.watermill.proto.logistics.TemperatureType.TEMPERATURE_TYPE_UNSPECIFIED);

    private final TemperatureType value;
    private final com.e2open.watermill.proto.logistics.TemperatureType protobufValue;

    TemperatureTypeMap(TemperatureType value, com.e2open.watermill.proto.logistics.TemperatureType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.TemperatureType resolve(TemperatureType tempType) {
        TemperatureTypeMap[] values = TemperatureTypeMap.values();
        for (TemperatureTypeMap val : values) {
            if (val.value == tempType)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

