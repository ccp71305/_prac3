package com.inttra.mercury.webbl.model.types;


import lombok.Getter;

public enum HazMatSubstanceType {
    Solid("Solid"),
    Liquid("Liquid"),
    Gas("Gas");

    @Getter
    private final String description;

    HazMatSubstanceType(String description) {
        this.description = description;
    }
}
