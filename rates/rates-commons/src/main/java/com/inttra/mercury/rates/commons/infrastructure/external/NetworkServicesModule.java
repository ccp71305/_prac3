package com.inttra.mercury.rates.commons.infrastructure.external;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.rates.commons.infrastructure.ContainerTypeClient;
import com.inttra.mercury.rates.commons.infrastructure.CountryClient;
import com.inttra.mercury.rates.commons.infrastructure.GeographyClient;
import com.inttra.mercury.rates.commons.infrastructure.NetworkParticipantByCompanyIdClient;
import com.inttra.mercury.rates.commons.infrastructure.NetworkParticipantByScacClient;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.CachingConfig;
import com.inttra.mercury.rates.commons.infrastructure.external.containertype.CachedContainerTypeClient;
import com.inttra.mercury.rates.commons.infrastructure.external.containertype.ContainerTypeServiceClient;
import com.inttra.mercury.rates.commons.infrastructure.external.containertype.RetryerContainerTypeClient;
import com.inttra.mercury.rates.commons.infrastructure.external.country.CachedCountryClient;
import com.inttra.mercury.rates.commons.infrastructure.external.country.CountryServiceClient;
import com.inttra.mercury.rates.commons.infrastructure.external.country.RetryerCountryClient;
import com.inttra.mercury.rates.commons.infrastructure.external.geography.CachedGeographyClient;
import com.inttra.mercury.rates.commons.infrastructure.external.geography.GeographyServiceClient;
import com.inttra.mercury.rates.commons.infrastructure.external.geography.RetryerGeographyClient;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.companyid.CachedNPByCompanyIdClient;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.companyid.NetworkParticipantByCompanyIdServiceClient;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.companyid.RetryerNPByCompanyIdClient;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.scac.CachedNPByScacClient;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.scac.NetworkParticipantByScacServiceClient;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.scac.RetryerNPByScacClient;
import com.inttra.mercury.rates.commons.infrastructure.metrics.CacheMetrics;

public class NetworkServicesModule extends AbstractModule {

    @Override
    protected void configure() {
        bind(GeographyClient.class).annotatedWith(Bindings.Raw.class)
                .to(GeographyServiceClient.class);
        bind(CountryClient.class).annotatedWith(Bindings.Raw.class)
                .to(CountryServiceClient.class);
        bind(NetworkParticipantByScacClient.class).annotatedWith(Bindings.Raw.class)
                .to(NetworkParticipantByScacServiceClient.class);
        bind(NetworkParticipantByCompanyIdClient.class).annotatedWith(Bindings.Raw.class)
                .to(NetworkParticipantByCompanyIdServiceClient.class);
        bind(ContainerTypeClient.class).annotatedWith(Bindings.Raw.class)
                .to(ContainerTypeServiceClient.class);
    }

    @Provides
    @Singleton
    @Bindings.Retryer
    GeographyClient getRetryerGeographyClient(@Bindings.Raw GeographyClient geographyClient) {
        return new RetryerGeographyClient(geographyClient);
    }

    @Provides
    @Singleton
    GeographyClient getCachedGeographyClient(@Bindings.Retryer GeographyClient geographyClient,
                                             @Named("GeographyClient") CachingConfig config,
                                             CacheMetrics metrics) {
        return new CachedGeographyClient(metrics, geographyClient, config);
    }

    @Provides
    @Singleton
    @Bindings.Retryer
    CountryClient getRetryerCountryClient(@Bindings.Raw CountryClient countryClient) {
        return new RetryerCountryClient(countryClient);
    }

    @Provides
    @Singleton
    CountryClient getCachedCountryClient(@Bindings.Retryer CountryClient countryClient,
                                         @Named("CountryClient") CachingConfig config,
                                         CacheMetrics metrics) {
        return new CachedCountryClient(metrics, countryClient, config);
    }

    @Provides
    @Singleton
    @Bindings.Retryer
    NetworkParticipantByScacClient getCachedNPByScacClient(@Bindings.Raw NetworkParticipantByScacClient npByScacClient) {
        return new RetryerNPByScacClient(npByScacClient);
    }

    @Provides
    @Singleton
    NetworkParticipantByScacClient getRetryerNPByScacClient(@Bindings.Retryer NetworkParticipantByScacClient npByScacClient,
                                                            @Named("NPByScacClient") CachingConfig config,
                                                            CacheMetrics metrics) {
        return new CachedNPByScacClient(metrics, npByScacClient, config);
    }

    @Provides
    @Singleton
    @Bindings.Retryer
    NetworkParticipantByCompanyIdClient getRetryerNPByCompanyIdClient(
            @Bindings.Raw NetworkParticipantByCompanyIdClient npByContryIdClient) {
        return new RetryerNPByCompanyIdClient(npByContryIdClient);
    }

    @Provides
    @Singleton
    NetworkParticipantByCompanyIdClient getCachedNPByCompanyIdClient(
            @Bindings.Retryer NetworkParticipantByCompanyIdClient npByCountryIdClient,
            @Named("NPByCompanyIdClient") CachingConfig config,
            CacheMetrics metrics) {
        return new CachedNPByCompanyIdClient(metrics, npByCountryIdClient, config);
    }

    @Provides
    @Singleton
    @Bindings.Retryer
    ContainerTypeClient getRetryerContainerTypeClient(@Bindings.Raw ContainerTypeClient containerTypeClient) {
        return new RetryerContainerTypeClient(containerTypeClient);
    }

    @Provides
    @Singleton
    ContainerTypeClient getCachedContainerTypeClient(@Bindings.Retryer ContainerTypeClient containerTypeClient,
                                                     @Named("ContainerTypeClient") CachingConfig config,
                                                     CacheMetrics metrics) {
        return new CachedContainerTypeClient(metrics, containerTypeClient, config);
    }
}
