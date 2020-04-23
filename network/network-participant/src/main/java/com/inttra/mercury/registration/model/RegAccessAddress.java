
package com.inttra.mercury.registration.model;

import lombok.Data;
import org.hibernate.validator.constraints.NotEmpty;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

@Data
@XmlAccessorType(XmlAccessType.FIELD)
public class RegAccessAddress {

    @XmlElement(required = true)
    @NotEmpty(message = "Address Group - Address1 is required.")
    private String address1;

    private String address2;

    private String address3;

    @XmlElement(required = true)
    @NotEmpty(message = "Address Group - City is required.")
    private String city;

    private String stateOrProvince;

    @XmlElement(required = true)
    @NotEmpty(message = "Address Group - Country is required.")
    private String country;

    private String postalCode;
}
