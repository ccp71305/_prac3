package com.inttra.mercury.compliance.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
public class Party {
    @XmlElement(name = "Role", namespace = Constants.XML_NAMESPACE_COMPLIANCE, required = true)
    @NonNull
    private RoleType role;

    @XmlElement(name = "Name", namespace = Constants.XML_NAMESPACE_COMPLIANCE, required = true)
    @NonNull
    private String name;

    @XmlElement(name = "Address", namespace = Constants.XML_NAMESPACE_COMPLIANCE)
    @NonNull
    private Address address;

    @XmlElement(name = "Contacts", namespace = Constants.XML_NAMESPACE_COMPLIANCE)
    @NonNull
    private List<Contact> contactList;
}
