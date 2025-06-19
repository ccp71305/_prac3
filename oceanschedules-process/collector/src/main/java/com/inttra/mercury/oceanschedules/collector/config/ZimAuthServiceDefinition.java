package com.inttra.mercury.oceanschedules.collector.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ZimAuthServiceDefinition {
    private String tokenUrl;
    @JsonProperty("grant_type")
    private String grantType;
    private String scope;
    @JsonProperty("client_id")
    private String clientId;
    @JsonProperty("client_secret")
    private String clientSecret;
    @JsonProperty("OCP_APIM_SUBSCRIPTION_KEY")
    private String OcpApimSubscriptionKey;
}
