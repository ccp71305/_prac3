package com.inttra.mercury;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.auth.config.AccuityConfig;
import com.inttra.mercury.auth.config.EnvironmentConfig;
import com.inttra.mercury.auth.config.PTUIConfig;
import com.inttra.mercury.auth.config.SamlConfig;
import com.inttra.mercury.auth.config.XlogConfig;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.DatabaseAppConfig;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.security.model.TextEncryptionConfig;
import io.dropwizard.db.DataSourceFactory;
import lombok.Getter;
import lombok.Setter;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public class AuthServiceConfig extends ApplicationConfiguration
        implements DatabaseAppConfig {

    @Valid
    @NotNull
    @Getter
    @Setter
    private DataSourceFactory database;

    @Valid
    @NotNull
    @Getter
    @Setter
    private DataSourceFactory readOnlyDatabase;

    @Valid
    @NotNull
    private DataSourceFactory inttraDatabase;

    private EnvironmentConfig environmentConfig;

    private AccuityConfig accuityConfig;
    
    @Valid
    @NotNull
    private DynamoDbConfig dynamoDbConfig;

    @NotNull
    private XlogConfig xlogConfig;

    @NotNull
    private SamlConfig samlConfig;

    @Valid
    @NotNull
    @Getter
    @Setter
    private ServiceDefinition rpsServiceDefinition;

    @Valid
    @NotNull
    @Getter
    @Setter
    @JsonProperty("OFACBy")
    private String ofacCheckType;


    @Valid
    @NotNull
    @Getter
    @Setter
    @JsonProperty("textEncryptionConfig")
    private TextEncryptionConfig textEncryptionConfig;


    @JsonProperty("ptuiConfig")
    public PTUIConfig getPtuiConfig() {
        return ptuiConfig;
    }

    @JsonProperty("ptuiConfig")
    public void setPtuiConfig(PTUIConfig ptuiConfig) {
        this.ptuiConfig = ptuiConfig;
    }

    private PTUIConfig ptuiConfig;

    @JsonProperty("environmentConfig")
    public EnvironmentConfig getEnvironmentConfig() {
        return environmentConfig;
    }

    @JsonProperty("environmentConfig")
    public void setEnvironmentConfig(EnvironmentConfig environmentConfig) {
        this.environmentConfig = environmentConfig;
    }

    @JsonProperty("database")
    public void setDataSourceFactory(DataSourceFactory factory) {
        this.database = factory;
    }

    @JsonProperty("database")
    public DataSourceFactory getDataSourceFactory() {
        return database;
    }

    @JsonProperty("accuityConfig")
    public AccuityConfig getAccuityConfig() {
        return accuityConfig;
    }

    @JsonProperty("accuityConfig")
    public void setAccuityConfig(AccuityConfig accuityConfig) {
        this.accuityConfig = accuityConfig;
    }


    public DynamoDbConfig getDynamoDbConfig() {
        return dynamoDbConfig;
    }

    public void setDynamoDbConfig(DynamoDbConfig dynamoDbConfig) {
        this.dynamoDbConfig = dynamoDbConfig;
    }

    @JsonProperty("xlogConfig")
    public XlogConfig getXlogConfig() {
        return xlogConfig;
    }

    public void setXlogConfig(XlogConfig xlogConfig) {
        this.xlogConfig = xlogConfig;
    }

    @JsonProperty("samlConfig")
    public SamlConfig getSamlConfig() {
        return samlConfig;
    }

    public void setSamlConfig(SamlConfig samlConfig) {
        this.samlConfig = samlConfig;
    }

    @JsonProperty("inttraDatabase")
    public void setInttraDataSourceFactory(DataSourceFactory factory) {
        this.inttraDatabase = factory;
    }

    @JsonProperty("inttraDatabase")
    public DataSourceFactory getInttraDataSourceFactory() {
        return inttraDatabase;
    }
}
