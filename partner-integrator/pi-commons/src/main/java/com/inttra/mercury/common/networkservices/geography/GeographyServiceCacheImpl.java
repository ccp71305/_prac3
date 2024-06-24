package com.inttra.mercury.common.networkservices.geography;

import com.codahale.metrics.MetricRegistry;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.common.networkservices.LocalCacheModule;
import com.inttra.mercury.common.networkservices.ServiceCache;
import com.inttra.mercury.common.networkservices.geography.model.Country;
import com.inttra.mercury.common.networkservices.geography.model.CountryCodeType;
import com.inttra.mercury.common.networkservices.geography.model.Geography;
import com.inttra.mercury.common.networkservices.geography.model.LocationIdentifierType;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Named;
import java.util.List;
import java.util.Optional;

@Slf4j
@Singleton
public class GeographyServiceCacheImpl implements GeographyService {

    private final GeographyServiceImpl geographyServiceImpl;

    private final ServiceCache<CountryCacheKey, Country> countryCache;

    private final ServiceCache<GeographyCacheKey, Geography> geographyCache;

    @Inject
    public GeographyServiceCacheImpl(GeographyServiceImpl geographyService,
                                     MetricRegistry metricRegistry,
                                     @Named(LocalCacheModule.GEOGRAPHY_CACHE) ServiceCache<GeographyCacheKey, Geography> geographyCache,
                                     @Named(LocalCacheModule.COUNTRY_CACHE) ServiceCache<CountryCacheKey, Country> countryCache) {
        this.geographyServiceImpl = geographyService;
        this.geographyCache = geographyCache;
        this.countryCache = countryCache;
    }

    @Override
    public Optional<Geography> getByLocationCode(String code) {
        return geographyCache.getValue(GeographyCacheKey.builder()
            .identifierType(LocationIdentifierType.UNLOC)
            .identifierValue(code)
            .build());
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
