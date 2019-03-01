package com.inttra.mercury.booking.outbound.diffGenerator.model;


import lombok.Getter;

public enum ChangeType {
    Changes("Changes"),
    Additions("Newly Added"),
    Deletions("Deletions"),
    Reefer("Reefer Settings");

    @Getter
    private String description;

    ChangeType(String description) {
        this.description = description;
    }
}
