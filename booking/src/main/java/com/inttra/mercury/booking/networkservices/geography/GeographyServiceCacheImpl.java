package com.inttra.mercury.booking.networkservices.geography;

import com.codahale.metrics.MetricRegistry;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.config.LocalCacheModule;
import com.inttra.mercury.booking.networkservices.ServiceCache;
import com.inttra.mercury.booking.networkservices.alias.model.Alias;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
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

    private final ServiceCache<PartnerCustomLocationCacheKey, Geography> partnerCustomLocationCache;

    @Inject
    public GeographyServiceCacheImpl(GeographyServiceImpl geographyService,
                                     MetricRegistry metricRegistry,
                                     @Named(LocalCacheModule.GEOGRAPHY_CACHE) ServiceCache<GeographyCacheKey, Geography> geographyCache,
                                     @Named(LocalCacheModule.COUNTRY_CACHE) ServiceCache<CountryCacheKey, Country> countryCache,
                                     @Named(LocalCacheModule.PARTNER_CUSTOM_LOCATION_CACHE) ServiceCache<PartnerCustomLocationCacheKey, Geography> partnerCustomLocationCache) {
        this.geographyServiceImpl = geographyService;
        this.geographyCache = geographyCache;
        this.countryCache = countryCache;
        this.partnerCustomLocationCache = partnerCustomLocationCache;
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

    @Override
    public Optional<Country> getCountryByName(String countryName) {
        return this.countryCache.getValue(CountryCacheKey.builder()
                .countryName(countryName)
                .build());
    }

    @Override
    public Optional<Geography> getPartnerCustomGeography(String inttraCompanyId, String unlocCode) {
        return this.partnerCustomLocationCache.getValue(PartnerCustomLocationCacheKey.builder()
                .inttraCompanyId(inttraCompanyId)
                .unlocCode(unlocCode)
                .build());
    }
}
