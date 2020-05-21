package com.inttra.mercury.visibility.model;

import lombok.Getter;

public enum FullEmptyIndicatorCode {
    L("Full"), E("Empty"), UNKNOWN("Unknown");

    @Getter
    private String description;

    FullEmptyIndicatorCode(String description) {
        this.description = description;
    }
}
