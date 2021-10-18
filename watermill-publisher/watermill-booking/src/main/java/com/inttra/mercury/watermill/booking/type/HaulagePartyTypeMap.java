package com.inttra.mercury.watermill.booking.type;

import com.e2open.watermill.proto.logistics.HaulagePartyType;

public enum HaulagePartyTypeMap {
    SHIP_FROM_DOOR("ShipFrom", HaulagePartyType.SHIP_FROM_DOOR),
    SHIP_TO_DOOR("ShipTo", HaulagePartyType.SHIP_TO_DOOR),
    INTERMEDIATE_STOPOFF("IntermediateStopOff", HaulagePartyType.INTERMEDIATE_STOPOFF),
    EMPTY_PICKUP("EmptyPickUp", HaulagePartyType.EMPTY_PICKUP),
    FULL_DROP_OFF("FullDropOFF", HaulagePartyType.FULL_DROP_OFF),
    DEFAULT(null, HaulagePartyType.HAULAGE_PARTY_TYPE_UNSPECIFIED);

    private final String value;
    private final HaulagePartyType protobufValue;

    HaulagePartyTypeMap(String value, HaulagePartyType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static HaulagePartyType resolve(String haulagePartyType) {
        HaulagePartyTypeMap[] values = HaulagePartyTypeMap.values();
        for (HaulagePartyTypeMap val : values) {
            if (haulagePartyType != null && haulagePartyType.equals(val.value))
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

