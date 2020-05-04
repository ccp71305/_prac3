package com.inttra.mercury.compliance.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

@AllArgsConstructor
@NoArgsConstructor
@Data
@XmlAccessorType(XmlAccessType.FIELD)
public class Address {

    @XmlElement(name = "StressAddress", namespace = Constants.XML_NAMESPACE_COMPLIANCE)
    private String stressAddress;

    @XmlElement(name = "CityName", namespace = Constants.XML_NAMESPACE_COMPLIANCE)
    private String cityName;

    @XmlElement(name = "SubDivision", namespace = Constants.XML_NAMESPACE_COMPLIANCE)
    private String subDivision;

    @XmlElement(name = "PostalCode", namespace = Constants.XML_NAMESPACE_COMPLIANCE)
    private String postalCode;

    @XmlElement(name = "CountryCode", namespace = Constants.XML_NAMESPACE_COMPLIANCE)
    private String countryCode;

    @XmlElement(name = "CountryName", namespace = Constants.XML_NAMESPACE_COMPLIANCE)
    private String countryName;
}
