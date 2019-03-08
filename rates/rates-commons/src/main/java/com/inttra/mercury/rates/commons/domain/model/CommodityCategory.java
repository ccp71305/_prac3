package com.inttra.mercury.rates.commons.domain.model;

import lombok.Getter;

import static java.util.Objects.requireNonNull;

@Getter
public enum CommodityCategory {
    FAK("FAK"),
    NAC("NAC"),
    UNDEFINED("UNDEFINED");

    private final String code;

    CommodityCategory(String code) {
        requireNonNull(code);
        this.code = code;
    }
}
