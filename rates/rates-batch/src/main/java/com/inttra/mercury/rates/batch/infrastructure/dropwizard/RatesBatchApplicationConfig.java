package com.inttra.mercury.rates.batch.infrastructure.dropwizard;

import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.rates.batch.infrastructure.appianway.RatesAppianWayConfig;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.FileStorageConfig;
import com.inttra.mercury.rates.batch.infrastructure.queue.QueueConfig;
import com.inttra.mercury.rates.commons.infrastructure.aliases.CompanyNameToIdConfig;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.CachingConfig;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.CachingConfigsProvider;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.PodConfiguration;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.TestingPurposeConfig;
import com.inttra.mercury.rates.commons.infrastructure.repository.DynamoDbOptions;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@Builder
@EqualsAndHashCode(callSuper = false)
public class RatesBatchApplicationConfig extends ApplicationConfiguration implements CachingConfigsProvider {
    @Valid
    @NotNull
    private DynamoDbOptions dynamoDbOptions;

    @Valid
    @NotNull
    private FileStorageConfig fileStorageConfig;

    @Valid
    @NotNull
    private List<CachingConfig> cachingConfigs;

    @Valid
    @NotNull
    private QueueConfig fileQueueConfig;

    @Valid
    @NotNull
    private QueueConfig dynamoBackpressureQueueConfig;

    @Valid
    @NotNull
    private RatesAppianWayConfig appianWayConfig;

    @Valid
    @NotNull
    private PodConfiguration podConfiguration;

    @Valid
    @NotNull
    private CompanyNameToIdConfig companyNameToIdConfig;

    private TestingPurposeConfig testingPurposeConfig;
}
