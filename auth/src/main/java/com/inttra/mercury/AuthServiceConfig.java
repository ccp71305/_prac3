package com.inttra.mercury;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.auth.config.AccuityConfig;
import com.inttra.mercury.auth.config.EnvironmentConfig;
import com.inttra.mercury.auth.config.PTUIConfig;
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

    private EnvironmentConfig environmentConfig;

    private AccuityConfig accuityConfig;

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
}