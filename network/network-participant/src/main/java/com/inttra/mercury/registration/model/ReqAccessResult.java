
package com.inttra.mercury.registration.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

@Data
@XmlAccessorType(XmlAccessType.FIELD)
@AllArgsConstructor
@Builder
@NoArgsConstructor
public class ReqAccessResult {

    @XmlElement(required = true)
    private String externalReferenceId;
    private String iwLogin;
    private String iwuserID;
    private String contactID;
    private String companyINTTRAID;
    private String passwordLink;
    @XmlElement(name = "ExceptionBlock")
    private ExceptionBlock exceptionBlock;
}
