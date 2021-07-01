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
    private static final String ALIASES = "aliases";

    private final NetworkServiceClient client;
    private final ServiceDefinition geoAliasDefinition;
    private final String aliasNameUrl;
    private final String aliasUrl;

    @Inject
    public GeographyAliasServiceImpl(@Named(GEO_ALIAS_SERVICE_KEY) ServiceDefinition geoAliasDefinition,
                                     NetworkServiceClient client) {
        this.client = client;
        this.geoAliasDefinition = geoAliasDefinition;
        String url = geoAliasDefinition.getUri();
        if (url.contains(ALIASES)) {
            url = url.replaceAll(ALIASES, "").trim();
        }
        aliasUrl = url.replaceAll("/+$", "") + "/";
        aliasNameUrl = aliasUrl + ALIASES + "/";
    }

    @WithLocalCache(cacheName = "GEO_ALIAS_BY_ALIAS_CACHE", maximumSize = 1000, expireAfterWriteInMinutes = 30, enableMetrics = true)
    public Optional<Alias> getByAliasAndOwnerId(String alias, Integer ownerId) {
        if (Strings.isNullOrEmpty(alias) || ownerId == null) {
            return Optional.empty();
        }
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>(1);
        params.putSingle("participantId", ownerId);
        return client.get(aliasNameUrl + alias, params, Alias.class);
    }

    @WithLocalCache(cacheName = "GEO_ALIAS_BY_ID_CACHE", maximumSize = 1000, expireAfterWriteInMinutes = 30, enableMetrics = true)
    public Optional<Alias> getByLocationIdAndOwnerId(Integer locationId, Integer ownerId) {
        if (locationId == null || ownerId == null) {
            return Optional.empty();
        }
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
        params.putSingle("ownerId", ownerId);
        String serviceUri = aliasUrl + locationId + "/" + ALIASES;
        return client.get(serviceUri, params, Alias.class);
    }
}
