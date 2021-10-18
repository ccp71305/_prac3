package com.inttra.mercury.watermill.booking.type;

import com.inttra.mercury.booking.model.INTTRACommon.Types.MarinePollutantType;

public enum MarinePollutantTypeMap {
    NOT_MARINE_POLLUTANT(MarinePollutantType.NotMarinePollutant, com.e2open.watermill.proto.logistics.MarinePollutantType.MARINE_POLLUTANT_TYPE_NOT_MARINE_POLLUTANT),
    MARINE_POLLUTANT(MarinePollutantType.MarinePollutant, com.e2open.watermill.proto.logistics.MarinePollutantType.MARINE_POLLUTANT_TYPE_MARINE_POLLUTANT),
    SEVERE_MARINE_POLLUTANT(MarinePollutantType.SevereMarinePollutant, com.e2open.watermill.proto.logistics.MarinePollutantType.MARINE_POLLUTANT_TYPE_SEVERE_MARINE_POLLUTANT),
    DEFAULT(null, com.e2open.watermill.proto.logistics.MarinePollutantType.MARINE_POLLUTANT_TYPE_UNSPECIFIED);

    private final MarinePollutantType value;
    private final com.e2open.watermill.proto.logistics.MarinePollutantType protobufValue;

    MarinePollutantTypeMap(MarinePollutantType value, com.e2open.watermill.proto.logistics.MarinePollutantType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.MarinePollutantType resolve(MarinePollutantType value) {
        MarinePollutantTypeMap[] values = MarinePollutantTypeMap.values();
        for (MarinePollutantTypeMap val : values) {
            if (val.value == value)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

