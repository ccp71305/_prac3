package com.inttra.mercury.watermill.booking.type;

import com.e2open.watermill.proto.logistics.TransportLegLocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;

public enum TransportLegLocationTypeMap {
    PLACE_OF_RECEIPT(LocationType.PlaceOfReceipt, TransportLegLocationType.PLACE_OF_RECEIPT),
    PLACE_OF_DELIVERY(LocationType.PlaceOfDelivery, TransportLegLocationType.PLACE_OF_DELIVERY),
    PLACE_OF_LOAD(LocationType.PlaceOfLoad, TransportLegLocationType.PLACE_OF_LOAD),
    PLACE_OF_DISCHARGE(LocationType.PlaceOfDischarge, TransportLegLocationType.PLACE_OF_DISCHARGE),
    DEFAULT(null, TransportLegLocationType.TRANSPORT_LEG_UNSPECIFIED);

    private final LocationType value;
    private final com.e2open.watermill.proto.logistics.TransportLegLocationType protobufValue;

    TransportLegLocationTypeMap(LocationType value, com.e2open.watermill.proto.logistics.TransportLegLocationType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.TransportLegLocationType resolve(LocationType value) {
        TransportLegLocationTypeMap[] values = TransportLegLocationTypeMap.values();
        for (TransportLegLocationTypeMap val : values) {
            if (val.value == value)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}