package com.inttra.mercury.rates.model;

public enum TariffCategoryType {

    MARITIME("Maritime"),
    INLAND("Inland"),
    FEEDER("Feeder"),
    LOCAL("Local");
    private String description;

    private TariffCategoryType(String description) {
        this.description = description;
    }

}
