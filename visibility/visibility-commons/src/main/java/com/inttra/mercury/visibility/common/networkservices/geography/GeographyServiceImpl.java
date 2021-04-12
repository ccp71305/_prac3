package com.inttra.mercury.visibility.common.networkservices.geography;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.cache.local.WithLocalCache;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Alias;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Geography;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.GenericType;
import java.util.List;
import java.util.Optional;

@Slf4j
@Singleton
public class GeographyServiceImpl implements GeographyService {
    private static final String GEO_SERVICE_KEY = "geography";

    private final NetworkServiceClient client;
    private final ServiceDefinition geoDefinition;
    private final GeographyAliasServiceImpl geographyAliasService;
    private final String searchByIdURL;


    @Inject
    public GeographyServiceImpl(@Named(GEO_SERVICE_KEY) ServiceDefinition geoDefinition,
                                NetworkServiceClient client,
                                GeographyAliasServiceImpl geographyAliasService) {
        this.client = client;
        this.geoDefinition = geoDefinition;
        this.geographyAliasService = geographyAliasService;
        this.searchByIdURL = geoDefinition.getUri() + "/search/";
    }

    @Override
    @WithLocalCache(cacheName = "GEOGRAPHY_BY_LOCATION_CODE_CACHE", maximumSize = 1000, expireAfterWriteInMinutes = 30, enableMetrics = true)
    public Optional<Geography> getByLocationCode(String code) {
        final Optional<List<Geography>> geography = client.get(geoDefinition.getUri() + "/" + code, null, new GenericType<List<Geography>>(){});
        return geography.flatMap(l -> (l.isEmpty() || l.get(0) == null) ? Optional.empty() : Optional.of(l.get(0)));
    }

    @Override
    @WithLocalCache(cacheName = "GEOGRAPHY_BY_ID_CACHE", maximumSize = 1000, expireAfterWriteInMinutes = 30, enableMetrics = true)
    public Optional<Geography> getById(Integer id) {
        return client.get(searchByIdURL + id, null, new GenericType<Geography>(){});
    }

    @Override
    public Optional<Geography> getByAliasAndOwnerId(String alias, Integer ownerId) {
        Optional<Alias> optionalAlias = geographyAliasService.getByAliasAndOwnerId(alias, ownerId);
        return optionalAlias.isEmpty() ? Optional.empty() : getById(optionalAlias.get().getRefId());
    }
}
