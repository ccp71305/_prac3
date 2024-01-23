package com.inttra.mercury.subscriptions.model;

import lombok.Getter;

public enum ValueType {

    CARGO_TYPE("Cargo Type"),
    UNLOC("UNLOC Code"),
    COUNTRY_CODE("Country Code"),
    NAME("Name"),
    INTTRA_COMPANY_ID("INTTRA Company Id"),
    CONTEXT_CODE("Context Code"),
    PORT_PAIR_COMBINATION("Portpair Combination"),
    BOOKING_STATE("Booking State"),
    BOOLEAN("Boolean"),
    BOOKING_SOURCE("Booking Source"),
    CHANNEL("CHANNEL"),
    IDP_PROVIDER("IDP Provider"),
    EVENT_CODE("Event Code");

    @Getter
    private String description;

    private ValueType(String description){
        this.description = description;
    }
}
