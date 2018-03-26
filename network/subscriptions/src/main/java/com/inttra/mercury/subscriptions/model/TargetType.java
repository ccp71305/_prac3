package com.inttra.mercury.subscriptions.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

@AllArgsConstructor
public enum TargetType {

    CARGO_TYPE("CargoType"),
    PLACE_OF_RECEIPT("Place_Of_Receipt"),
    PORT_OF_LOAD("Port_Of_Load"),
    BOOKING_OFFICE("Booking_Office"),
    BOOKERS_LOCATION("Bookers_Location"),
    SHIPPER("Shipper"),
    BOOKER("Booker"),
    NOTIFIY_PARTY("Notify_Party"),
    PARTY_IDENTIFIER("Party_Identifier");

    @Getter
    private String description;

    public static TargetType convertEnum(String description) {
        for(TargetType v : values()) {
            if (v.getDescription().equalsIgnoreCase(description)) return v;
        }
        throw new IllegalArgumentException();
    }
}
