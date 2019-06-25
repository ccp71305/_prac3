package com.inttra.mercury.oceanschedules.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.DatabaseAppConfig;
import com.inttra.mercury.config.ServiceDefinition;
import io.dropwizard.db.DataSourceFactory;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

@Data
public class OceanSchedulesConfig extends ApplicationConfiguration implements DatabaseAppConfig {
    @Valid
    @NotNull
    private DataSourceFactory database;
    
    @Valid
    @NotNull
    private ApiBehavior apiBehavior;
    
    @Valid
    private ServiceDiscovery serviceDiscovery;
    
    @Valid
    private Map<String, String> surroundingPortMapping;

    @Valid
    private S3Config s3Config;

    @Valid
    private SNSConfig snsConfig;

    @Valid
    private ElasticSearchConfig elasticSearchConfig;

    private List<ServiceDefinition> mercuryServiceDefinitions;
    private List<ExternalServiceDefinition> externalServiceDefinitions;

    @JsonProperty("database")
    public DataSourceFactory getDataSourceFactory() {
        return database;
    }

    @JsonProperty("database")
    public void setDataSourceFactory(DataSourceFactory factory) {
        this.database = factory;
    }

    @JsonProperty("apiBehavior")
    public ApiBehavior getApiBehavior() {
        return apiBehavior;
    }

    public void setApiBehavior(ApiBehavior apiBehavior) {
        this.apiBehavior = apiBehavior;
        if(apiBehavior.getMaxScheduleQueryResultSize() == 0) {
            apiBehavior.setMaxScheduleQueryResultSize(500);
        }
    }

    @JsonProperty("serviceDiscovery")
    public ServiceDiscovery getServiceDiscovery() {
        return serviceDiscovery;
    }

    public void setServiceDiscovery(ServiceDiscovery serviceDiscovery) {
        this.serviceDiscovery = serviceDiscovery;
    }

    @JsonProperty("surroundingPortMapping")
    public Map<String, String> getSurroundingPortMapping() {
        return surroundingPortMapping;
    }

    public void setSurroundingPortMapping(Map<String, String> surroundingPortMapping) {
        this.surroundingPortMapping = surroundingPortMapping;
    }

    @JsonProperty("s3Config")
    public S3Config getS3Config() {
        return s3Config;
    }

    public void setS3Config(S3Config s3Config) {
        this.s3Config = s3Config;
    }

    @JsonProperty("snsConfig")
    public SNSConfig getSNSConfig() {
        return snsConfig;
    }

    public void setSNSConfig(SNSConfig snsConfig) {
        this.snsConfig = snsConfig;
    }

    @JsonProperty("elasticSearchConfig")
    public ElasticSearchConfig getElasticSearchConfig() { return elasticSearchConfig; }

    public void setElasticSearchConfig(ElasticSearchConfig elasticSearchConfig) {
        this.elasticSearchConfig = elasticSearchConfig;
    }
}
