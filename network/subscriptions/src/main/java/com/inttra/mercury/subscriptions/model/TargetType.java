package com.inttra.mercury.subscriptions.model;

import lombok.Getter;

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
    PORT_PAIR_COMBINATION("Port_Pair_Combination", ValueType.PORT_PAIR_COMBINATION),
    BOOKING_STATE("Booking State", ValueType.BOOKING_STATE),
    IS_DGS_BOOKING("Is DGS Booking", ValueType.BOOLEAN),
    BOOKING_SOURCE("Booking Source", ValueType.BOOKING_SOURCE),
    TRANSACTION_PARTY("Transaction Party", ValueType.INTTRA_COMPANY_ID),
    TRANSACTION_PARTY_WO_4F("Transaction Party WO 4F", ValueType.INTTRA_COMPANY_ID),
    BOOKING_ORIGINATED_CHANNEL("Booking Originated Channel", ValueType.CHANNEL),
    CARRIER("Carrier", ValueType.INTTRA_COMPANY_ID),
    REQUESTER("Requester", ValueType.UNLOC, ValueType.COUNTRY_CODE, ValueType.INTTRA_COMPANY_ID),
    IDP_PROVIDER("IDP Provider", ValueType.IDP_PROVIDER),
    EVENT_CODE("EVENT CODE", ValueType.EVENT_CODE),
    COMPANY_LOCATION("Company Location", ValueType.UNLOC, ValueType.COUNTRY_CODE);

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
