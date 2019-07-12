package com.inttra.mercury.oceanschedules.client.networkservices.geography;

import com.google.common.cache.CacheLoader;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.client.networkservices.NetworkServiceClient;
import com.inttra.mercury.oceanschedules.client.networkservices.ServiceCache;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.util.SharedUtil;
import com.inttra.mercury.oceanschedules.util.TimeAttribute;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * handles retrieving of geo-location data from network services
 *
 */
@Slf4j
public class GeographyClient {
    private static final String GEOGRAPHY_SERVICE_KEY = "geography";
    private static final String EFFECTIVE_DATE = "effectiveDate";
    private static final DateTimeFormatter EFFECTIVE_DATE_FORMAT = DateTimeFormatter.ofPattern(
            TimeAttribute.SCHEDULE_QUERY_DATE_RANGE_PATTERN.getAttribute());
    private static final GenericType<List<Geography>> GEOGRAPHY_LIST_TYPE = new GenericType<List<Geography>>() {};
    private final ServiceDefinition geographyServiceDefinition;
    private final NetworkServiceClient networkServiceClient;
    private final ServiceCache<String, Optional<Geography>> cachedGeographyByUncode;

    @Inject
    public GeographyClient(@Named(GEOGRAPHY_SERVICE_KEY) final ServiceDefinition geographyServiceDefinition,
                                    final NetworkServiceClient networkServiceClient) {
        this.geographyServiceDefinition = geographyServiceDefinition;
        this.networkServiceClient = networkServiceClient;
        this.cachedGeographyByUncode = new ServiceCache<>(createCacheLoaderForGeography());
    }

    /**
     * This method searches for a UNLOC code with the corresponding
     * Geography service endpoint and returns an optional Geography object
     *
     * @param unLocationCode UNLOC code of location
     * @return Optional Geography object
     */
    public Optional<Geography> getGeoLocationDataByCode(String unLocationCode) {
        return cachedGeographyByUncode.getValue(unLocationCode);
    }

    /**
     * Get list of Geography objects for the given list of unlocation codes
     *
     * @param unLocationCodes List of unLocation codes to find
     * @return List of found Geography objects
     */
    public Map<String, Geography> buildGeographyMap(Set<String> unLocationCodes) {
        Map<String, Geography> unLocationCodeMap = new HashMap<>();
        if (unLocationCodes != null) {
            unLocationCodes.forEach((String unLocCode) -> {
                Optional<Geography> geography = getGeoLocationDataByCode(unLocCode);
                geography.ifPresent(value -> unLocationCodeMap.put(unLocCode, value));
            });
        }
        return unLocationCodeMap;
    }

    /**
     * TODO: Change Optional<Geography> to Geography
     * Cache Optional Geography by UN Location Code
     */
    private CacheLoader<String, Optional<Geography>> createCacheLoaderForGeography() {
        return new CacheLoader<String, Optional<Geography>>() {
            @Override
            public Optional<Geography> load(final String unLocCode) throws Exception {
                String url = SharedUtil.joinWithSlash(geographyServiceDefinition.getUri(), unLocCode);
                String date = LocalDate.now().format(EFFECTIVE_DATE_FORMAT);
                final MultivaluedHashMap<String, Object> params = new MultivaluedHashMap<>();
                params.add(EFFECTIVE_DATE, date);
                final List<Geography> geographyList = networkServiceClient.get(url, params, GEOGRAPHY_LIST_TYPE);
                if (geographyList == null || geographyList.isEmpty()) {
                    return Optional.empty();
                }
                return Optional.of(geographyList.get(0));
            }
        };
    }

}
