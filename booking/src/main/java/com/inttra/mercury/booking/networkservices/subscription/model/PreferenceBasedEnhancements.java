package com.inttra.mercury.booking.networkservices.subscription.model;

public enum PreferenceBasedEnhancements {

    CUSTOMS_BROKER("CustomsBroker"),
    SHIPMENT_IDENTIFYING_NUMBER("ShipmentIdentifyingNumber"),
    DGS_VARIANT("DGS CVL Code"),
    PARTY_ADDRESS_CITY("Party City");

    String code;

    PreferenceBasedEnhancements(String code) {
        this.code = code;
    }

    public String getCode(){
        return this.code;
    }
}
