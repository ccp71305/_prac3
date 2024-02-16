package com.inttra.mercury.oceanschedules.config;

import com.inttra.mercury.config.ElasticSearchServiceConfig;
import lombok.Data;
import org.hibernate.validator.constraints.NotEmpty;

import jakarta.validation.constraints.NotNull;

@Data
public class ElasticSearchConfig implements ElasticSearchServiceConfig {
    @NotNull
    @NotEmpty
    private String endpointUrl;

    private String region;

    private String service = "es";

    private String username;

    private String password;

    private int connTimeoutMillis = 3000;

    private int readTimeoutMillis = 3000;

    @NotNull
    @NotEmpty
    private String oceanschedulesIndex;

    private int maxRetries = 3;
}
