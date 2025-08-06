package com.inttra.mercury.webbl.model;

import lombok.Getter;

public enum DocumentType {
    NEGOTIABLE(1),
    SEAWAY_BILL(2),
    EXPRESS(3);

    @Getter
    private final int type;

    DocumentType(int i) {
        this.type = i;
    }

    public static DocumentType fromValue(int value) {
        for (DocumentType type : DocumentType.values()) {
            if (type.getType() == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid DocumentType value: " + value);
    }
}
