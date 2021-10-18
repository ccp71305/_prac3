package com.inttra.mercury.watermill.booking.type;

import com.e2open.watermill.proto.logistics.LegDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;

public enum LegDateTypeMap {
    ESTIMATED_ARRIVAL_DATE(LocationDateType.EstimatedArrivalDate, LegDateType.LEG_DATE_TYPE_ESTIMATED_ARRIVAL_DATE),
    ESTIMATED_DEPARTURE_DATE(LocationDateType.EstimatedDepartureDate, LegDateType.LEG_DATE_TYPE_ESTIMATED_DEPARTURE_DATE),
    CLOSING_DATE(LocationDateType.ClosingDate, LegDateType.LEG_DATE_TYPE_CLOSING_DATE),
    DEFAULT(null, LegDateType.LEG_DATE_TYPE_UNSPECIFIED);

    private final LocationDateType value;
    private final com.e2open.watermill.proto.logistics.LegDateType protobufValue;

    LegDateTypeMap(LocationDateType value, com.e2open.watermill.proto.logistics.LegDateType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.LegDateType resolve(LocationDateType value) {
        LegDateTypeMap[] values = LegDateTypeMap.values();
        for (LegDateTypeMap val : values) {
            if (val.value == value)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

