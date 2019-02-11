package com.inttra.atlantida.network.cache;

import com.inttra.atlantida.network.CachingConfigsProvider;

public final class DefaultCachingConfigsProvider implements CachingConfigsProvider {
    public static final CachingConfig DEFAULT_CACHING_CONFIG = new CachingConfig(10, 1);

    public CachingConfigs getCachingConfigs() {
        return CachingConfigs.builder()
                .containerTypeConfig(DEFAULT_CACHING_CONFIG)
                .countryConfig(DEFAULT_CACHING_CONFIG)
                .geographyConfig(DEFAULT_CACHING_CONFIG)
                .networkParticipantByCompanyIdConfig(DEFAULT_CACHING_CONFIG)
                .networkParticipantByScacConfig(DEFAULT_CACHING_CONFIG)
                .build();
    }
}
