
package com.inttra.mercury.registration.model;

import lombok.Data;
import org.hibernate.validator.constraints.NotEmpty;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

@Data
@XmlAccessorType(XmlAccessType.FIELD)
public class RegAccessContact {

    @XmlElement(required = true)
    @NotEmpty(message = "Contact Group - Email is required.")
    private String emailAddress;

    @XmlElement(required = true)
    @NotEmpty(message = "Contact Group - FirstName is required.")
    private String firstName;

    @XmlElement(required = true)
    @NotEmpty(message = "Contact Group - LastName is required.")
    private String lastName;

    @XmlElement(required = true)
    @NotEmpty(message = "Contact Group - Phone is required.")
    private String telephoneNumber;

    @XmlElement(required = true)
    @NotEmpty(message = "Contact Group - IW Login is required.")
    private String iwLogin;
}
