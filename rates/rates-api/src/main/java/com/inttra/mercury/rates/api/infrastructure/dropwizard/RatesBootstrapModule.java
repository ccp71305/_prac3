package com.inttra.mercury.rates.api.infrastructure.dropwizard;


import com.codahale.metrics.MetricRegistry;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.AbstractModule;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import com.inttra.atlantida.bbtests.TestingPurposeConfig;
import com.inttra.atlantida.clock.DeterministicClockProvider;
import com.inttra.atlantida.id.CompactIntegerIdFactory;
import com.inttra.atlantida.id.IdFactory;
import com.inttra.atlantida.id.RandomIdFactory;
import com.inttra.atlantida.network.CachingConfigsProvider;
import com.inttra.atlantida.network.NetworkServicesModule;
import com.inttra.atlantida.persistence.DynamoClientModule;
import com.inttra.mercury.rates.commons.application.aliasing.config.CompanyNameToIdConfig;
import com.inttra.mercury.rates.commons.infrastructure.CarrierBindings;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.PodConfiguration;
import com.palominolabs.metrics.guice.MetricsInstrumentationModule;
import io.dropwizard.setup.Environment;

import java.time.Clock;

public final class RatesBootstrapModule extends AbstractModule {
    private final RatesApplicationConfig config;
    private final Environment environment;

    public RatesBootstrapModule(RatesApplicationConfig config, Environment environment) {
        this.config = config;
        this.environment = environment;
    }

    @Override
    protected void configure() {
        bindConfigurationOptions();
        bind(Clock.class).toProvider(clockProvider());
        bind(IdFactory.class).to(getIdFactory()).in(Singleton.class);

        install(new NetworkServicesModule(config.getNetworkServiceConfig(),
                config.getAuthServiceConfig(),
                config.getCachingConfigs()));

        TestingPurposeConfig testingPurposeConfig = config.getTestingPurposeConfig();
        install(new DynamoClientModule(config.getDynamoDbOptions(),
                testingPurposeConfig != null ? testingPurposeConfig.getDynamoAWSEndpoint() : null));

        // configurable commands does not have environment
        if (environment != null) {
            bind(Environment.class).toInstance(environment);
            bind(ObjectMapper.class).toInstance(environment.getObjectMapper());
            bind(MetricRegistry.class).toInstance(environment.metrics());

            install(MetricsInstrumentationModule.builder()
                    .withMetricRegistry(environment.metrics())
                    .build());
        }
    }

    private void bindConfigurationOptions() {
        bind(RatesApplicationConfig.class).toInstance(config);
        bind(CachingConfigsProvider.class).toInstance(config);
        bind(CompanyNameToIdConfig.class)
                .annotatedWith(CarrierBindings.MaerskSpecific.class)
                .toInstance(config.getMaerskCompanyNameToIdConfig());
        bind(CompanyNameToIdConfig.class)
                .annotatedWith(CarrierBindings.EvergreenSpecific.class)
                .toInstance(config.getEvergreenCompanyNameToIdConfig());
        bind(CurrencyLayerConfig.class).toInstance(config.getCurrencyLayerConfig());
        bind(PodConfiguration.class).toInstance(podConfiguration());
    }

    private PodConfiguration podConfiguration() {
        return PodConfiguration.builder()
                .numberOfApplicationInstances(1)
                .build();
    }

    private Provider<Clock> clockProvider() {
        TestingPurposeConfig testingPurposeConfig = config.getTestingPurposeConfig();
        return testingPurposeConfig != null ? deterministicClockProvider(testingPurposeConfig) : Clock::systemUTC;
    }

    private Provider<Clock> deterministicClockProvider(TestingPurposeConfig testingPurposeConfig) {
        DeterministicClockProvider deterministicClockProvider =
                new DeterministicClockProvider(testingPurposeConfig.getClockFilePath());
        return deterministicClockProvider::get;
    }

    private Class<? extends IdFactory> getIdFactory() {
        TestingPurposeConfig testingPurposeConfig = config.getTestingPurposeConfig();
        if (testingPurposeConfig != null && testingPurposeConfig.isUseIntegerIdGenerator()) {
            return CompactIntegerIdFactory.class;
        }
        return RandomIdFactory.class;
    }
}
