package com.inttra.mercury.booking.model.INTTRACommon.Types;

import lombok.Getter;

public enum AcidConcentrationType {
    PIW("Percent Acid to Water");

    @Getter
    private String description;

    AcidConcentrationType(String description) {
        this.description = description;
    }
}
