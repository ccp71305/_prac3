
package com.inttra.mercury.registration.model;

import javax.xml.bind.annotation.XmlEnumValue;

public enum ResponsiblePartyValue {

    @XmlEnumValue("Sender")
    SENDER("Sender"),
    @XmlEnumValue("Receiver")
    RECEIVER("Receiver");
    private final String value;

    ResponsiblePartyValue(String v) {
        value = v;
    }

    public String value() {
        return value;
    }

    public static ResponsiblePartyValue fromValue(String v) {
        for (ResponsiblePartyValue c: ResponsiblePartyValue.values()) {
            if (c.value.equals(v)) {
                return c;
            }
        }
        throw new IllegalArgumentException(v);
    }

}
