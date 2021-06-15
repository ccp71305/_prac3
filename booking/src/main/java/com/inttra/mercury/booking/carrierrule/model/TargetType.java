package com.inttra.mercury.booking.carrierrule.model;

import lombok.Getter;

import java.util.Arrays;


public enum TargetType {

    PLACE_OF_RECEIPT("Place Of Receipt", ValueType.UNLOC, ValueType.COUNTRY_CODE),
    PLACE_OF_DELIVERY("Place Of Delivery", ValueType.UNLOC, ValueType.COUNTRY_CODE),
    PORT_OF_DISCHARGE("Port Of Discharge", ValueType.UNLOC, ValueType.COUNTRY_CODE),
    PORT_OF_LOAD("Port Of Load", ValueType.UNLOC, ValueType.COUNTRY_CODE),
    SUBMITTER("Submitter InttraCompanyId", ValueType.INTTRA_COMPANY_ID),
    BOOKER("Booker Company", ValueType.INTTRA_COMPANY_ID, ValueType.GLOBAL_PARENT_ID),
    CHANNEL("Channel name", ValueType.CHANNEL),
    PARTY_ROLE("PartyRole", ValueType.PARTY_ROLE),
    BOOKERS_LOCATION("Bookers Location", ValueType.UNLOC, ValueType.COUNTRY_CODE),
    SUBMITTER_LOCATION("Submitter's location", ValueType.UNLOC, ValueType.COUNTRY_CODE),
    BOOKING_STATE("Booking State", ValueType.BOOKING_STATE);

    @Getter
    private String description;
    private ValueType[] supportedValueTypes;

    private TargetType(String description, ValueType... supportedTypes) {
        this.description = description;
        this.supportedValueTypes = supportedTypes;
    }

    public static TargetType convertEnum(String description) {
        return Arrays.stream(values())
                .filter(x -> x.description.equalsIgnoreCase(description))
                .findFirst().orElseThrow(IllegalArgumentException::new);
    }
}
