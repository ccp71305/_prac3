package com.inttra.mercury.watermill.booking.type;

import com.inttra.mercury.booking.model.INTTRACommon.Types.AcidConcentrationType;

public enum AcidConcentrationTypeMap {
    PIW(AcidConcentrationType.PIW, com.e2open.watermill.proto.logistics.AcidConcentrationType.ACID_CONCENTRATION_TYPE_PIW),
    DEFAULT(null, com.e2open.watermill.proto.logistics.AcidConcentrationType.ACID_CONCENTRATION_TYPE_UNSPECIFIED);

    private final AcidConcentrationType value;
    private final com.e2open.watermill.proto.logistics.AcidConcentrationType protobufValue;

    AcidConcentrationTypeMap(AcidConcentrationType value, com.e2open.watermill.proto.logistics.AcidConcentrationType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.AcidConcentrationType resolve(AcidConcentrationType value) {
        AcidConcentrationTypeMap[] values = AcidConcentrationTypeMap.values();
        for (AcidConcentrationTypeMap val : values) {
            if (val.value == value)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

