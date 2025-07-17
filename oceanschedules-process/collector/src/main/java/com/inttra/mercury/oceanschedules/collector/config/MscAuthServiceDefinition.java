package com.inttra.mercury.oceanschedules.collector.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MscAuthServiceDefinition {
    private String host;
    private String tokenUrl;
    private String payloadAud;
    private String clientId;
    private String scope;
    private String clientAssertionType;
    private String clientAssertion;
    private String grantType;
    private long expirationTime;
    private String publicCertificateHashKey;
    private String privateCertificate;
}
