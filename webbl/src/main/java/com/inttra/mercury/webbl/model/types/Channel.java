package com.inttra.mercury.webbl.model.types;

import lombok.Getter;

public enum Channel {
    WEB("Web"),
    API("API"),
    EDI("EDI"),
    DESKTOP("Desktop");

    @Getter
    private final String description;

    Channel(String description) {
        this.description = description;
    }
}
