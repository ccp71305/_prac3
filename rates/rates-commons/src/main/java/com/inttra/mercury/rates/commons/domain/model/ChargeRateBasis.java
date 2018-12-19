package com.inttra.mercury.rates.commons.domain.model;

import lombok.Getter;

@Getter
public enum ChargeRateBasis {
    PER_CONTAINER("Per Container"),
    PER_DOCUMENT("Per Document"),
    PER_TON("Per Ton"),
    PER_OCEAN_FREIGHT("Per Ocean Freight");

    private final String description;

    ChargeRateBasis(String description) {
        this.description = description;
    }
}
