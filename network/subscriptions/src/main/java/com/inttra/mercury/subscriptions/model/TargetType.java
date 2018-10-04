package com.inttra.mercury.subscriptions.model;

import lombok.Getter;

public enum TargetType {

    CARGO_TYPE("CargoType", ValueType.CARGO_TYPE),
    PLACE_OF_RECEIPT("Place_Of_Receipt", ValueType.UNLOC, ValueType.COUNTRY_CODE),
    PORT_OF_LOAD("Port_Of_Load", ValueType.UNLOC, ValueType.COUNTRY_CODE),
    BOOKING_OFFICE("Booking_Office", ValueType.UNLOC, ValueType.COUNTRY_CODE),
    BOOKERS_LOCATION("Bookers_Location", ValueType.UNLOC, ValueType.COUNTRY_CODE),
    SHIPPER("Shipper", ValueType.INTTRA_COMPANY_ID),
    BOOKER("Booker", ValueType.INTTRA_COMPANY_ID),
    NOTIFY_PARTY("Notify_Party", ValueType.INTTRA_COMPANY_ID),
    CONTEXT_CODE("Context_Code", ValueType.CONTEXT_CODE),
    PORT_PAIR_COMBINATION("Port_Pair_Combination", ValueType.PORT_PAIR_COMBINATION),
    BOOKING_STATE("Booking_State", ValueType.BOOKING_STATE),
    IS_DGS_BOOKING("Is_DGS_Booking", ValueType.BOOLEAN);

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
