package com.inttra.mercury.watermill.booking.type;

import com.inttra.mercury.booking.model.Common.Types.VolumeType;

public enum VolumeTypeMap {
    FTQ(VolumeType.FTQ, com.e2open.watermill.proto.logistics.VolumeType.VOLUME_TYPE_FTQ),
    MTQ(VolumeType.MTQ, com.e2open.watermill.proto.logistics.VolumeType.VOLUME_TYPE_MTQ),
    GAL(VolumeType.GAL, com.e2open.watermill.proto.logistics.VolumeType.VOLUME_TYPE_GAL),
    LTR(VolumeType.LTR, com.e2open.watermill.proto.logistics.VolumeType.VOLUME_TYPE_LTR),
    DEFAULT(null, com.e2open.watermill.proto.logistics.VolumeType.VOLUME_TYPE_UNSPECIFIED);

    private final VolumeType value;
    private final com.e2open.watermill.proto.logistics.VolumeType protobufValue;

    VolumeTypeMap(VolumeType value, com.e2open.watermill.proto.logistics.VolumeType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.VolumeType resolve(VolumeType volumeType) {
        VolumeTypeMap[] values = VolumeTypeMap.values();
        for (VolumeTypeMap val : values) {
            if (val.value == volumeType)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

