package com.inttra.mercury.watermill.booking.type;

import com.inttra.mercury.booking.model.INTTRACommon.Types.ManifestFilerType;

public enum ManifestFilerTypeMap {
    CARRIER(ManifestFilerType.Carrier, com.e2open.watermill.proto.logistics.ManifestFilerType.MANIFEST_FILTER_TYPE_CARRIER),
    NOT_CARRIER(ManifestFilerType.NotCarrier, com.e2open.watermill.proto.logistics.ManifestFilerType.MANIFEST_FILTER_TYPE_NOT_CARRIER),
    DEFAULT(null, com.e2open.watermill.proto.logistics.ManifestFilerType.MANIFEST_FILTER_TYPE_UNSPECIFIED);

    private final ManifestFilerType value;
    private final com.e2open.watermill.proto.logistics.ManifestFilerType protobufValue;

    ManifestFilerTypeMap(ManifestFilerType value, com.e2open.watermill.proto.logistics.ManifestFilerType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.ManifestFilerType resolve(ManifestFilerType manifestFilerType) {
        ManifestFilerTypeMap[] values = ManifestFilerTypeMap.values();
        for (ManifestFilerTypeMap val : values) {
            if (val.value == manifestFilerType)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

