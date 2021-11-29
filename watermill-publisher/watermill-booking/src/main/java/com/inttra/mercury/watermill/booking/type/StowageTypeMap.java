package com.inttra.mercury.watermill.booking.type;

import com.e2open.watermill.proto.logistics.StowageValue;
import com.inttra.mercury.booking.model.INTTRACommon.Types.StowageType;

public enum StowageTypeMap {
    ABOVE_DECK(StowageType.AboveDeck, StowageValue.STOWAGE_VALUE_ABOVE_DECK),
    BELOW_DECK(StowageType.BelowDeck, StowageValue.STOWAGE_VALUE_BELOW_DECK),
    DEFAULT(null, StowageValue.STOWAGE_VALUE_UNSPECIFIED);

    private final StowageType value;
    private final StowageValue protobufValue;

    StowageTypeMap(StowageType value, StowageValue protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static StowageValue resolve(StowageType stowageType) {
        StowageTypeMap[] values = StowageTypeMap.values();
        for (StowageTypeMap val : values) {
            if (val.value == stowageType)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

