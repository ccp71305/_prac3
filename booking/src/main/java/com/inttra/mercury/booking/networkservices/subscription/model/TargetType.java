package com.inttra.mercury.booking.networkservices.subscription.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

public enum TargetType {

    CARGO_TYPE("CargoType", ValueType.CARGO_TYPE),
    PLACE_OF_RECEIPT("Place Of Receipt", ValueType.UNLOC, ValueType.COUNTRY_CODE),
    PORT_OF_LOAD("Port Of Load", ValueType.UNLOC, ValueType.COUNTRY_CODE),
    BOOKING_OFFICE("Booking Office", ValueType.UNLOC, ValueType.COUNTRY_CODE),
    BOOKERS_LOCATION("Bookers Location", ValueType.UNLOC, ValueType.COUNTRY_CODE),
    SHIPPER("Shipper", ValueType.INTTRA_COMPANY_ID),
    BOOKER("Booker", ValueType.INTTRA_COMPANY_ID),
    NOTIFY_PARTY("Notify Party", ValueType.INTTRA_COMPANY_ID),
    CONTEXT_CODE("Context Code", ValueType.CONTEXT_CODE),
    BOOKING_STATE("Booking State", ValueType.BOOKING_STATE),
    IS_DGS_BOOKING("Is DGS Booking", ValueType.BOOLEAN),
    BOOKING_SOURCE("Booking Source", ValueType.BOOKING_SOURCE);

    @Getter
    private String description;
    private ValueType[] supportedValueTypes;
    
    private TargetType(String description, ValueType... supportedTypes) {
        this.description = description;
        this.supportedValueTypes = supportedTypes;
    }
    
    public static TargetType convertEnum(String description) {
        for(TargetType v : values()) {
            if (v.getDescription().equalsIgnoreCase(description)) return v;
        }
        throw new IllegalArgumentException();
    }
}
