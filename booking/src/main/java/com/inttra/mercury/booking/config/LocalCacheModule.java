package com.inttra.mercury.booking.config;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.networkservices.ServiceCache;
import com.inttra.mercury.booking.networkservices.geography.CountryCacheKey;
import com.inttra.mercury.booking.networkservices.geography.GeographyCacheKey;
import com.inttra.mercury.booking.networkservices.geography.GeographyServiceImpl;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Named;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Slf4j
@NoArgsConstructor
public class LocalCacheModule extends AbstractModule {

    public static final String COUNTRY_CACHE = "COUNTRY_CACHE";
    public static final String GEOGRAPHY_CACHE = "GEOGRAPHY_CACHE";
    public static final String PARTICIPANT_CACHE = "PARTICIPANT_CACHE";
    private final int EXPIRE_DURATION = 5;

    @Provides
    @Named(GEOGRAPHY_CACHE)
    @Singleton
    public ServiceCache<GeographyCacheKey, Geography> provideGeographyCache(GeographyServiceImpl geographyService) {
        CacheLoader<GeographyCacheKey, Optional<Geography>> geographyCacheLoader = new CacheLoader<GeographyCacheKey, Optional<Geography>>() {
            @Override
            public Optional<Geography> load(final GeographyCacheKey key) throws Exception {
                log.info("Loading {} with key {}", GEOGRAPHY_CACHE, key);
                if (LocationIdentifierType.UNLOC == key.getIdentifierType()) {
                    return geographyService.getByLocationCode(key.getIdentifierValue());
                } else if (LocationIdentifierType.PartnerAlias == key.getIdentifierType()) {
                    return geographyService.getByAlias(key.getIdentifierValue(), key.getOwnerId());
                } else {
                    return geographyService.getGeographyById(key.getGeographyId());
                }
            }
        };

        return new ServiceCache<>(
            CacheBuilder.newBuilder()
                .expireAfterWrite(EXPIRE_DURATION, TimeUnit.MINUTES)
                .recordStats()
                .build(geographyCacheLoader),
            GEOGRAPHY_CACHE
        );
    }

    @Provides
    @Named(COUNTRY_CACHE)
    @Singleton
    public ServiceCache<CountryCacheKey, Country> provideCountryCache(GeographyServiceImpl geographyService) {
        CacheLoader<CountryCacheKey, Optional<Country>> countryCacheLoader = new CacheLoader<CountryCacheKey, Optional<Country>>() {
            @Override
            public Optional<Country> load(final CountryCacheKey key) throws Exception {
                // By Code or By Id
                log.info("Loading {} with key {}", COUNTRY_CACHE, key);
                if (key.getCountryCodeType() != null) {
                    return geographyService.getCountryByISOCode(key.getCountryCodeValue());
                } else {
                    return geographyService.getCountryById(key.getCountryId());
                }
            }
        };

        return new ServiceCache<>(
            CacheBuilder.newBuilder()
                .expireAfterWrite(EXPIRE_DURATION, TimeUnit.MINUTES)
                .recordStats()
                .build(countryCacheLoader),
            COUNTRY_CACHE
        );
    }

    @Provides
    @Named(PARTICIPANT_CACHE)
    @Singleton
    public ServiceCache<String, NetworkParticipant> provideCompanyIdToParticipantCache(NetworkParticipantServiceImpl networkParticipantService) {
        CacheLoader<String, Optional<NetworkParticipant>> cacheLoader = new CacheLoader<String, Optional<NetworkParticipant>>() {
            @Override
            public Optional<NetworkParticipant> load(final String inttraCompanyId) throws Exception {
                log.info("Loading {} with key {}", PARTICIPANT_CACHE, inttraCompanyId);
                return networkParticipantService.getByInttraCompanyId(inttraCompanyId);
            }
        };

        return new ServiceCache<>(
            CacheBuilder.newBuilder()
                .expireAfterWrite(EXPIRE_DURATION, TimeUnit.MINUTES)
                .recordStats()
                .build(cacheLoader),
            PARTICIPANT_CACHE);
    }

    @Override
    protected void configure() {

    }

}
