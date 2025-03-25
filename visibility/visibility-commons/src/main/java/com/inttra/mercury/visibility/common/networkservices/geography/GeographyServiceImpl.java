package com.inttra.mercury.visibility.common.networkservices.geography;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.networkservices.geography.model.CustomLocation;
import com.inttra.mercury.cache.local.WithLocalCache;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Geography;
import jakarta.ws.rs.core.MultivaluedHashMap;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.core.GenericType;
import java.util.List;
import java.util.Optional;

@Slf4j
@Singleton
public class GeographyServiceImpl implements GeographyService {
    private static final String GEO_SERVICE_KEY = "geography";
    private final String PARTNER_LOCATION_SERVICE_KEY = "geography-partnerlocation";

    private final NetworkServiceClient client;
    private final ServiceDefinition geoDefinition;
    private final ServiceDefinition partnerCustomLocationDefination;
    private final String searchByIdURL;


    @Inject
    public GeographyServiceImpl(@Named(GEO_SERVICE_KEY) ServiceDefinition geoDefinition,
                                @Named(PARTNER_LOCATION_SERVICE_KEY) ServiceDefinition partnerCustomLocationDefination,
                                NetworkServiceClient client,
                                GeographyAliasServiceImpl geographyAliasService) {
        this.client = client;
        this.geoDefinition = geoDefinition;
        this.partnerCustomLocationDefination = partnerCustomLocationDefination;
        this.searchByIdURL = geoDefinition.getUri() + "/search/";
    }

    @Override
    @WithLocalCache(cacheName = "GEOGRAPHY_BY_LOCATION_CODE_CACHE", maximumSize = 2500, expireAfterWriteInMinutes = 360, enableMetrics = true)
    public Optional<Geography> getByLocationCode(String code) {
        final Optional<List<Geography>> geography = client.get(geoDefinition.getUri() + "/" + code, null, new GenericType<List<Geography>>(){});
        return geography.flatMap(l -> (l.isEmpty() || l.get(0) == null) ? Optional.empty() : Optional.of(l.get(0)));
    }

    @Override
    @WithLocalCache(cacheName = "GEOGRAPHY_BY_ID_CACHE", maximumSize = 2500, expireAfterWriteInMinutes = 360, enableMetrics = true)
    public Optional<Geography> getById(Integer id) {
        return client.get(searchByIdURL + id, null, new GenericType<Geography>(){});
    }

    @Override
    @WithLocalCache(cacheName = "CUSTOM_GEOGRAPHY_BY_UNLOC", maximumSize = 2500, expireAfterWriteInMinutes = 360, enableMetrics = true)
    public Optional<Geography> getPartnerCustomGeography(String inttraCompanyId, String unlocCode) {
        final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();
        params.add("inttracompanyid", inttraCompanyId);
        params.add("unloccode", unlocCode);

        Optional<CustomLocation> customLocation = client.get(partnerCustomLocationDefination.getUri(), params, CustomLocation.class);
        return mapCustomLocationToGeography(customLocation);
    }

    private Optional<Geography> mapCustomLocationToGeography(Optional<CustomLocation> customLocation) {
        return customLocation.map(location -> Geography.builder()
                .locationId(location.getId())
                .locationName(location.getStandardName())
                .subdivisionName(location.getSubdivisionName())
                .countryName(location.getCountryName())
                .unLocode(location.getUnlocCode())
                .build());
    }

}
