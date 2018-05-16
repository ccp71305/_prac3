package com.inttra.mercury.oceanschedules.process.loader.config;

import com.inttra.mercury.config.ElasticSearchServiceConfig;
import com.inttra.mercury.oceanschedules.process.loader.util.ElasticSearchUtil;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Setter
@Getter
public class ElasticSearchConfig implements ElasticSearchServiceConfig {
    @NotNull
    @Size(min = 1)
    private String endpointUrl;

    private String region;

    private String service = ElasticSearchUtil.AWS_SERVICE_NAME;

    private String username;

    private String password;

    private Integer numberOfShards = ElasticSearchUtil.DEFAULT_NUMBER_OF_SHARDS;

    private Integer numberOfReplicas = ElasticSearchUtil.DEFAULT_NUMBER_OF_REPLICAS;

    @NotNull
    @Size(min = 1)
    private String esAliasName;

    @NotNull
    @Size(min = 1)
    private String esIndexPrefix;

}
