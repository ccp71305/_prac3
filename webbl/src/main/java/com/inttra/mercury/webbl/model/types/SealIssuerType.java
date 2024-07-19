package com.inttra.mercury.webbl.model.types;

import lombok.Getter;

public enum SealIssuerType {
    Carrier(1, "Carrier"),
    Customs(2, "Customs"),
    Shipper(3, "Shipper"),
    TerminalOperator(4, "TerminalOperator"),
    Veterinary(5, "Veterinary"),
    Unknown(6, "Unknown");

    @Getter
    private final int id;
    @Getter
    private final String description;

    SealIssuerType(int id, String description) {
        this.id = id;
        this.description = description;
    }

    public static SealIssuerType fromValue(int id) {
        for (SealIssuerType sealIssuerType : SealIssuerType.values()) {
            if (sealIssuerType.id == id) {
                return sealIssuerType;
            }
        }
        throw new IllegalArgumentException();
    }
}