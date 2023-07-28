package com.inttra.mercury.providers.ebl.testProvider.model;

import com.inttra.mercury.providers.common.model.status.Status;
import lombok.Getter;

public enum TestProviderStatus implements Status {
    NONE("None"),
    SUCCESS("Success"),
    FAILURE("Failure");

    @Getter
    private String displayValue;

    private TestProviderStatus(String displayValue) {
        this.displayValue = displayValue;
    }
}
