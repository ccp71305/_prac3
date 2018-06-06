package com.inttra.mercury;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.config.*;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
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
        this.database = factory;
    }

    @JsonProperty("database")
    public DataSourceFactory getDataSourceFactory() {
        return database;
    }

    @Valid
    //@NotNull <-- Commented until all environments are setup.
    @JsonProperty("txTrackingElasticSearch")
    private TxTrackingESConfiguration txTrackingElasticSearch;

    private DynamoDbConfig dynamoDbConfig;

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
    
    public String getUsername() {
    	return getTxTrackingElasticSearch().getUsername();
    }
    
    public String getPassword() {
    	return getTxTrackingElasticSearch().getPassword();
    }

    public int getConnTimeoutMillis() {
	return getTxTrackingElasticSearch().getConnTimeoutMillis();
    }

    public int getReadTimeoutMillis() {
	return getTxTrackingElasticSearch().getReadTimeoutMillis();
    }

    public DynamoDbConfig getDynamoDbConfig() {
        return this.dynamoDbConfig;
    }
}
