package com.inttra.mercury.sefeed.outprocessor.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.common.config.S3Config;
import com.inttra.mercury.common.config.SQSConfig;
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
public class StatusEventPIApplicationConfig extends ApplicationConfiguration {
    @JsonProperty
    @NotNull
    private MQConfig mqPickupConfig;

    @Valid
    @NotNull
    @JsonProperty
    private DataSourceFactory database = new DataSourceFactory();

    @JsonProperty
    @NotNull
    @Valid
    private SQSConfig sqsPickupConfig;

    @JsonProperty
    @NotNull
    @Valid
    private S3Config s3WorkspaceConfig;

    @JsonProperty
    @NotNull
    @Valid
    private SQSConfig sqsDestinationConfig;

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