package com.inttra.mercury.oceanschedules.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class HapagLloydAuthServiceDefinition {
    private String tokenUrl;
    @JsonProperty("x-ibm-client-id")
    private String clientId;
    @JsonProperty("x-ibm-client-secret")
    private String clientSecret;
    private String userId;
    private String orgUnit;
    private String password;
}
