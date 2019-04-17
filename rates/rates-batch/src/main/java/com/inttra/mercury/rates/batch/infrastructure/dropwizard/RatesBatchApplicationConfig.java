package com.inttra.mercury.rates.batch.infrastructure.dropwizard;

import com.inttra.atlantida.bbtests.TestingPurposeConfig;
import com.inttra.atlantida.network.CachingConfigsProvider;
import com.inttra.atlantida.network.NetworkServiceConfig;
import com.inttra.atlantida.network.auth.AuthServiceConfig;
import com.inttra.atlantida.network.cache.CachingConfigs;
import com.inttra.atlantida.network.upload.UploadServiceConfig;
import com.inttra.atlantida.persistence.SimpleDynamoDbConfig;
import com.inttra.atlantida.queue.SimpleQueueConfig;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.rates.batch.infrastructure.appianway.RatesAppianWayConfig;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.RatesFileStorageConfig;
import com.inttra.mercury.rates.commons.application.aliasing.config.CompanyNameToIdConfig;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.PodConfiguration;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class RatesBatchApplicationConfig extends ApplicationConfiguration implements CachingConfigsProvider {
    @Valid
    @NotNull
    private SimpleDynamoDbConfig dynamoDbOptions;

    @Valid
    @NotNull
    private RatesFileStorageConfig fileStorageConfig;

    @NotNull
    private NetworkServiceConfig networkServiceConfig;

    @NotNull
    private AuthServiceConfig authServiceConfig;

    private CachingConfigs cachingConfigs;

    @NotNull
    private SimpleQueueConfig fileQueueConfig;

    @NotNull
    private SimpleQueueConfig dynamoBackpressureQueueConfig;

    @Valid
    @NotNull
    private RatesAppianWayConfig appianWayConfig;

    @Valid
    @NotNull
    private PodConfiguration podConfiguration;

    @Valid
    @NotNull
    private CompanyNameToIdConfig maerskCompanyNameToIdConfig;

    @Valid
    @NotNull
    private CompanyNameToIdConfig evergreenCompanyNameToIdConfig;

    @Valid
    @NotNull
    private UploadServiceConfig uploadServiceConfig;

    private TestingPurposeConfig testingPurposeConfig;
}
