package com.inttra.mercury;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.auth.config.EnvironmentConfig;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.DatabaseAppConfig;
import io.dropwizard.db.DataSourceFactory;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

public class AuthServiceConfig extends ApplicationConfiguration
        implements DatabaseAppConfig {

    @Valid
    @NotNull
    private DataSourceFactory database;

    @JsonProperty("environmentConfig")
    public EnvironmentConfig getEnvironmentConfig() {
        return environmentConfig;
    }

    @JsonProperty("environmentConfig")
    public void setEnvironmentConfig(EnvironmentConfig environmentConfig) {
        this.environmentConfig = environmentConfig;
    }

    private EnvironmentConfig environmentConfig;

    @JsonProperty("database")
    public void setDataSourceFactory(DataSourceFactory factory) {
        this.database = factory;
    }

    @JsonProperty("database")
    public DataSourceFactory getDataSourceFactory() {
        return database;
    }

}