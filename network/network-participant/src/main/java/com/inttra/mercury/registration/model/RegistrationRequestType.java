package com.inttra.mercury.registration.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class RegistrationRequestType {

    @JsonProperty(value="RequestHeader", required = true)
    private RequestHeaderType requestHeader;

    @JsonProperty(value = "RequestPayload", required = true)
    private RequestPayload requestPayload;

}
