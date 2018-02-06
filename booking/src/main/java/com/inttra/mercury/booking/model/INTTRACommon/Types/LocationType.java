package com.inttra.mercury.booking.model.INTTRACommon.Types;

public enum LocationType {
    BLReleaseOffice("BL Release Office"),
    PlaceOfPayment("Place of Payment"),
    GoodsOrigin("Goods Origin"),
    PlaceOfReceipt("Place of Receipt"),
    PlaceOfDelivery("Place of Delivery"),
    ProhibitedTransshipmentLocation("Prohibited Transshipment Location"),
    RequestedTransshipmentLocation("Requested Transshipment Location"),
    BookingOffice("Booking Office"),
    LastNonUSPort("Last Non-US Port"),
    FirstUSPort("First US Port"),
    FirstForeignPortOfAcceptance("First Foreign Port of Acceptance"),
    FinalPortForAMSDocumentation("Final Port For AMS Documentation");


    private String description;

    private LocationType(String description){
        this.description = description;
    }

    public  String getDescription(){
        return this.description;
    }
}
