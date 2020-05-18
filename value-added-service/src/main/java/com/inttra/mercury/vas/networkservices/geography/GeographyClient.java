package com.inttra.mercury.vas.networkservices.geography;

import com.google.common.base.Strings;
import com.google.common.cache.CacheLoader;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.vas.common.ServiceCache;
import com.inttra.mercury.vas.common.SharedUtil;
import com.inttra.mercury.vas.networkservices.NetworkClient;
import com.inttra.mercury.vas.networkservices.geography.model.Geography;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * handles retrieving geography (location data) from network services
 */
@Slf4j
public class GeographyClient {
    private static final String GEOGRAPHY_SERVICE_KEY = "geography";
    private static final GenericType<List<Geography>> GEOGRAPHY_LIST_TYPE = new GenericType<List<Geography>>() {};
    private static final String EFFECTIVE_DATE = "effectiveDate";
    private static final DateTimeFormatter EFFECTIVE_DATETIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneOffset.UTC);
    private final ServiceDefinition geographyServiceDefinition;
    private final NetworkClient networkClient;
    private final ServiceCache<String, Optional<Geography>> cachedGeographyByUncode;

    @Inject
    public GeographyClient(@Named(GEOGRAPHY_SERVICE_KEY) final ServiceDefinition geographyServiceDefinition,
                                    final NetworkClient networkClient) {
        this.geographyServiceDefinition = geographyServiceDefinition;
        this.networkClient = networkClient;
        this.cachedGeographyByUncode = new ServiceCache<>(createCacheLoaderForGeography());
    }

    /**
     * This method searches for a UNLOC code with the corresponding
     * Geography service endpoint and returns an optional Geography object
     *
     * @param unLocationCode UNLOC code of location
     * @return Geography object
     */
    public Geography getLocationByUncode(String unLocationCode) {
        if (Strings.isNullOrEmpty(unLocationCode)) {
            return null;
        }
        Optional<Geography> geography = cachedGeographyByUncode.getValue(unLocationCode);
        return geography.orElse(null);
    }

    /**
     * Cache Geography by UN Location Code
     */
    private CacheLoader<String, Optional<Geography>> createCacheLoaderForGeography() {
        return new CacheLoader<String, Optional<Geography>>() {
            @Override
            public Optional<Geography> load(final String unLocCode) throws Exception {
                String url = SharedUtil.joinWithSlash(geographyServiceDefinition.getUri(), unLocCode);
                String date = LocalDateTime.now().format(EFFECTIVE_DATETIME_FORMAT);
                final MultivaluedHashMap<String, Object> params = new MultivaluedHashMap<>();
                params.add(EFFECTIVE_DATE, date);
                final List<Geography> geographyList = networkClient.get(url, params, GEOGRAPHY_LIST_TYPE);
                if (geographyList == null || geographyList.isEmpty() || geographyList.get(0) == null) {
                    return Optional.empty();
                }
                return Optional.of(geographyList.get(0));
            }
        };
    }

}
