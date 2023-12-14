package com.inttra.mercury.compliance.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
public class Party {
    @XmlElement(name = "Role", required = true)
    @NonNull
    private RoleType role;

    @XmlElement(name = "Name", required = true)
    @NonNull
    private String name;

    @XmlElement(name = "Address")
    @NonNull
    private Address address;

    @XmlElement(name = "Contacts")
    @NonNull
    private List<Contact> contactList;
}
