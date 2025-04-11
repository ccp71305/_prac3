package com.inttra.mercury.optionalvalidations.model;

import lombok.Getter;

public enum ValueType {

    UNLOC("UNLOC Code"),
    COUNTRY_CODE("Country Code"),
    INTTRA_COMPANY_ID("INTTRA Company Id"),
    CHANNEL("Channel name"),
    PARTY_ROLE("PartyRole"),
    BOOKING_STATE("Booking State"),
    GLOBAL_PARENT_ID("Global Parent Id"),
    FEET("FEET"),
    METER("METER"),
    CONTAINER_TYPE("Container Type");


    @Getter
    private String description;

    private ValueType(String description){
        this.description = description;
    }
}
