package com.inttra.mercury.booking.networkservices.subscription.model;

public enum PreferenceBasedEnhancements {

    CUSTOMS_BROKER("CustomsBroker"),
    SHIPMENT_IDENTIFYING_NUMBER("ShipmentIdentifyingNumber"),
    DGS_VARIANT("DGS CVL Code"),
    HAULAGE_PARTY_ADDRESS_CITY("HaulageParty City Name"),
    FORMAT_PSN("Format PSN for DGS"),
    SUPPLEMENT_CONTAINER_LOAD_REFERENCE("Supplement Container Load Reference");

    String code;

    PreferenceBasedEnhancements(String code) {
        this.code = code;
    }

    public String getCode(){
        return this.code;
    }
}
