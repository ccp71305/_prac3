package com.inttra.mercury.vas.model.hapaglloyd.constants;

public enum CargoType {
    OOG("OOG"),

    DRY("DRY"),

    REEFER("REEFER"),

    NON_OPERATIVE_REEFER("NON_OPERATIVE_REEFER");

    private final String value;

    CargoType(String value) {
        this.value = value;
    }

    public static CargoType fromValue(String text) {
        for (CargoType b : CargoType.values()) {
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
