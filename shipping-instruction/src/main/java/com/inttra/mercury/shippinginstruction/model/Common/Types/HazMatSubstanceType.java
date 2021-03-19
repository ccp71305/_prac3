package com.inttra.mercury.shippinginstruction.model.Common.Types;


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
