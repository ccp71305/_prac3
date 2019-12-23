package com.inttra.mercury.registration.model;

import javax.xml.bind.annotation.XmlEnumValue;

public enum TransactionTypeValue {

    @XmlEnumValue("Registration")
    REGISTRATION("Registration");
    private final String value;

    TransactionTypeValue(String v) {
        value = v;
    }

    public String value() {
        return value;
    }

    public static TransactionTypeValue fromValue(String v) {
        for (TransactionTypeValue c: TransactionTypeValue.values()) {
            if (c.value.equals(v)) {
                return c;
            }
        }
        throw new IllegalArgumentException(v);
    }

}
