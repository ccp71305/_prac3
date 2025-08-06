package com.inttra.mercury.webbl.model;

import lombok.Getter;

public enum DocumentStatusType {
    DRAFT(1),
    FINAL(2),
    NA(3);

    @Getter
    private final int type;

    DocumentStatusType(int i) {
        this.type = i;
    }

    public static DocumentStatusType fromValue(int value) {
        for (DocumentStatusType type : DocumentStatusType.values()) {
            if (type.getType() == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid DocumentStatusType value: " + value);
    }
}
