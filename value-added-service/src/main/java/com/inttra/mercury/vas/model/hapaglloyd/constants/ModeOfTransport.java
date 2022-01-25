package com.inttra.mercury.vas.model.hapaglloyd.constants;

import java.util.HashMap;
import java.util.Map;

public enum ModeOfTransport {
    Combined_Rail("CR"),
    Combined_Waterway("CW"),
    Rail("RA"),
    Truck("TR"),
    Vessel("VE"),
    Waterway_Barge("WW");

    private static final Map<String, ModeOfTransport> MODE_OF_TRANSPORT_BY_VALUE = new HashMap<>();

    static {
        for (ModeOfTransport modeOfTransport : values()) {
            MODE_OF_TRANSPORT_BY_VALUE.put(modeOfTransport.value, modeOfTransport);
        }
    }

    private final String value;

    ModeOfTransport(String value) {
        this.value = value;
    }

    public static ModeOfTransport getByValue(String value) {
        return MODE_OF_TRANSPORT_BY_VALUE.get(value);
    }

    public String getValue() {
        return this.value;
    }
}
