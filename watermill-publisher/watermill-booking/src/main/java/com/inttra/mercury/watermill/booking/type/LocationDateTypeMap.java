package com.inttra.mercury.watermill.booking.type;

import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;

public enum LocationDateTypeMap {
    ESTIMATED_ARRIVAL_DATE(LocationDateType.EstimatedArrivalDate, com.e2open.watermill.proto.logistics.LocationDateType.ESTIMATED_ARRIVAL_DATE),
    AMS_FILING_DUE_DATE(LocationDateType.AMSFilingDueDate, com.e2open.watermill.proto.logistics.LocationDateType.AMS_FILING_DUE_DATE),
    DEFAULT(null, com.e2open.watermill.proto.logistics.LocationDateType.LOC_DATE_TYPE_UNSPECIFIED);

    private final LocationDateType value;
    private final com.e2open.watermill.proto.logistics.LocationDateType protobufValue;

    LocationDateTypeMap(LocationDateType value, com.e2open.watermill.proto.logistics.LocationDateType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.LocationDateType resolve(LocationDateType locationDateType) {
        LocationDateTypeMap[] values = LocationDateTypeMap.values();
        for (LocationDateTypeMap val : values) {
            if (val.value == locationDateType)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

