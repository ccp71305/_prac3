
package com.inttra.mercury.registration.model;

import javax.xml.bind.annotation.XmlEnumValue;

public enum TransactionChannelValue {

    @XmlEnumValue("DirectWebService")
    DIRECT_WEB_SERVICE("DirectWebService");
    private final String value;

    TransactionChannelValue(String v) {
        value = v;
    }

    public String value() {
        return value;
    }

    public static TransactionChannelValue fromValue(String v) {
        for (TransactionChannelValue c: TransactionChannelValue.values()) {
            if (c.value.equals(v)) {
                return c;
            }
        }
        throw new IllegalArgumentException(v);
    }

}
