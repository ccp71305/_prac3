package com.inttra.mercury.subscriptions.model;

public enum TargetType {

    CARGO_TYPE("CargoType"),
    PLACE_OF_RECEIPT("Place_of_Receipt"),
    PLACE_OF_DELIVERY("Place_of_Delivery"),
    SHIPPER("Shipper"),
    BOOKER("Booker"),
    NOTIFIY_PARTY("Notify_Party");

    private String description;

    TargetType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return this.description;
    }

}
