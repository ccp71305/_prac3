package com.inttra.mercury.connections.model.connectionrules;

import lombok.Getter;

public enum DataFieldRequiredType {
    M("Mandatory"),
    O("Optional"),
    C("Conditional");

    @Getter
    private String description;

    private DataFieldRequiredType(String description) {
        this.description = description;
    }
}
