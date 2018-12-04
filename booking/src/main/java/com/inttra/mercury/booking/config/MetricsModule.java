package com.inttra.mercury.booking.config;

import com.codahale.metrics.MetricRegistry;
import com.google.inject.AbstractModule;
import com.google.inject.Key;
import com.google.inject.Provider;
import com.google.inject.TypeLiteral;
import com.google.inject.name.Names;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.ServiceCache;
import com.inttra.mercury.booking.networkservices.alias.ParticipantAliasCacheKey;
import com.inttra.mercury.booking.networkservices.alias.model.Alias;
import com.inttra.mercury.booking.networkservices.geography.CountryCacheKey;
import com.inttra.mercury.booking.networkservices.geography.GeographyCacheKey;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.networkservices.referencedata.ContainerTypeCategoryCacheKey;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.palominolabs.metrics.guice.MetricsInstrumentationModule;
import io.dropwizard.setup.Environment;

import java.util.List;

public class MetricsModule extends AbstractModule {

    private Environment environment;

    public MetricsModule(Environment environment) {
        this.environment = environment;
    }

    @Override
    protected void configure() {
        MetricRegistry metricRegistry = environment.metrics();

        Provider participantCacheProvider = getProvider(Key.get(new TypeLiteral<ServiceCache<String, NetworkParticipant>>(){}, Names.named(LocalCacheModule.PARTICIPANT_CACHE)));
        metricRegistry.registerAll(GuavaCacheMetrics.metricsFor(LocalCacheModule.PARTICIPANT_CACHE, participantCacheProvider));

        Provider countryCacheProvider = getProvider(Key.get(new TypeLiteral<ServiceCache<CountryCacheKey, Country>>(){}, Names.named(LocalCacheModule.COUNTRY_CACHE)));
        metricRegistry.registerAll(GuavaCacheMetrics.metricsFor(LocalCacheModule.COUNTRY_CACHE, countryCacheProvider));

        Provider geographyCacheProvider = getProvider(Key.get(new TypeLiteral<ServiceCache<GeographyCacheKey, Geography>>(){}, Names.named(LocalCacheModule.GEOGRAPHY_CACHE)));
        metricRegistry.registerAll(GuavaCacheMetrics.metricsFor(LocalCacheModule.GEOGRAPHY_CACHE, geographyCacheProvider));

        Provider aliasCacheProvider = getProvider(Key.get(new TypeLiteral<ServiceCache<ParticipantAliasCacheKey, Alias>>(){}, Names.named(LocalCacheModule.ALIAS_CACHE)));
        metricRegistry.registerAll(GuavaCacheMetrics.metricsFor(LocalCacheModule.ALIAS_CACHE, aliasCacheProvider));

        this.binder().install(MetricsInstrumentationModule.builder().withMetricRegistry(metricRegistry).build());
    }
}
