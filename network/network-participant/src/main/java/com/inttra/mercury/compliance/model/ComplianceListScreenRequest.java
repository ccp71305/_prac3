package com.inttra.mercury.compliance.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import jakarta.validation.Valid;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

@Data
@AllArgsConstructor
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {"requestHeader", "requestPayload"})
@XmlRootElement(name = "ComplianceListScreenRequest")
public class ComplianceListScreenRequest {
    @XmlElement(name = "RequestHeader", required = true)
    @NonNull
    @Valid
    private RequestHeader requestHeader;

    @XmlElement(name = "RequestPayload", required = true)
    @NonNull
    @Valid
    private RequestPayload requestPayload;
}
