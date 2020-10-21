package com.inttra.mercury.compliance.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import static com.inttra.mercury.compliance.model.Constants.XML_NAMESPACE_COMPLIANCE;

@Data
@AllArgsConstructor
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@Builder
@XmlRootElement(name = "ComplianceListScreenResponse")
public class ComplianceListScreenResponse {

    @XmlElement(name = "ResponseHeader", namespace = XML_NAMESPACE_COMPLIANCE)
    private ResponseHeader responseHeader;

    @XmlElement(name = "Results", namespace = XML_NAMESPACE_COMPLIANCE)
    private Results results;
}
