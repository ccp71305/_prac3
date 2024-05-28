package com.inttra.mercury.visibility.common.networkservices.geography;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cache.local.WithLocalCache;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Alias;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Geography;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.WebApplicationException;
import java.util.Optional;

@Slf4j
@Singleton
public class GeographyResolutionService {
    private final GeographyAliasService geographyAliasService;
    private final GeographyService geographyService;

    @Inject
    public GeographyResolutionService(GeographyAliasService geographyAliasService,
                                      GeographyService geographyService) {
        this.geographyAliasService = geographyAliasService;
        this.geographyService = geographyService;
    }

    @WithLocalCache(cacheName = "ALIAS_TO_GEO_CACHE", maximumSize = 2500, expireAfterWriteInMinutes = 360, enableMetrics = true)
    public Optional<Geography> getGeographyByAliasAndOwner(String alias, Integer ownerId) {
        try {
            Optional<Alias> geoAlias = geographyAliasService.getByAliasAndOwnerId(alias, ownerId);
            if (geoAlias.isPresent() && geoAlias.get().isActive()) {
                return geographyService.getById(geoAlias.get().getRefId());
            } else {
                return Optional.empty();
            }
        } catch (WebApplicationException wae) {
            log.warn("Geography API Error: {}", wae.getMessage(), wae);
            return Optional.empty();
        }
    }

    @WithLocalCache(cacheName = "GEO_TO_ALIAS_CACHE", maximumSize = 2500, expireAfterWriteInMinutes = 360, enableMetrics = true)
    public Optional<Alias> getAliasByUnlocCodeAndOwner(String unloc, Integer ownerId) {
        try {
            Optional<Geography> geography = geographyService.getByLocationCode(unloc);
            return geography.isEmpty() ? Optional.empty() : geographyAliasService.getByLocationIdAndOwnerId(geography.get().getLocationId(), ownerId);
        } catch (WebApplicationException wae) {
            log.warn("Geography API Error: {}", wae.getMessage(), wae);
            return Optional.empty();
        }
    }

    public Optional<Geography> getGeographyByUnlocCode(String unloc) {
        try {
            return geographyService.getByLocationCode(unloc);
        } catch (WebApplicationException wae) {
            log.warn("Geography API Error: {}", wae.getMessage(), wae);
            return Optional.empty();
        }
    }
}
