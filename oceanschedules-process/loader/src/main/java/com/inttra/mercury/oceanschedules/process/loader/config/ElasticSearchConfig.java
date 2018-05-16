package com.inttra.mercury.oceanschedules.process.loader.config;

import com.inttra.mercury.config.ElasticSearchServiceConfig;
import com.inttra.mercury.oceanschedules.process.loader.util.ElasticsearchUtil;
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

    private String service = ElasticsearchUtil.AWS_SERVICE_NAME;

    private String username;

    private String password;

    private Integer numberOfShards = 3;

    private Integer numberOfReplicas = 1;

    @NotNull
    @Size(min = 1)
    private String esIndexBaseName;

}
