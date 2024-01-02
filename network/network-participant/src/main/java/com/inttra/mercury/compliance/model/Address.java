package com.inttra.mercury.compliance.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;

@AllArgsConstructor
@NoArgsConstructor
@Data
@XmlAccessorType(XmlAccessType.FIELD)
public class Address {

    @XmlElement(name = "StreetAddress")
    private String streetAddress;

    @XmlElement(name = "CityName")
    private String cityName;

    @XmlElement(name = "SubDivision")
    private String subDivision;

    @XmlElement(name = "PostalCode")
    private String postalCode;

    @XmlElement(name = "CountryCode")
    private String countryCode;

    @XmlElement(name = "CountryName")
    private String countryName;
}
