package com.inttra.mercury.watermill.booking.type;

import com.e2open.watermill.proto.logistics.HazmatSubstanceType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.HazMatSubstanceType;

public enum HazmatSubstanceTypeMap {
    SOLID(HazMatSubstanceType.Solid, HazmatSubstanceType.HAZMAT_SUBSTANCE_TYPE_SOLID),
    LIQUID(HazMatSubstanceType.Liquid, HazmatSubstanceType.HAZMAT_SUBSTANCE_TYPE_LIQUID),
    GAS(HazMatSubstanceType.Gas, HazmatSubstanceType.HAZMAT_SUBSTANCE_TYPE_GAS),
    DEFAULT(null, HazmatSubstanceType.HAZMAT_SUBSTANCE_TYPE_UNSPECIFIED);

    private final HazMatSubstanceType value;
    private final HazmatSubstanceType protobufValue;

    HazmatSubstanceTypeMap(HazMatSubstanceType value, HazmatSubstanceType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static HazmatSubstanceType resolve(HazMatSubstanceType value) {
        HazmatSubstanceTypeMap[] values = HazmatSubstanceTypeMap.values();
        for (HazmatSubstanceTypeMap val : values) {
            if (val.value == value)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

