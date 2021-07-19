package com.inttra.mercury.sefeed.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.common.config.SQSConfig;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.DatabaseAppConfig;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import io.dropwizard.db.DataSourceFactory;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

@Data
@EqualsAndHashCode(callSuper = false)
public class SEFeedApplicationConfig extends ApplicationConfiguration implements DatabaseAppConfig {
    @JsonProperty
    @NotNull
    private SQSConfig sqsPickupConfig;

    @JsonProperty
    @NotNull
    private ESConfiguration blElasticSearch;


    @JsonProperty
    @NotNull
    private int listenerThreads;

    @Valid
    @NotNull
    private DataSourceFactory database;

    @JsonProperty
    @NotNull
    private boolean usePassThrough;
    @Valid
    @NotNull
    private DynamoDbConfig dynamoDbConfig;

    @JsonProperty("database")
    public DataSourceFactory getDataSourceFactory() {
        return database;
    }

    @JsonProperty("database")
    public void setDataSourceFactory(DataSourceFactory factory) {
        this.database = factory;
    }
}

