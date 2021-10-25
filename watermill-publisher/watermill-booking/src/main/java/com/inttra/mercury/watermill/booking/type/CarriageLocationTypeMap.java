package com.inttra.mercury.watermill.booking.type;

import com.e2open.watermill.proto.logistics.CarriageLocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;

public enum CarriageLocationTypeMap {
    PLACE_OF_RECEIPT(LocationType.PlaceOfReceipt, CarriageLocationType.PLACE_OF_RECEIPT),
    PLACE_OF_DELIVERY(LocationType.PlaceOfDelivery, CarriageLocationType.PLACE_OF_DELIVERY),
    PLACE_OF_LOAD(LocationType.PlaceOfLoad, CarriageLocationType.PLACE_OF_LOAD),
    PLACE_OF_DISCHARGE(LocationType.PlaceOfDischarge, CarriageLocationType.PLACE_OF_DISCHARGE),
    DEFAULT(null, CarriageLocationType.CARRIAGE_UNSPECIFIED);

    private final LocationType value;
    private final com.e2open.watermill.proto.logistics.CarriageLocationType protobufValue;

    CarriageLocationTypeMap(LocationType value, com.e2open.watermill.proto.logistics.CarriageLocationType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.CarriageLocationType resolve(LocationType value) {
        CarriageLocationTypeMap[] values = CarriageLocationTypeMap.values();
        for (CarriageLocationTypeMap val : values) {
            if (val.value == value)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}