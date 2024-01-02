package com.inttra.mercury.compliance.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;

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
