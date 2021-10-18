package com.inttra.mercury.watermill.booking.type;

import com.e2open.watermill.proto.logistics.PackageDangerType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.DangerType;

public enum PackageDangerTypeMap {
    GREAT_DANGER(DangerType.GreatDanger, PackageDangerType.DANGER_TYPE_GREAT_DANGER),
    MEDIUM_DANGER(DangerType.MediumDanger, PackageDangerType.DANGER_TYPE_MEDIUM_DANGER),
    MINOR_DANGER(DangerType.MinorDanger, PackageDangerType.DANGER_TYPE_MINOR_DANGER),
    DEFAULT(null, PackageDangerType.DANGER_TYPE_UNSPECIFIED);

    private final DangerType value;
    private final com.e2open.watermill.proto.logistics.PackageDangerType protobufValue;

    PackageDangerTypeMap(DangerType value, com.e2open.watermill.proto.logistics.PackageDangerType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.PackageDangerType resolve(DangerType airFlowType) {
        PackageDangerTypeMap[] values = PackageDangerTypeMap.values();
        for (PackageDangerTypeMap val : values) {
            if (val.value == airFlowType)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

