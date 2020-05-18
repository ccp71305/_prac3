package com.inttra.mercury.vas.model.inttra.constants;

import java.util.HashMap;
import java.util.Map;

public enum Haulage {
    MERCHANT_MERCHANT("1"),
    MERCHANT_CARRIER("2"),
    CARRIER_MERCHANT("3"),
    CARRIER_CARRIER("4");

    private static final Map<String, Haulage> HAULAGE_BY_VALUE = new HashMap<>();
    static {
        for (Haulage haulage : values()) {
            HAULAGE_BY_VALUE.put(haulage.value, haulage);
        }
    }

    private final String value;

    Haulage(String value) {
        this.value = value;
    }

    public static Haulage getByValue(String value) {
        return HAULAGE_BY_VALUE.get(value);
    }

}
