package com.inttra.mercury.oceanschedules.portpair.generator.networkservices.geography;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.cache.local.WithLocalCache;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.NetworkServiceClient;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.geography.model.Geography;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.core.GenericType;
import java.util.List;
import java.util.Optional;


/**
 * handles retrieving of geo-location data from network services
 *
 */
@Slf4j
public class GeographyClient {
    private static final String GEO_SERVICE_KEY = "geography";
    private final NetworkServiceClient client;
    private final ServiceDefinition geoDefinition;
    private final String searchByIdURL;
    @Inject
    public GeographyClient(@Named(GEO_SERVICE_KEY) ServiceDefinition geoDefinition,
                           NetworkServiceClient client) {
        this.client = client;
        this.geoDefinition = geoDefinition;
        this.searchByIdURL = geoDefinition.getUri() + "/search/";
    }

    @WithLocalCache(cacheName = "GEOGRAPHY_BY_LOCATION_CODE_CACHE", maximumSize = 100000, expireAfterWriteInMinutes = 360)
    public Optional<Geography> getByLocationCode(String code) {
        final Optional<List<Geography>> geography = client.get(geoDefinition.getUri() + "/" + code, null, null, new GenericType<List<Geography>>(){});
        return geography.flatMap(l -> (l.isEmpty() || l.get(0) == null) ? Optional.empty() : Optional.of(l.get(0)));
    }

    @WithLocalCache(cacheName = "GEOGRAPHY_BY_ID_CACHE", maximumSize = 1000, expireAfterWriteInMinutes = 30)
    public Optional<Geography> getById(Integer id) {
        return client.get(searchByIdURL + id, null, null, new GenericType<Geography>(){});
    }

}

