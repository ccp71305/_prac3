package com.inttra.mercury.rates.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum RateBasisType {
    @JsonProperty(value="PerContainer")
    CONTAINER("Per Container"),
    @JsonProperty(value="PerDocument")
    DOCUMENT("Per Document");


    private String description;

    RateBasisType(String description) {
        this.description = description;
    }

}
