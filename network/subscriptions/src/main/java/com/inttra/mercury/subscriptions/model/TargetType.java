package com.inttra.mercury.subscriptions.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

@AllArgsConstructor
public enum TargetType {

    CARGO_TYPE("CargoType"),
    PLACE_OF_RECEIPT("Place_of_Receipt"),
    PLACE_OF_DELIVERY("Place_of_Delivery"),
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
