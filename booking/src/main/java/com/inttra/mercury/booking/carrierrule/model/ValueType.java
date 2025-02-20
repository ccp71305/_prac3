package com.inttra.mercury.booking.carrierrule.model;

import lombok.Getter;

public enum ValueType {

    UNLOC("UNLOC Code"),
    COUNTRY_CODE("Country Code"),
    INTTRA_COMPANY_ID("INTTRA Company Id"),
    CHANNEL("Channel name"),
    PARTY_ROLE("PartyRole"),
    BOOKING_STATE("Booking State"),
    CONTEXT_CODE("Context Code"),
    GLOBAL_PARENT_ID("Global Parent Id"),
    IDP_PROVIDER("IDP_PROVIDER"),
    EVENT_CODE("EVENT_CODE"),
    BOOLEAN("BOOLEAN"),
    BOOKING_SOURCE("BOOKING_SOURCE"),
    FEET("Dimension in Feet"),
    METER("Dimension in Metre");


    @Getter
    private String description;

    private ValueType(String description){
        this.description = description;
    }
}
