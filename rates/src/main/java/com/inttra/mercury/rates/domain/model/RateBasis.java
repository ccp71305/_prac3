package com.inttra.mercury.rates.domain.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum RateBasis {
    CONTAINER("Per Container"),
    DOCUMENT("Per Document");


    private final String description;

    RateBasis(String description) {
        this.description = description;
    }

}
