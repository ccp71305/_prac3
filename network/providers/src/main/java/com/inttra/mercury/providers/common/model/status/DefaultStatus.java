package com.inttra.mercury.providers.common.model.status;

import lombok.Getter;

public enum DefaultStatus implements Status{
    NONE("None");

    @Getter
    private String displayValue;

    private DefaultStatus(String displayValue) {
        this.displayValue = displayValue;
    }
}
