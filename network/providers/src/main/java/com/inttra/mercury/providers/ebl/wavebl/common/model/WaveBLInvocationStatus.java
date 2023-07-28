package com.inttra.mercury.providers.ebl.wavebl.common.model;

import com.inttra.mercury.providers.common.model.status.Status;
import lombok.Getter;

public enum WaveBLInvocationStatus implements Status {
    NONE("None"),
    REGISTRATION_SUBMITTED("Registration Submitted"),
    ERROR("Error"),
    CONNECTION_REQUESTED("Connection Requested"),
    CONNECTED ("Connected");

    @Getter
    private String displayValue;

    private WaveBLInvocationStatus(String displayValue) {
        this.displayValue = displayValue;
    }
}
