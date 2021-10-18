package com.inttra.mercury.watermill.booking.type;

import com.inttra.mercury.booking.model.Common.Types.DimensionType;

public enum DimentionTypeMap {
    FEET(DimensionType.Feet, com.e2open.watermill.proto.logistics.DimensionType.DIMENSION_TYPE_FEET),
    METER(DimensionType.Meter, com.e2open.watermill.proto.logistics.DimensionType.DIMENSION_TYPE_METER),
    INCH(DimensionType.Inch, com.e2open.watermill.proto.logistics.DimensionType.DIMENSION_TYPE_INCH),
    CENTIMETER(DimensionType.Centimeter, com.e2open.watermill.proto.logistics.DimensionType.DIMENSION_TYPE_CENTIMETER),
    DEFAULT(null, com.e2open.watermill.proto.logistics.DimensionType.DIMENSION_TYPE_UNSPECIFIED);

    private final DimensionType value;
    private final com.e2open.watermill.proto.logistics.DimensionType protobufValue;

    DimentionTypeMap(DimensionType value, com.e2open.watermill.proto.logistics.DimensionType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.DimensionType resolve(DimensionType moveType) {
        DimentionTypeMap[] values = DimentionTypeMap.values();
        for (DimentionTypeMap val : values) {
            if (val.value == moveType)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

