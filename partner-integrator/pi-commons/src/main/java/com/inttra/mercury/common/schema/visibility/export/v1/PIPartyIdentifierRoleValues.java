package com.inttra.mercury.common.schema.visibility.export.v1;

import javax.xml.bind.annotation.XmlEnum;
import javax.xml.bind.annotation.XmlEnumValue;
import javax.xml.bind.annotation.XmlType;


@XmlType(name = "PIPartyIdentifierRoleValues")
@XmlEnum
public enum PIPartyIdentifierRoleValues {

    @XmlEnumValue("Carrier")
    Carrier("Carrier"),
    @XmlEnumValue("Consignee")
    Consignee("Consignee"),
    @XmlEnumValue("ContractParty")
    ContractParty("ContractParty"),
    @XmlEnumValue("Forwarder")
    Forwarder("Forwarder"),
    @XmlEnumValue("FreightPayer")
    FreightPayer("FreightPayer"),
    @XmlEnumValue("Booker")
    Booker("Booker"),
    @XmlEnumValue("Shipper")
    Shipper("Shipper"),
    @XmlEnumValue("MessageRecipient")
    MessageRecipient("MessageRecipient"),
    @XmlEnumValue("MainNotifyParty")
    MainNotifyParty("MainNotifyParty"),
    @XmlEnumValue("FirstAdditionalNotifyParty")
    FirstAdditionalNotifyParty("FirstAdditionalNotifyParty"),
    @XmlEnumValue("SecondAdditionalNotifyParty")
    SecondAdditionalNotifyParty("SecondAdditionalNotifyParty"),
    @XmlEnumValue("BookingOffice")
    BookingOffice("BookingOffice");

    private final String value;

    PIPartyIdentifierRoleValues(String v) {
        value = v;
    }

    public static PIPartyIdentifierRoleValues fromValue(String v) {
        for (PIPartyIdentifierRoleValues c : PIPartyIdentifierRoleValues.values()) {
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
