package com.inttra.mercury.registration.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import lombok.Data;

@JacksonXmlRootElement(namespace = "http://xml.inttra.com/registration/services/01", localName = "approveAccount")
@Data
public class ApproveAccount {
    @JsonProperty(value = "RegistrationRequest", required = true)
    private RegistrationRequestType registrationRequest;
}
