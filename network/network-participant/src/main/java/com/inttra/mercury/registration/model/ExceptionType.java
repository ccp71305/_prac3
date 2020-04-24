
package com.inttra.mercury.registration.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
public class ExceptionType {

    @XmlElement(name = "Code")
    private String code;
    @XmlElement(name = "Description")
    protected String description;
    @XmlElement(name = "Severity")
    private SeverityValue severity;
    @XmlElement(name = "Detail")
    private String detail;
}
