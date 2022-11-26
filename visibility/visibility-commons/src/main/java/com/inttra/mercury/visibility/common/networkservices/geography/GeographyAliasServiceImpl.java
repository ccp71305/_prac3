package com.inttra.mercury.visibility.common.networkservices.geography;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.cache.local.WithLocalCache;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Alias;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.ws.rs.core.MultivaluedHashMap;
import java.util.Optional;

@Slf4j
@Singleton
public class GeographyAliasServiceImpl implements GeographyAliasService {
    private static final String GEO_ALIAS_SERVICE_KEY = "geography-alias";
    private static final String ALIASES = "aliases";

    private final NetworkServiceClient client;
    private final ServiceDefinition geoAliasDefinition;
    private final String aliasByNameUrl;
    private final String aliasByIdUrl;

    @Inject
    public GeographyAliasServiceImpl(@Named(GEO_ALIAS_SERVICE_KEY) ServiceDefinition geoAliasDefinition,
                                     NetworkServiceClient client) {
        this.client = client;
        this.geoAliasDefinition = geoAliasDefinition;

        // assume url ends with /aliases as in
        // (baseurl)/network/geography/aliases
        aliasByNameUrl = geoAliasDefinition.getUri() + "/";
        aliasByIdUrl = geoAliasDefinition.getUri().replaceAll(ALIASES +  "$", "");
    }

    @WithLocalCache(cacheName = "GEO_ALIAS_BY_ALIAS_CACHE", maximumSize = 150000, expireAfterWriteInMinutes = 360, enableMetrics = true)
    public Optional<Alias> getByAliasAndOwnerId(String alias, Integer ownerId) {
        log.info("CACHE: {} - ownerId: {}, alias: {}", "GEO_ALIAS_BY_ALIAS_CACHE", ownerId, alias);
        if (StringUtils.isBlank(alias) || ownerId == null) {
            return Optional.empty();
        }
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>(1);
        params.putSingle("participantId", ownerId);
        return client.get(aliasByNameUrl + alias, params, Alias.class);
    }

    @WithLocalCache(cacheName = "GEO_ALIAS_BY_ID_CACHE", maximumSize = 150000, expireAfterWriteInMinutes = 360, enableMetrics = true)
    public Optional<Alias> getByLocationIdAndOwnerId(Integer locationId, Integer ownerId) {
        log.debug("{} - ownerId: {}, locationId: {}", "GEO_ALIAS_BY_ID_CACHE", ownerId, locationId);
        if (locationId == null || ownerId == null) {
            return Optional.empty();
        }
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
        params.putSingle("ownerId", ownerId);
        String serviceUri = aliasByIdUrl + locationId + "/" + ALIASES;
        return client.get(serviceUri, params, Alias.class);
    }
}
