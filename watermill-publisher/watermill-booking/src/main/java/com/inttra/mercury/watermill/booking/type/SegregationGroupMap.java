package com.inttra.mercury.watermill.booking.type;

import com.inttra.mercury.booking.model.INTTRACommon.Types.SegregationGroup;

public enum SegregationGroupMap {
    NONE(SegregationGroup.None, com.e2open.watermill.proto.logistics.SegregationGroup.SEGGREGATION_GROUP_UNSPECIFIED),
    ACIDS(SegregationGroup.ACIDS, com.e2open.watermill.proto.logistics.SegregationGroup.ACIDS),
    STRONG_ACIDS(SegregationGroup.STRONG_ACIDS, com.e2open.watermill.proto.logistics.SegregationGroup.STRONG_ACIDS),
    AMMONIUM_COMPOUNDS(SegregationGroup.AMMONIUM_COMPOUNDS, com.e2open.watermill.proto.logistics.SegregationGroup.AMMONIUM_COMPOUNDS),
    BROMATES(SegregationGroup.BROMATES, com.e2open.watermill.proto.logistics.SegregationGroup.BROMATES),
    CHLORATES(SegregationGroup.CHLORATES, com.e2open.watermill.proto.logistics.SegregationGroup.CHLORATES),
    CHLORITES(SegregationGroup.CHLORITES, com.e2open.watermill.proto.logistics.SegregationGroup.CHLORITES),
    CYANIDES(SegregationGroup.CYANIDES, com.e2open.watermill.proto.logistics.SegregationGroup.CYANIDES),
    HEAVY_METALS(SegregationGroup.HEAVY_METALS, com.e2open.watermill.proto.logistics.SegregationGroup.HEAVY_METALS),
    HYPOCHLORITES(SegregationGroup.HYPOCHLORITES, com.e2open.watermill.proto.logistics.SegregationGroup.HYPOCHLORITES),
    LEAD_AND_ITS_COMPOUNDS(SegregationGroup.LEAD_AND_ITS_COMPOUNDS, com.e2open.watermill.proto.logistics.SegregationGroup.LEAD_AND_ITS_COMPOUNDS),
    LIQUID_HALOGENATED_HYDROCARBONS(SegregationGroup.LIQUID_HALOGENATED_HYDROCARBONS, com.e2open.watermill.proto.logistics.SegregationGroup.LIQUID_HALOGENATED_HYDROCARBONS),
    MERCURY_AND_MERCURY_COMPOUNDS(SegregationGroup.MERCURY_AND_MERCURY_COMPOUNDS, com.e2open.watermill.proto.logistics.SegregationGroup.MERCURY_AND_MERCURY_COMPOUNDS),
    NITRITES_AND_THEIR_MIXTURES(SegregationGroup.NITRITES_AND_THEIR_MIXTURES, com.e2open.watermill.proto.logistics.SegregationGroup.NITRITES_AND_THEIR_MIXTURES),
    PERCHLORATES(SegregationGroup.PERCHLORATES, com.e2open.watermill.proto.logistics.SegregationGroup.PERCHLORATES),
    PERMANGANATES(SegregationGroup.PERMANGANATES, com.e2open.watermill.proto.logistics.SegregationGroup.PERMANGANATES),
    POWDERED_METALS(SegregationGroup.POWDERED_METALS, com.e2open.watermill.proto.logistics.SegregationGroup.POWDERED_METALS),
    PEROXIDES(SegregationGroup.PEROXIDES, com.e2open.watermill.proto.logistics.SegregationGroup.PEROXIDES),
    AZIDES(SegregationGroup.AZIDES, com.e2open.watermill.proto.logistics.SegregationGroup.AZIDES),
    ALKALIS(SegregationGroup.ALKALIS, com.e2open.watermill.proto.logistics.SegregationGroup.ALKALIS),
    DEFAULT(null, com.e2open.watermill.proto.logistics.SegregationGroup.SEGGREGATION_GROUP_UNSPECIFIED);

    private final SegregationGroup value;
    private final com.e2open.watermill.proto.logistics.SegregationGroup protobufValue;

    SegregationGroupMap(SegregationGroup value, com.e2open.watermill.proto.logistics.SegregationGroup protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.SegregationGroup resolve(SegregationGroup segregationGroup) {
        SegregationGroupMap[] values = SegregationGroupMap.values();
        for (SegregationGroupMap val : values) {
            if (val.value == segregationGroup)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

