package com.inttra.mercury.rates.commons.domain.model;

public enum FreeTimeType {
    DEMURRAGE("Demurrage"),
    DETENTION("Detention"),
    COMBINED("Combined");

    private final String description;

    FreeTimeType(String description) {
        this.description = description;
    }
}
