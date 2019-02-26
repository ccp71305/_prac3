package com.inttra.mercury.booking.outbound.diffGenerator.model;


import lombok.Getter;

public enum ChangeType {
    Changes("Changes"),
    Additions("Additions"),
    Deletions("Deletions"),
    Reefer("Reefer");

    @Getter
    private String description;

    ChangeType(String description) {
        this.description = description;
    }
}
