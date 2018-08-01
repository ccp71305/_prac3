package com.inttra.mercury.rates.domain.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum RateBasis {
    @JsonProperty(value="PerContainer")
    CONTAINER("Per Container"),
    @JsonProperty(value="PerDocument")
    DOCUMENT("Per Document");


    private final String description;

    RateBasis(String description) {
        this.description = description;
    }

}
