package com.inttra.mercury.subscriptions.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

@AllArgsConstructor
public enum TargetType {

    CARGO_TYPE("CargoType"),
    PLACE_OF_RECEIPT("Place_of_Receipt"),
    PORT_OF_LOAD("Port_of_Load"),
    BOOKING_OFFICE("Booking_office"),
    BOOKERS_LOCATION("Bookers_location"),
    SHIPPER("Shipper"),
    BOOKER("Booker"),
    NOTIFIY_PARTY("Notify_Party");

    @Getter
    private String description;

    public static TargetType convertEnum(String description) {
        for(TargetType v : values()) {
            if (v.getDescription().equalsIgnoreCase(description)) return v;
        }
        throw new IllegalArgumentException();
    }
}
