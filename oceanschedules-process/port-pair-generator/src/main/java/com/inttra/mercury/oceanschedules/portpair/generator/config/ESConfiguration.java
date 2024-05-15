package com.inttra.mercury.oceanschedules.portpair.generator.config;

import com.inttra.mercury.config.ElasticSearchServiceConfig;
import lombok.Data;
import org.hibernate.validator.constraints.NotEmpty;

import jakarta.validation.constraints.NotNull;

@Data
public class ESConfiguration implements ElasticSearchServiceConfig {

    @NotNull
    @NotEmpty
    private String endpointUrl;

    private String region;

    private String service;

    private String username;

    private String password;

    private Integer numberOfShards = 3;

    private Integer numberOfReplicas = 1;

    private boolean indexingEnabled = false;

    private int connTimeoutMillis = 3000;

    private int readTimeoutMillis = 3000;

    private int maxRetries = 3;

}
