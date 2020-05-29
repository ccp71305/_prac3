package com.inttra.mercury.compliance.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

import static com.inttra.mercury.compliance.model.Constants.XML_NAMESPACE_COMPLIANCE;

@Data
@AllArgsConstructor
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
public class ComplianceListScreenRequest {
    @XmlElement(name = "RequestHeader", namespace = XML_NAMESPACE_COMPLIANCE)
    private RequestHeader requestHeader;

    @XmlElement(name = "RequestPayload", namespace = XML_NAMESPACE_COMPLIANCE)
    private RequestPayload requestPayload;
}
