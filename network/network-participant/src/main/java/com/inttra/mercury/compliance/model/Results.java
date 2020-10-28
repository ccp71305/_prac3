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

    @XmlElement(name = "FailuresReported")
    private boolean failureReported;

    @XmlElement(name = "Messages")
    private Messages messages;

    @XmlElement(name = "ExceptionBlock")
    private ExceptionBlock exceptionBlock;
}
