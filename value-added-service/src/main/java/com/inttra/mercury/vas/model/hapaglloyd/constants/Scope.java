package com.inttra.mercury.vas.model.hapaglloyd.constants;

public enum Scope {
    CONTAINER("Container"),

    SHIPMENT("Shipment");

    private String value;

    Scope(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static Scope fromValue(String text) {
        for (Scope b : Scope.values()) {
            if (String.valueOf(b.value).equals(text)) {
                return b;
            }
        }
        return null;
    }
}
