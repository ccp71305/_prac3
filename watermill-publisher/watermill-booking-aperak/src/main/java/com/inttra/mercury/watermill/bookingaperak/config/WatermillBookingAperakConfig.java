package com.inttra.mercury.watermill.bookingaperak.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.watermill.commons.config.S3Config;
import com.inttra.mercury.watermill.commons.config.SQSConfig;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

@Data
@EqualsAndHashCode(callSuper = false)
public class WatermillBookingAperakConfig extends ApplicationConfiguration {
    @JsonProperty
    @NotNull
    private boolean usePassThrough;

    @JsonProperty
    @NotNull
    private int listenerThreads;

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
    private String snsEventTopicArn;

    @JsonProperty
    @NotNull
    private WatermillServiceConfig watermillServiceConfig;
}

