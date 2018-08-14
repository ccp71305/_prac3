package com.inttra.mercury.rates.domain.model;

import lombok.Getter;

@Getter
public enum CommodityCategory {
    FAK("FAK"),
    NAC("NAC"),
    UNDEFINED("UNDEFINED");

    private final String description;

    CommodityCategory(String description) {
        this.description = description;
    }
}
