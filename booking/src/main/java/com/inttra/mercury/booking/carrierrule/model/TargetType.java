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
    CONTEXT_CODE("Context Code", ValueType.CONTEXT_CODE),
    IS_DGS_BOOKING("Is DGS Booking", ValueType.BOOLEAN),
    BOOKING_SOURCE("Booking Source", ValueType.BOOKING_SOURCE),
    TRANSACTION_PARTY("Transaction Party", ValueType.INTTRA_COMPANY_ID),
    TRANSACTION_PARTY_WO_4F("Transaction Party WO 4F", ValueType.INTTRA_COMPANY_ID),
    BOOKING_ORIGINATED_CHANNEL("Booking Originated Channel", ValueType.CHANNEL),
    CARRIER("Carrier", ValueType.INTTRA_COMPANY_ID),
    REQUESTER("Requester", ValueType.UNLOC, ValueType.COUNTRY_CODE, ValueType.INTTRA_COMPANY_ID),
    IDP_PROVIDER("IDP Provider", ValueType.IDP_PROVIDER),
    EVENT_CODE("EVENT CODE", ValueType.EVENT_CODE),

    BOOKING_OFFICE("Booking Office", ValueType.UNLOC, ValueType.COUNTRY_CODE),
    BOOKING_STATE("Booking State", ValueType.BOOKING_STATE),
    OOG_HEIGHT("Out of Gauge Height", ValueType.FEET, ValueType.METER),
    OOG_LENGTH("Out of Gauge Length", ValueType.FEET, ValueType.METER),
    OOG_WIDTH("Out of Gauge Width", ValueType.FEET, ValueType.METER);
    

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
