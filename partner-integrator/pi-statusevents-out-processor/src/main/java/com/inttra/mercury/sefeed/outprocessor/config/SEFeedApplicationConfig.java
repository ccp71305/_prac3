package com.inttra.mercury.sefeed.outprocessor.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.common.config.S3Config;
import com.inttra.mercury.common.config.SQSConfig;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

@Data
@EqualsAndHashCode(callSuper = false)
public class SEFeedApplicationConfig extends ApplicationConfiguration {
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
    private SQSConfig sqsDistributorConfig;


    @JsonProperty
    @NotNull
    @Valid
    private SQSConfig sqsRestDistributorConfig;

    @JsonProperty
    @NotNull
    @Valid
    private WatermillPublisherConfig watermillPublisherConfig;

    @JsonProperty
    @NotNull
    private boolean usePassThrough;

    @Valid
    @NotNull
    private DynamoDbConfig dynamoDbConfig;

    @Valid
    @NotNull
    private String txTrackingEventTopicArn;

    @Valid
    @NotNull
    private boolean enableLoggingPayload;
}