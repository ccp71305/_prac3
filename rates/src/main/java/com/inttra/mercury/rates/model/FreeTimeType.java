package com.inttra.mercury.rates.model;

public enum FreeTimeType {
    DEMURRAGE("Demurrage"),
    DETENTION("Detention"),
    COMBINED("Combined");

    private String description;

    private FreeTimeType(String description) {
        this.description = description;
    }
}
