package com.inttra.mercury.booking.networkservices.subscription.model;

import lombok.Getter;

public enum ValueType {

    CARGO_TYPE("Cargo Type"),
    UNLOC("UNLOC Code"),
    COUNTRY_CODE("Country Code"),
    NAME("Name"),
    INTTRA_COMPANY_ID("INTTRA Company Id"),
    CONTEXT_CODE("Context Code"),
    PORT_PAIR_COMBINATION("Port Pair Combination"),
    BOOKING_STATE("Booking State"),
    BOOLEAN("BOOLEAN"),
    BOOKING_SOURCE("BOOKING_SOURCE"),
    CHANNEL("Channel name"),
    IDP_PROVIDER("IDP_PROVIDER"),
    EVENT_CODE("EVENT_CODE"),
    PARTY_ROLE("PartyRole"),
    GLOBAL_PARENT_ID("Global Parent Id"),
    SHIPPER("Shipper");




    @Getter
    private String description;

    private ValueType(String description){
        this.description = description;
    }
}
