package com.inttra.mercury.rates.domain.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum FreeTimeType {
    @JsonProperty(value="Demurrage")
    DEMURRAGE("Demurrage"),
    @JsonProperty(value="Detention")
    DETENTION("Detention"),
    @JsonProperty(value="Combined")
    COMBINED("Combined");

    private String description;

    FreeTimeType(String description) {
        this.description = description;
    }
}
