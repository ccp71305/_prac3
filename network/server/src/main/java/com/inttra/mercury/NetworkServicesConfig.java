package com.inttra.mercury;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.DatabaseAppConfig;
import com.inttra.mercury.config.ElasticSearchServiceConfig;
import com.inttra.mercury.config.ParameterStore;
import com.inttra.mercury.txtracking.config.TxTrackingESConfiguration;
import io.dropwizard.db.DataSourceFactory;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

public class NetworkServicesConfig extends ApplicationConfiguration
        implements DatabaseAppConfig, ElasticSearchServiceConfig {

    @Valid
    @NotNull
    private DataSourceFactory database;

    @JsonProperty("database")
    public void setDataSourceFactory(DataSourceFactory factory) {
        setUpCredentials(factory);
        this.database = factory;
    }

    /**
     * Assuming sensitive data is stored in AWS Parameter Store
     * and client id/password are parameter names.
     *
     * Sensitive data is delivered and decrypted at the moment of application start.
     * Parameter names are replaced with their values single time during Dropwizard configs set-up.
     */
    private void setUpCredentials(DataSourceFactory factory) {
        final ParameterStore parameterStore = new ParameterStore(factory.getUser(), factory.getPassword());
        factory.setUser(parameterStore.getValue(factory.getUser()));
        factory.setPassword(parameterStore.getValue(factory.getPassword()));
    }

    @JsonProperty("database")
    public DataSourceFactory getDataSourceFactory() {
        return database;
    }
    @Valid
    //@NotNull <-- Commented until all environments are setup.
    @JsonProperty("txTrackingElasticSearch")
    private TxTrackingESConfiguration txTrackingElasticSearch;

    @JsonProperty("txTrackingElasticSearch")
    public TxTrackingESConfiguration getTxTrackingElasticSearch() {
        return txTrackingElasticSearch;
    }

    public void setTxTrackingElasticSearch(TxTrackingESConfiguration config) {
        this.txTrackingElasticSearch = config;
    }

    public String getEndpointUrl() {
        return getTxTrackingElasticSearch().getEndpointUrl();
    }

    public String getRegion() {
        return getTxTrackingElasticSearch().getRegion();
    }

    public String getService() {
        return getTxTrackingElasticSearch().getService();
    }
}