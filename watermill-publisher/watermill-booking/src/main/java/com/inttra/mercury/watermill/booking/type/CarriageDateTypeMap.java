package com.inttra.mercury.watermill.booking.type;

import com.e2open.watermill.proto.logistics.CarriageDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;

public enum CarriageDateTypeMap {
    ESTIMATED_ARRIVAL_DATE(LocationDateType.EstimatedArrivalDate, CarriageDateType.CARRIAGE_DATE_TYPE_ESTIMATED_ARRIVAL_DATE),
    ESTIMATED_DEPARTURE_DATE(LocationDateType.EstimatedDepartureDate, CarriageDateType.CARRIAGE_DATE_TYPE_ESTIMATED_DEPARTURE_DATE),
    CLOSING_DATE(LocationDateType.ClosingDate, CarriageDateType.CARRIAGE_DATE_TYPE_CLOSING_DATE),
    DEFAULT(null, CarriageDateType.CARRIAGE_DATE_TYPE_UNSPECIFIED);

    private final LocationDateType value;
    private final com.e2open.watermill.proto.logistics.CarriageDateType protobufValue;

    CarriageDateTypeMap(LocationDateType value, com.e2open.watermill.proto.logistics.CarriageDateType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.CarriageDateType resolve(LocationDateType value) {
        CarriageDateTypeMap[] values = CarriageDateTypeMap.values();
        for (CarriageDateTypeMap val : values) {
            if (val.value == value)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

