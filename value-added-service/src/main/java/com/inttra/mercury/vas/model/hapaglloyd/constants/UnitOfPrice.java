package com.inttra.mercury.vas.model.hapaglloyd.constants;

public enum UnitOfPrice {
    CONTAINER("Container"),

    SHIPMENT("Shipment");

    private final String value;

    UnitOfPrice(String value) {
        this.value = value;
    }

    public static UnitOfPrice fromValue(String text) {
        for (UnitOfPrice b : UnitOfPrice.values()) {
            if (String.valueOf(b.value).equals(text)) {
                return b;
            }
        }
        return null;
    }

    public String getValue() {
        return value;
    }
}

