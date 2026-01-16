package com.inttra.mercury.cargo.visibility.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public enum LocationType {
    BLReleaseOffice,
    PlaceOfPayment,
    GoodsOrigin,
    PlaceOfReceipt,
    PlaceOfDelivery,
    ProhibitedTransshipmentLocation,
    RequestedTransshipmentLocation,
    BookingOffice,
    LastNonUSPort,
    FirstUSPort,
    FirstForeignPortOfAcceptance,
    FinalPortForAMSDocumentation,
    PlaceOfLoad,
    PlaceOfDischarge;
}
