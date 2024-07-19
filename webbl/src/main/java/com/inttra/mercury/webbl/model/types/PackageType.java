package com.inttra.mercury.webbl.model.types;

import lombok.Getter;

public enum PackageType {
    OUTER(1),
    INNER(2),
    INNERINNER(3);

    @Getter
    private final int id;

    PackageType(int id) {
        this.id = id;
    }

    public static PackageType fromValue(int id) {
        for (PackageType packageType : PackageType.values()) {
            if (packageType.id == id) {
                return packageType;
            }
        }
        throw new IllegalArgumentException();
    }
}