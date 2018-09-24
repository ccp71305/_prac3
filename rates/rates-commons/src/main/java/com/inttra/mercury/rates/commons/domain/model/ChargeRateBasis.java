package com.inttra.mercury.rates.commons.domain.model;

import lombok.Getter;

@Getter
public enum ChargeRateBasis {
    CONTAINER("Per Container"),
    DOCUMENT("Per Document");

    private final String description;

    ChargeRateBasis(String description) {
        this.description = description;
    }

}
