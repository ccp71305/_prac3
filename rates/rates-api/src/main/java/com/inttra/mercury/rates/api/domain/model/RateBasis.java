package com.inttra.mercury.rates.api.domain.model;

public enum RateBasis {
    CONTAINER("Per Container"),
    DOCUMENT("Per Document");


    private final String description;

    RateBasis(String description) {
        this.description = description;
    }

}
