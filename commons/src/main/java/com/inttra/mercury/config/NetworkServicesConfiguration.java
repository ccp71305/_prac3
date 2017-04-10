package com.inttra.mercury.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.dropwizard.db.DataSourceFactory;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

/**
 * NetworkServicesConfiguration
 */
public class NetworkServicesConfiguration extends io.dropwizard.Configuration {

    @Valid
    @NotNull
    @JsonProperty
    private ApplicationConfiguration applicationConfiguration = new ApplicationConfiguration();

    public ApplicationConfiguration getApplicationConfiguration() {
        return applicationConfiguration;
    }

    @Valid
    @NotNull
    private DataSourceFactory database = new DataSourceFactory();

    @JsonProperty("database")
    public void setDataSourceFactory(DataSourceFactory factory) {
        this.database = factory;
    }

    @JsonProperty("database")
    public DataSourceFactory getDataSourceFactory() {
        return database;
    }

}
