package com.inttra.mercury.optionalvalidations.model;

import lombok.Getter;

public enum TargetType {

    PLACE_OF_RECEIPT("Place Of Receipt", ValueType.UNLOC, ValueType.COUNTRY_CODE),
    PLACE_OF_DELIVERY("Place Of Delivery", ValueType.UNLOC, ValueType.COUNTRY_CODE),
    PORT_OF_DISCHARGE("Port Of Discharge", ValueType.UNLOC, ValueType.COUNTRY_CODE),
    PORT_OF_LOAD("Port Of Load", ValueType.UNLOC, ValueType.COUNTRY_CODE),
    SUBMITTER("Submitter InttraCompanyId", ValueType.INTTRA_COMPANY_ID),
    SUBMITTER_LOCATION("Submitter's location", ValueType.UNLOC, ValueType.COUNTRY_CODE),
    BOOKER("Booker Company", ValueType.INTTRA_COMPANY_ID, ValueType.GLOBAL_PARENT_ID),
    CHANNEL("Channel name", ValueType.CHANNEL),
    PARTY_ROLE("PartyRole", ValueType.PARTY_ROLE),
    BOOKING_STATE("Booking State", ValueType.BOOKING_STATE),
    OOG_HEIGHT("OOG Height", ValueType.FEET, ValueType.METER),
    OOG_LENGTH("OOG Length", ValueType.FEET, ValueType.METER),
    OOG_WIDTH("OOG Width", ValueType.FEET, ValueType.METER),
    CONTAINER_TYPE("Container Type", ValueType.CONTAINER_TYPE),;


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
