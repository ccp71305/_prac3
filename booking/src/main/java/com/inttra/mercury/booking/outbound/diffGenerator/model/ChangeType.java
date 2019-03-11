package com.inttra.mercury.booking.outbound.diffGenerator.model;


import lombok.Getter;

public enum ChangeType {
    Changes("Change"),
    Additions("Newly Added"),
    Deletions("Deletions"),
    Reefer("Reefer Settings"),
    Hazmat("Hazmat details");

    @Getter
    private String description;

    ChangeType(String description) {
        this.description = description;
    }
}
