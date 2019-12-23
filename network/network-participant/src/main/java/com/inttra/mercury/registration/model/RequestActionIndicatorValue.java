package com.inttra.mercury.registration.model;

import javax.xml.bind.annotation.XmlEnumValue;

public enum RequestActionIndicatorValue {

    @XmlEnumValue("Original")
    ORIGINAL("Original"),
    @XmlEnumValue("Resubmission")
    RESUBMISSION("Resubmission");
    private final String value;

    RequestActionIndicatorValue(String v) {
        value = v;
    }

    public String value() {
        return value;
    }

    public static RequestActionIndicatorValue fromValue(String v) {
        for (RequestActionIndicatorValue c: RequestActionIndicatorValue.values()) {
            if (c.value.equals(v)) {
                return c;
            }
        }
        throw new IllegalArgumentException(v);
    }

}
