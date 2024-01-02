package com.inttra.mercury.compliance.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@Data
@AllArgsConstructor
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@Builder
@XmlRootElement(name = "ComplianceListScreenResponse")
public class ComplianceListScreenResponse {

    @XmlElement(name = "ResponseHeader")
    private ResponseHeader responseHeader;

    @XmlElement(name = "Results")
    private Results results;
}
