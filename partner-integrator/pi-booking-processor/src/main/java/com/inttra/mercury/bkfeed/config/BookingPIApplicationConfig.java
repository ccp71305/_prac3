package com.inttra.mercury.bkfeed.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.common.listener.mq.MQConfig;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import io.dropwizard.db.DataSourceFactory;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

@Data
@Builder
@EqualsAndHashCode(callSuper = false)
public class BookingPIApplicationConfig extends ApplicationConfiguration {
    @JsonProperty
    @NotNull
    private MQConfig mqPickupConfig;

    @JsonProperty
    @NotNull
    private MQConfig mqSOConfig;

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

