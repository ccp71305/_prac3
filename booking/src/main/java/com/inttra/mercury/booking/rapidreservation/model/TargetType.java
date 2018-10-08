package com.inttra.mercury.booking.rapidreservation.model;

import lombok.Getter;

public enum TargetType {
    PLACE_OF_RECEIPT("Place_Of_Receipt", ValueType.UNLOC, ValueType.COUNTRY_CODE),
    BOOKER("Booker", ValueType.INTTRA_COMPANY_ID),
    BOOKERS_LOCATION("Bookers Location", ValueType.UNLOC, ValueType.COUNTRY_CODE);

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
