package com.inttra.mercury.subscriptions.model;

import lombok.Getter;

public enum ActionType {

    EMAIL("email"),
    EDI_OUTBOUND("edioutbound");

    @Getter
    private String description;

    ActionType(String description) {
        this.description = description;
    }
}
