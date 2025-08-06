package com.inttra.mercury.webbl.networkservices.geography;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.cache.local.WithLocalCache;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.webbl.model.geography.Geography;
import com.inttra.mercury.webbl.networkservices.NetworkServiceClient;
import jakarta.ws.rs.core.GenericType;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;

@Slf4j
public class GeographyService {

    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;
    private static final String GEOGRAPHY_KEY = "geography";

    @Inject
    public GeographyService(@Named(GEOGRAPHY_KEY) final ServiceDefinition serviceDefinition, NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
    }

    @WithLocalCache(cacheName = "GEOGRAPHY_BY_LOCATION_CODE_CACHE", maximumSize = 2500, expireAfterWriteInMinutes = 360, enableMetrics = true)
    public Optional<Geography> getByLocationCode(String code) {
        final Optional<List<Geography>> geography = client.get(serviceDefinition.getUri() + "/" + code, null, new GenericType<List<Geography>>() {
        });
        return geography.flatMap(l -> (l.isEmpty() || l.get(0) == null) ? Optional.empty() : Optional.of(l.get(0)));
    }
}
