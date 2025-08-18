package com.inttra.mercury.txtracking.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.NotEmpty;
import com.inttra.mercury.cloudsdk.config.ElasticSearchServiceConfig;

@Getter
@Setter

public class TxTrackingESConfiguration implements ElasticSearchServiceConfig  {
    @JsonProperty
    @NotEmpty
    private String endpointUrl;

    @JsonProperty
    @NotEmpty
    private String region;

    @JsonProperty
    @NotEmpty
    private String service;
    
    @JsonProperty
    private String username;
    
    @JsonProperty
    private String password;

    @JsonProperty
    private int readTimeoutMillis = 3000;

    @JsonProperty
    private int connTimeoutMillis = 3000;

    @JsonProperty
    private int maxRetries = 3;
}