package com.inttra.mercury.rates.api.domain.model;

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
