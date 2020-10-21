package com.inttra.mercury.compliance.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import javax.validation.Valid;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

import static com.inttra.mercury.compliance.model.Constants.XML_NAMESPACE_COMPLIANCE;

@Data
@AllArgsConstructor
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {"requestHeader", "requestPayload"})
@XmlRootElement(name = "ComplianceListScreenRequest" , namespace =  XML_NAMESPACE_COMPLIANCE)
public class ComplianceListScreenRequest {
    @XmlElement(name = "RequestHeader", namespace = XML_NAMESPACE_COMPLIANCE, required = true)
    @NonNull
    @Valid
    private RequestHeader requestHeader;

    @XmlElement(name = "RequestPayload", namespace = XML_NAMESPACE_COMPLIANCE, required = true)
    @NonNull
    @Valid
    private RequestPayload requestPayload;
}
