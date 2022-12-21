package com.inttra.mercury.booking.model.INTTRACommon.Types;

import lombok.Getter;

public enum PackageType {
    OUTER("OUTER"),
    INNER("INNER"),
    INNERINNER("INNER INNER"),
    SINGLELINE("OUTER");

    @Getter
    private String description;

    PackageType(String description) {
        this.description = description;
    }
}
