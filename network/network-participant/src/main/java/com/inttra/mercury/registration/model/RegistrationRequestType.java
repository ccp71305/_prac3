package com.inttra.mercury.registration.model;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;

@Data
@XmlType(name = "", propOrder = {"requestHeader", "requestPayload"})
@XmlAccessorType(XmlAccessType.FIELD)
public class RegistrationRequestType {

    @XmlElement(name = "RequestHeader", required = true)
    @NotNull(message = "Request header  cannot be null")
    private RequestHeaderType requestHeader;

    @XmlElement(name = "RequestPayload", required = true)
    @NotNull(message = "Request payload cannot be null")
    private RequestPayload requestPayload;

}
