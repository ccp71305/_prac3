package com.inttra.mercury.compliance.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.xml.bind.annotation.XmlElement;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Results {
    private boolean failureReported;

    @XmlElement(name = "", namespace = Constants.XML_NAMESPACE_COMPLIANCE)
    private Messages messages;

    @XmlElement(name = "", namespace = Constants.XML_NAMESPACE_COMPLIANCE)
    private ExceptionBlock exceptionBlock;
}
