
package com.inttra.mercury.registration.model;

import javax.xml.bind.annotation.XmlEnumValue;

public enum TransactionActionIndicatorValue {

    @XmlEnumValue("Original")
    ORIGINAL("Original");
    private final String value;

    TransactionActionIndicatorValue(String v) {
        value = v;
    }

    public String value() {
        return value;
    }

    public static TransactionActionIndicatorValue fromValue(String v) {
        for (TransactionActionIndicatorValue c: TransactionActionIndicatorValue.values()) {
            if (c.value.equals(v)) {
                return c;
            }
        }
        throw new IllegalArgumentException(v);
    }

}
