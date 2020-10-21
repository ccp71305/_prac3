package com.inttra.mercury.compliance.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

@Data
@AllArgsConstructor
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@Builder
public class Results {

    @XmlElement(name = "FailuresReported", namespace = Constants.XML_NAMESPACE_COMPLIANCE)
    private boolean failureReported;

    @XmlElement(name = "Messages", namespace = Constants.XML_NAMESPACE_COMPLIANCE)
    private Messages messages;

    @XmlElement(name = "ExceptionBlock", namespace = Constants.XML_NAMESPACE_COMPLIANCE)
    private ExceptionBlock exceptionBlock;
}
