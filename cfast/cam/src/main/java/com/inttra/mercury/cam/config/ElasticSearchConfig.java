package com.inttra.mercury.cam.config;

import com.inttra.mercury.config.ElasticSearchServiceConfig;
import lombok.Data;
import org.hibernate.validator.constraints.NotEmpty;

@Data
public class ElasticSearchConfig implements ElasticSearchServiceConfig {
    @NotEmpty
    private String endpointUrl;

    @NotEmpty
    private String region;

    @NotEmpty
    private String service;
    
    private String username;
    
    private String password;

    private int readTimeoutMillis = 3000;

    private int connTimeoutMillis = 3000;

    private int maxRetries = 3;
    
}
