
package com.inttra.mercury.registration.model;

import javax.xml.bind.annotation.XmlEnumValue;

public enum SeverityValue {

    @XmlEnumValue("Info")
    INFO("Info"),
    @XmlEnumValue("Warning")
    WARNING("Warning"),
    @XmlEnumValue("Error")
    ERROR("Error"),
    @XmlEnumValue("Fatal")
    FATAL("Fatal");
    private final String value;

    SeverityValue(String v) {
        value = v;
    }

    public String value() {
        return value;
    }

    public static SeverityValue fromValue(String v) {
        for (SeverityValue c: SeverityValue.values()) {
            if (c.value.equals(v)) {
                return c;
            }
        }
        throw new IllegalArgumentException(v);
    }

}
