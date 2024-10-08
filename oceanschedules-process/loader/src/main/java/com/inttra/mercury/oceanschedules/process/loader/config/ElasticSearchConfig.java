package com.inttra.mercury.oceanschedules.process.loader.config;

import com.inttra.mercury.config.ElasticSearchServiceConfig;
import com.inttra.mercury.oceanschedules.process.loader.util.ElasticSearchUtil;
import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Setter
@Getter
public class ElasticSearchConfig implements ElasticSearchServiceConfig {
    @NotNull
    @Size(min = 1)
    private String endpointUrl;

    @NotNull
    @Min(1)
    private Integer esPort = ElasticSearchUtil.DEFAULT_PORT;

    private String region;

    @NotNull
    @Size(min = 1)
    private String service = ElasticSearchUtil.AWS_SERVICE_NAME;

    private String username;

    private String password;

    @NotNull
    private Integer numberOfShards = ElasticSearchUtil.DEFAULT_NUMBER_OF_SHARDS;

    @NotNull
    private Integer numberOfReplicas = ElasticSearchUtil.DEFAULT_NUMBER_OF_REPLICAS;

    @NotNull
    @Size(min = 1)
    private String esAliasName = ElasticSearchUtil.OCEANSCHEDULES_ALIAS_NAME;

    @NotNull
    @Size(min = 1)
    private String esIndexPrefix = ElasticSearchUtil.OCEANSCHEDULES_INDEX_PREFIX;

    @NotNull
    @Size(min = 1)
    private String esResourceType = ElasticSearchUtil.OCEANSCHEDULES_RESOURCE_TYPE;

    private int connTimeoutMillis = ElasticSearchUtil.COUNT_TIMEOUT_MILLS;

    private int readTimeoutMillis = ElasticSearchUtil.READ_TIMEOUT_MILLS;

    private int maxRetries;


}
