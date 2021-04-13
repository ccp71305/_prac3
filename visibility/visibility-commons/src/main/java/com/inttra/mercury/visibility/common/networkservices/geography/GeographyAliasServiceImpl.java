package com.inttra.mercury.visibility.common.networkservices.geography;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.cache.local.WithLocalCache;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Alias;

import javax.ws.rs.core.MultivaluedHashMap;
import java.util.Optional;

public class GeographyAliasServiceImpl implements GeographyAliasService {
    private static final String GEO_ALIAS_SERVICE_KEY = "geography-alias";

    private final NetworkServiceClient client;
    private final ServiceDefinition geoAliasDefinition;

    @Inject
    public GeographyAliasServiceImpl(@Named(GEO_ALIAS_SERVICE_KEY) ServiceDefinition geoAliasDefinition,
                                     NetworkServiceClient client) {
        this.client = client;
        this.geoAliasDefinition = geoAliasDefinition;
    }

    @WithLocalCache(cacheName = "GEOGRAPHY_ALIAS_CACHE", maximumSize = 1000, expireAfterWriteInMinutes = 30, enableMetrics = true)
    public Optional<Alias> getByAliasAndOwnerId(String alias, Integer ownerId) {
        if (Strings.isNullOrEmpty(alias) || ownerId == null) {
            return Optional.empty();
        }
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
        params.putSingle("participantId", ownerId);
        return client.get(geoAliasDefinition.getUri() + "/" + alias, params, Alias.class);
    }

}
