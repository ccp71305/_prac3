package com.inttra.mercury.pi.model.types;


import lombok.Getter;

public enum HazMatSubstanceType {
    Solid("Solid"),
    Liquid("Liquid"),
    Gas("Gas");

    @Getter
    private String description;

    HazMatSubstanceType(String description) {
        this.description = description;
    }
}
