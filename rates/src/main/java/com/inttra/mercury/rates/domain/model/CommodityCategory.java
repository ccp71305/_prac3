package com.inttra.mercury.rates.domain.model;

public enum CommodityCategory {
    FAK("FAK"),
    NAC("NAC");

    private final String description;

    CommodityCategory(String description) {
        this.description = description;
    }
}
