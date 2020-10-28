package com.inttra.mercury.compliance.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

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
