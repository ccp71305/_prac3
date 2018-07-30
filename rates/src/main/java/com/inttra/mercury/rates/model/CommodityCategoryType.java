package com.inttra.mercury.rates.model;

public enum CommodityCategoryType {
    FAK("FAK"),
    NAC("NAC");

    private String description;

    CommodityCategoryType(String description) {
        this.description = description;
    }
}
