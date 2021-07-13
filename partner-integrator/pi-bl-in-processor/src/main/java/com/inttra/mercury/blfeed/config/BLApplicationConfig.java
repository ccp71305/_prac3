package com.inttra.mercury.blfeed.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.common.listener.mq.MQConfig;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import io.dropwizard.db.DataSourceFactory;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

@Data
@EqualsAndHashCode(callSuper = false)
public class BLApplicationConfig extends ApplicationConfiguration {
    @JsonProperty
    @NotNull
    private MQConfig mqPickupConfig;

    @JsonProperty
    @NotNull
    private ESConfiguration blElasticSearch;

    @JsonProperty
    @NotNull
    private ESReindexConfiguration reindexESConfiguration;

    @Valid
    @NotNull
    @JsonProperty
    private DataSourceFactory database = new DataSourceFactory();

    @Valid
    @NotNull
    private DynamoDbConfig dynamoDbConfig;

    @JsonProperty
    @NotNull
    private boolean usePassThrough;

    @JsonProperty
    @NotNull
    private int listenerThreads;

    @JsonProperty("database")
    public DataSourceFactory getDataSourceFactory() {
        return database;
    }

    @JsonProperty("database")
    public void setDataSourceFactory(DataSourceFactory factory) {
        this.database = factory;
    }
}

