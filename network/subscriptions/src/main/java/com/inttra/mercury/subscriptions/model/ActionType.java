package com.inttra.mercury.subscriptions.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
public enum ActionType {

    EMAIL("email"),
    EDI("edi");

    @Getter
    private String description;

}
