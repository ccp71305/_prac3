package com.inttra.mercury.watermill.booking.type;

import com.inttra.mercury.booking.model.INTTRACommon.Types.ManifestFilerType;

public enum ManifestFilerTypeMap {
    //TODO
    //CARRIER(ManifestFilerType.Carrier, com.e2open.watermill.proto.logistics.ManifestFilerType.MANIFEST_FILTER_TYPE_CARRIER),
    NOT_CARRIER(ManifestFilerType.NotCarrier, com.e2open.watermill.proto.logistics.ManifestFilerType.MANIFEST_FILTER_TYPE_NOT_CARRIER),
    //CUSTOMER(ManifestFilerType.Customer, com.e2open.watermill.proto.logistics.ManifestFilerType.MANIFEST_FILTER_TYPE_CUSTOMER),
    //CARRIER_NVO(ManifestFilerType.Carrier_NVO, com.e2open.watermill.proto.logistics.ManifestFilerType.MANIFEST_FILTER_TYPE_CARRIER_NVO),
    DEFAULT(null, com.e2open.watermill.proto.logistics.ManifestFilerType.MANIFEST_FILTER_TYPE_UNSPECIFIED);

    private final ManifestFilerType value;
    private final com.e2open.watermill.proto.logistics.ManifestFilerType protobufValue;

    ManifestFilerTypeMap(ManifestFilerType value, com.e2open.watermill.proto.logistics.ManifestFilerType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.ManifestFilerType resolve(ManifestFilerType airFlowType) {
        ManifestFilerTypeMap[] values = ManifestFilerTypeMap.values();
        for (ManifestFilerTypeMap val : values) {
            if (val.value == airFlowType)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

