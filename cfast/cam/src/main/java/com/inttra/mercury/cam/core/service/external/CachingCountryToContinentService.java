package com.inttra.mercury.cam.core.service.external;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.model.CountryToContinent;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.toMap;

@Slf4j
@Singleton
public class CachingCountryToContinentService {
    private final CarrierServiceServiceClient carrierServiceServiceClient;
    private Map<Integer, String> mappingCache;

    @Inject
    public CachingCountryToContinentService(CarrierServiceServiceClient carrierServiceServiceClient) {
        this.carrierServiceServiceClient = carrierServiceServiceClient;
    }

    public String getContinentByCountry(Integer countryId) {
        if (mappingCache == null) {
            mappingCache = loadAllMapping();
        }
        return mappingCache.get(countryId);
    }

    private Map<Integer, String> loadAllMapping() {
        List<CountryToContinent> countryToContinentMapping = carrierServiceServiceClient.getCountryToContinentMapping();
        return countryToContinentMapping.stream()
                .collect(toMap(CountryToContinent::getCountryId, CountryToContinent::getContinentCode));
    }
}
