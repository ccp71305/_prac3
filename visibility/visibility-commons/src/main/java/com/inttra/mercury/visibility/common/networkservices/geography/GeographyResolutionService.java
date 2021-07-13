package com.inttra.mercury.visibility.common.networkservices.geography;

import com.google.inject.Inject;
import com.inttra.mercury.cache.local.WithLocalCache;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Alias;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Geography;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

@Slf4j
public class GeographyResolutionService {
    private final GeographyAliasService geographyAliasService;
    private final GeographyService geographyService;

    @Inject
    public GeographyResolutionService(GeographyAliasService geographyAliasService,
                                      GeographyService geographyService) {
        this.geographyAliasService = geographyAliasService;
        this.geographyService = geographyService;
    }

    @WithLocalCache(cacheName = "ALIAS_TO_GEO_CACHE", maximumSize = 1000, expireAfterWriteInMinutes = 30, enableMetrics = true)
    public Optional<Geography> getGeographyByAliasAndOwner(String alias, Integer ownerId) {
        Optional<Alias> geoAlias = geographyAliasService.getByAliasAndOwnerId(alias, ownerId);
        return geoAlias.isEmpty() ? Optional.empty() : geographyService.getById(geoAlias.get().getRefId());
    }

    @WithLocalCache(cacheName = "GEO_TO_ALIAS_CACHE", maximumSize = 1000, expireAfterWriteInMinutes = 30, enableMetrics = true)
    public Optional<Alias> getAliasByUnlocCodeAndOwner(String unloc, Integer ownerId) {
        Optional<Geography> geography = geographyService.getByLocationCode(unloc);
        return geography.isEmpty() ? Optional.empty() : geographyAliasService.getByLocationIdAndOwnerId(geography.get().getLocationId(), ownerId);
    }

    public Optional<Geography> getGeographyByUnlocCode(String unloc) {
        return geographyService.getByLocationCode(unloc);
    }
}
