package com.inttra.mercury.watermill.bookingaperak.type;

import com.e2open.watermill.proto.logistics.TransactionLocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;

public enum TransactionLocationTypeMap {
    LAST_NON_US_PORT(LocationType.LastNonUSPort, TransactionLocationType.TRANSACTION_LOCATION_TYPE_LAST_NON_US_PORT),
    FIRST_US_PORT(LocationType.FirstUSPort, TransactionLocationType.TRANSACTION_LOCATION_TYPE_FIRST_US_PORT),
    FIRST_FOREIGN_PORT_OF_ACCEPTANCE(LocationType.FirstForeignPortOfAcceptance, TransactionLocationType.TRANSACTION_LOCATION_TYPE_FIRST_FOREIGN_PORT_OF_ACCEPTANCE),
    FINAL_PORT_FOR_AMS_DOCUMENTATION(LocationType.FinalPortForAMSDocumentation, TransactionLocationType.TRANSACTION_LOCATION_TYPE_FINAL_PORT_FOR_AMS_DOCUMENTATION),
    PLACE_OF_DELIVERY(LocationType.PlaceOfDelivery, TransactionLocationType.TRANSACTION_LOCATION_TYPE_PLACE_OF_DELIVERY),
    PLACE_OF_RECEIPT(LocationType.PlaceOfReceipt, TransactionLocationType.TRANSACTION_LOCATION_TYPE_PLACE_OF_RECEIPT),
    PLACE_OF_LOAD(LocationType.PlaceOfLoad, TransactionLocationType.TRANSACTION_LOCATION_TYPE_PORT_OF_LOAD),
    PLACE_OF_DISCHARGE(LocationType.PlaceOfDischarge, TransactionLocationType.TRANSACTION_LOCATION_TYPE_PORT_OF_DISCHARGE),
    BL_RELEASE_OFFICE(LocationType.BLReleaseOffice, TransactionLocationType.TRANSACTION_LOCATION_TYPE_BL_RELEASE_OFFICE),
    PLACE_OF_PAYMENT(LocationType.PlaceOfPayment, TransactionLocationType.TRANSACTION_LOCATION_TYPE_PLACE_OF_PAYMENT),
    GOODS_ORIGIN(LocationType.GoodsOrigin, TransactionLocationType.TRANSACTION_LOCATION_TYPE_GOODS_ORIGIN),
    PROHIBITED_TRANSSHIPMENT_LOCATION(LocationType.ProhibitedTransshipmentLocation, TransactionLocationType.TRANSACTION_LOCATION_TYPE_PROHIBITED_TRANSSHIPMENT_LOCATION),
    REQUESTED_TRANSSHIPMENT_LOCATION(LocationType.RequestedTransshipmentLocation, TransactionLocationType.TRANSACTION_LOCATION_TYPE_REQUESTED_TRANSSHIPMENT_LOCATION),
    BOOKING_OFFICE(LocationType.BookingOffice, TransactionLocationType.TRANSACTION_LOCATION_TYPE_BOOKING_OFFICE),
    DEFAULT(null, TransactionLocationType.TRANSACTION_LOCATION_TYPE_UNSPECIFIED);

    private final LocationType value;
    private final TransactionLocationType protobufValue;

    TransactionLocationTypeMap(LocationType value, TransactionLocationType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static TransactionLocationType resolve(LocationType locationType) {
        TransactionLocationTypeMap[] values = TransactionLocationTypeMap.values();
        for (TransactionLocationTypeMap val : values) {
            if (val.value == locationType)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

