package com.inttra.mercury.common.schema.visibility.export.v1;

import javax.xml.bind.annotation.XmlEnum;
import javax.xml.bind.annotation.XmlEnumValue;
import javax.xml.bind.annotation.XmlType;


@XmlType(name = "PIPartyIdentifierTransactionTypeValues")
@XmlEnum
public enum PIPartyIdentifierTransactionTypeValues {

    @XmlEnumValue("Booking")
    Booking("Booking"),
    @XmlEnumValue("SI")
    SI("SI"),
    @XmlEnumValue("BL")
    BL("BL"),
    @XmlEnumValue("4F")
    FF("4F");

    private final String value;

    PIPartyIdentifierTransactionTypeValues(String v) {
        value = v;
    }

    public static PIPartyIdentifierTransactionTypeValues fromValue(String v) {
        for (PIPartyIdentifierTransactionTypeValues c : PIPartyIdentifierTransactionTypeValues.values()) {
            if (c.value.equals(v)) {
                return c;
            }
        }
        throw new IllegalArgumentException(v);
    }

    public String value() {
        return value;
    }

}
