package com.inttra.mercury.registration.model;

import javax.xml.bind.annotation.XmlEnumValue;

public enum RequestTypeValue {

    @XmlEnumValue("CreateRegistration")
    CREATE_REGISTRATION("CreateRegistration");
    private final String value;

    RequestTypeValue(String v) {
        value = v;
    }

    public String value() {
        return value;
    }

    public static RequestTypeValue fromValue(String v) {
        for (RequestTypeValue c: RequestTypeValue.values()) {
            if (c.value.equals(v)) {
                return c;
            }
        }
        throw new IllegalArgumentException(v);
    }

}
