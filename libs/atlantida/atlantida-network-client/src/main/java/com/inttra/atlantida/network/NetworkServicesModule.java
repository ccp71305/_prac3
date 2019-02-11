package com.inttra.atlantida.network;

import com.google.inject.AbstractModule;
import com.inttra.atlantida.network.auth.AuthModule;
import com.inttra.atlantida.network.auth.AuthServiceConfig;
import com.inttra.atlantida.network.cache.CachingConfigs;
import com.inttra.atlantida.network.cache.DefaultCachingConfigsProvider;
import com.inttra.atlantida.network.containertype.ContainerTypeModule;
import com.inttra.atlantida.network.country.CountryModule;
import com.inttra.atlantida.network.geography.GeographyModule;
import com.inttra.atlantida.network.networkparticipant.NetworkParticipantModule;
import com.inttra.atlantida.network.txtracking.TxTrackingModule;

public class NetworkServicesModule extends AbstractModule {
    private final NetworkServiceConfig networkServiceConfig;
    private final AuthServiceConfig authServiceConfig;
    private final CachingConfigs cachingConfigs;

    public NetworkServicesModule(
            NetworkServiceConfig networkServiceConfig,
            AuthServiceConfig authServiceConfig,
            CachingConfigs cachingConfigs) {
        this.networkServiceConfig = networkServiceConfig;
        this.authServiceConfig = authServiceConfig;
        if (cachingConfigs == null) {
            this.cachingConfigs = new DefaultCachingConfigsProvider().getCachingConfigs();
        } else {
            this.cachingConfigs = cachingConfigs;
        }
    }

    @Override
    protected void configure() {
        install(new ContainerTypeModule(
                networkServiceConfig,
                cachingConfigs.getContainerTypeConfig()));
        install(new CountryModule(
                networkServiceConfig,
                cachingConfigs.getCountryConfig()));
        install(new GeographyModule(
                networkServiceConfig,
                cachingConfigs.getGeographyConfig()));
        install(new NetworkParticipantModule(
                networkServiceConfig,
                cachingConfigs.getNetworkParticipantByCompanyIdConfig(),
                cachingConfigs.getNetworkParticipantByScacConfig()));
        install(new AuthModule(
                authServiceConfig));
        install(new TxTrackingModule(
                networkServiceConfig));
    }
}
