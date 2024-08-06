package com.inttra.mercury.oceanschedules.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.DatabaseAppConfig;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import io.dropwizard.db.DataSourceFactory;
import lombok.Data;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

@Data
public class OceanSchedulesConfig extends ApplicationConfiguration implements DatabaseAppConfig {
    @Valid
    @NotNull
    private DataSourceFactory database;
    
    @Valid
    @NotNull
    private DynamoDbConfig dynamoDbConfig;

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

    private MscAuthServiceDefinition mscAuthServiceDefinitions;
    private OneAuthServiceDefinition oneAuthServiceDefinitions;
    private ZimAuthServiceDefinition zimAuthServiceDefinitions;
    private HapagLloydAuthServiceDefinition hapagLloydAuthServiceDefinitions;
    private TimezoneServiceDefinition timezoneServiceDefinitions;

    @JsonProperty("database")
    public DataSourceFactory getDataSourceFactory() {
        return database;
    }

    @JsonProperty("database")
    public void setDataSourceFactory(DataSourceFactory factory) {
        this.database = factory;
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

    @JsonProperty("mscAuthServiceDefinitions")
    public MscAuthServiceDefinition getMscAuthServiceDefinitions() { return mscAuthServiceDefinitions; }

    public void setMscAuthServiceDefinitions(MscAuthServiceDefinition mscAuthServiceDefinitions) {
        this.mscAuthServiceDefinitions = mscAuthServiceDefinitions;
    }

    @JsonProperty("oneAuthServiceDefinitions")
    public OneAuthServiceDefinition getOneAuthServiceDefinitions() {
        return oneAuthServiceDefinitions;
    }

    public void setOneAuthServiceDefinitions(OneAuthServiceDefinition oneAuthServiceDefinitions) {
        this.oneAuthServiceDefinitions = oneAuthServiceDefinitions;
    }

    @JsonProperty("zimAuthServiceDefinitions")
    public ZimAuthServiceDefinition getZimAuthServiceDefinitions(){
        return zimAuthServiceDefinitions;
    }

    @JsonProperty("timezoneServiceDefinitions")
    public TimezoneServiceDefinition getTimezoneServiceDefinitions(){
        return timezoneServiceDefinitions;
    }

    @JsonProperty("hapagLloydAuthServiceDefinitions")
    public HapagLloydAuthServiceDefinition getHapagLloydAuthServiceDefinitions(){
        return hapagLloydAuthServiceDefinitions;
    }

    public void setZimAuthServiceDefinitions(ZimAuthServiceDefinition zimAuthServiceDefinitions){
        this.zimAuthServiceDefinitions = zimAuthServiceDefinitions;
    }
}
