package com.inttra.mercury.watermill.booking.type;

import com.inttra.mercury.booking.model.INTTRACommon.Types.AtmosphereSettingType;

public enum AtmosphereSettingTypeMap {
    PERCENT(AtmosphereSettingType.Percent, com.e2open.watermill.proto.logistics.AtmosphereSettingType.ATMOSPHERE_SETTING_TYPE_PERCENT),
    PERCENT_OF_MOISTURE_IN_AIR(AtmosphereSettingType.PercentOfMoistureInAir, com.e2open.watermill.proto.logistics.AtmosphereSettingType.ATMOSPHERE_SETTING_TYPE_PERCENT_OF_MOISTURE_IN_AIR),
    DEFAULT(null, com.e2open.watermill.proto.logistics.AtmosphereSettingType.ATMOSPHERE_SETTING_TYPE_UNSPECIFIED);

    private final AtmosphereSettingType value;
    private final com.e2open.watermill.proto.logistics.AtmosphereSettingType protobufValue;

    AtmosphereSettingTypeMap(AtmosphereSettingType value, com.e2open.watermill.proto.logistics.AtmosphereSettingType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.AtmosphereSettingType resolve(AtmosphereSettingType value) {
        AtmosphereSettingTypeMap[] values = AtmosphereSettingTypeMap.values();
        for (AtmosphereSettingTypeMap val : values) {
            if (val.value == value)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

