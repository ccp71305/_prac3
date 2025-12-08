package com.inttra.mercury.visibility.wm.model;

import lombok.Getter;

public enum WatermillMessageType {
    SHIPPEO_CONTAINER_EVENT("ShippeoContainerEvent"),
    CARGO_VISIBILITY_SUBSCRIPTION("CargoVisibilitySubscription"),
    CARGO_VISIBILITY_EVENT("CargoVisibilityEvent");;

    @Getter
    private String description;

    WatermillMessageType(String description) {
        this.description = description;
    }
}
