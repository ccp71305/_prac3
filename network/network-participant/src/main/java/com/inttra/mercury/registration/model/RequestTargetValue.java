package com.inttra.mercury.registration.model;

import javax.xml.bind.annotation.XmlEnumValue;

public enum RequestTargetValue {

    @XmlEnumValue("Test")
    TEST("Test"),
    @XmlEnumValue("Production")
    PRODUCTION("Production");
    private final String value;

    RequestTargetValue(String v) {
        value = v;
    }

    public String value() {
        return value;
    }

    public static RequestTargetValue fromValue(String v) {
        for (RequestTargetValue c: RequestTargetValue.values()) {
            if (c.value.equals(v)) {
                return c;
            }
        }
        throw new IllegalArgumentException(v);
    }
}
