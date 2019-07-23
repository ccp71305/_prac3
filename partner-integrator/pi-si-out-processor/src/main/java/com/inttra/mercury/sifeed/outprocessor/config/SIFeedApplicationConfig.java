package com.inttra.mercury.sifeed.outprocessor.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.common.config.S3Config;
import com.inttra.mercury.common.config.SQSConfig;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

@Data
@Builder
@EqualsAndHashCode(callSuper = false)
public class SIFeedApplicationConfig extends ApplicationConfiguration {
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

}