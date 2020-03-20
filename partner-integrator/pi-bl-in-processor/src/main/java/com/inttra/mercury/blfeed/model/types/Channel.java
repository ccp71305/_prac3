package com.inttra.mercury.blfeed.model.types;

import lombok.Getter;

public enum Channel {
    WEB("Web"),
    API("API"),
    EDI("EDI"),
    DESKTOP("Desktop");

    @Getter
    private String description;

    Channel(String description) {
        this.description = description;
    }
}
