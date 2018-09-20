package com.inttra.mercury.booking.networkservices.geography;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.inject.Inject;
import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.networkservices.ServiceCache;
import com.inttra.mercury.booking.networkservices.alias.model.Alias;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Slf4j
public class GeographyServiceCacheImpl implements GeographyService {

    private final int EXPIRE_DURATION = 5;
    private final GeographyServiceImpl geographyServiceImpl;

    private final ServiceCache<CountryCacheKey, Country> countryCache;
    private final ServiceCache<GeographyCacheKey, Geography> geographyCache;

    private static final String COUNTRY_CACHE = "COUNTRY_CACHE";
    private static final String GEOGRAPHY_CACHE = "GEOGRAPHY_CACHE";

    @Inject
    public GeographyServiceCacheImpl(GeographyServiceImpl geographyService) {
        this.geographyServiceImpl = geographyService;

        this.countryCache = new ServiceCache<>(CacheBuilder.newBuilder()
            .expireAfterWrite(EXPIRE_DURATION, TimeUnit.MINUTES) // Force to expire after 5 min creation
            .build(new CacheLoader<CountryCacheKey, Optional<Country>>() {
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
            }), COUNTRY_CACHE);

        this.geographyCache = new ServiceCache<>(CacheBuilder.newBuilder()
            .expireAfterWrite(EXPIRE_DURATION, TimeUnit.MINUTES) // Force to expire after 5 min creation
            .build(new CacheLoader<GeographyCacheKey, Optional<Geography>>() {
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
            }), GEOGRAPHY_CACHE);
    }

    @Override
    public Optional<Geography> getByLocationCode(String code) {
        return geographyCache.getValue(GeographyCacheKey.builder()
            .identifierType(LocationIdentifierType.UNLOC)
            .identifierValue(code)
            .build());
    }

    @Override
    public Optional<Geography> getByAlias(String alias, int ownerId) {
        return geographyCache.getValue(GeographyCacheKey.builder()
            .identifierType(LocationIdentifierType.PartnerAlias)
            .identifierValue(alias)
            .ownerId(ownerId)
            .build());
    }


    @Override
    public Optional<Alias> findAlias(int locationId, int ownerId) {
        return geographyServiceImpl.findAlias(locationId, ownerId);
    }

    @Override
    public List<Geography> getByLocationCodes(List<String> codes) {
        return geographyServiceImpl.getByLocationCodes(codes);
    }

    @Override
    public Optional<Country> getCountryById(Integer id) {
        return this.countryCache.getValue(CountryCacheKey.builder()
            .countryId(id)
            .build());
    }

    @Override
    public Optional<Geography> getGeographyById(Integer id) {
        return geographyCache.getValue(GeographyCacheKey.builder()
            .geographyId(id)
            .build());
    }

    @Override
    public Optional<Country> getCountryByISOCode(String isoCodeValue) {
        return this.countryCache.getValue(CountryCacheKey.builder()
            .countryCodeType(CountryCodeType.ISO)
            .countryCodeValue(isoCodeValue)
            .build());
    }
}
