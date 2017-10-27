package com.inttra.mercury;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.DatabaseAppConfig;
import com.inttra.mercury.config.ElasticSearchServiceConfig;
import com.inttra.mercury.config.OktaConfig;
import com.inttra.mercury.txtracking.config.TxTrackingESConfiguration;
import io.dropwizard.db.DataSourceFactory;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

public class NetworkServicesConfig extends ApplicationConfiguration
        implements DatabaseAppConfig, ElasticSearchServiceConfig {

    @Valid
    @NotNull
    private DataSourceFactory database;

    @JsonProperty("oktaConfig")
    private OktaConfig oktaConfig;

    @JsonProperty("database")
    public void setDataSourceFactory(DataSourceFactory factory) {
        this.database = factory;
    }

    @JsonProperty("database")
    public DataSourceFactory getDataSourceFactory() {
        return database;
    }

    private MailConfig mailConfig;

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

    public OktaConfig getOktaConfig() {
        return oktaConfig;
    }

    public void setOktaConfig(OktaConfig oktaConfig) {
        this.oktaConfig = oktaConfig;
    }

    public MailConfig getMailConfig() {
        return mailConfig;
    }

    public void setMailConfig(MailConfig mailConfig) {
        this.mailConfig = mailConfig;
    }
}