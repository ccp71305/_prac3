package com.inttra.mercury.rates.api.infrastructure.dropwizard;

import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.rates.api.infrastructure.filestorage.FileStorageConfig;
import com.inttra.mercury.rates.api.infrastructure.queue.QueueConfig;
import com.inttra.mercury.rates.api.infrastructure.repository.DynamoDbOptions;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

@Data
@Builder
@EqualsAndHashCode(callSuper = false)
public class RatesApplicationConfig extends ApplicationConfiguration {

    @Valid
    @NotNull
    private DynamoDbOptions dynamoDbOptions;

    private boolean enableIngestion;

    @Valid
    @NotNull
    private FileStorageConfig fileStorageConfig;

    @Valid
    @NotNull
    private QueueConfig fileQueueConfig;

    @Valid
    @NotNull
    private QueueConfig dynamoBackpressureQueueConfig;

    private TestingPurposeConfig testingPurposeConfig;

    private boolean swaggerEnabled;
}
