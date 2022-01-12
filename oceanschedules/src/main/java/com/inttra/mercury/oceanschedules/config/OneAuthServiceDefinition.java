package com.inttra.mercury.oceanschedules.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class OneAuthServiceDefinition {
    private String host;
    private String tokenUrl;
    private String apiKey;
    private String basicAuthUserName;
    private String basicAuthPassword;
    private long expirationTime;
}
