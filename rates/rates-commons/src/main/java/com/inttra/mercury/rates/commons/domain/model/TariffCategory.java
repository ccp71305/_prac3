package com.inttra.mercury.rates.commons.domain.model;

public enum TariffCategory {

    MARITIME("Maritime"),
    INLAND("Inland"),
    FEEDER("Feeder"),
    LOCAL("Local");
    private final String description;

    TariffCategory(String description) {
        this.description = description;
    }
}
