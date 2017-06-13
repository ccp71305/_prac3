package com.inttra.mercury.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.dropwizard.Configuration;
import io.dropwizard.client.JerseyClientConfiguration;
import io.dropwizard.db.DataSourceFactory;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

/**
 * ApplicationConfiguration for dropwizard yml
 */
public class ApplicationConfiguration extends Configuration {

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

    @Valid
    private JerseyClientConfiguration jerseyClient = new JerseyClientConfiguration();

    @Valid
    @NotNull
    @JsonProperty("securityResources")
    private SecurityResources securityResources;

    @JsonProperty("jerseyClient")
    public JerseyClientConfiguration getJerseyClientConfiguration() {
        return jerseyClient;
    }

    public void setJerseyClient(JerseyClientConfiguration jerseyClient) {
        this.jerseyClient = jerseyClient;
    }

    @JsonProperty("securityResources")
    public SecurityResources getSecurityResources() {
        return securityResources;
    }

    public void setSecurityResources(SecurityResources securityResources) {
        this.securityResources = securityResources;
    }


    @Valid
    @NotNull
    @JsonProperty("txTrackingElasticSearch")
    private TxTrackingESConfiguration txTrackingElasticSearch;

    @JsonProperty("txTrackingElasticSearch")
    public TxTrackingESConfiguration getTxTrackingElasticSearch() {
        return txTrackingElasticSearch;
    }

    public void setTxTrackingElasticSearch(TxTrackingESConfiguration config) {
        this.txTrackingElasticSearch = config;
    }


}
