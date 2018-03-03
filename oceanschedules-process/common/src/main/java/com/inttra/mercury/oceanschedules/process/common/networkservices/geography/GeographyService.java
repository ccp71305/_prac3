package com.inttra.mercury.oceanschedules.process.common.networkservices.geography;

import com.google.common.cache.CacheLoader;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.process.common.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.oceanschedules.process.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.oceanschedules.process.common.networkservices.ServiceCache;
import com.inttra.mercury.oceanschedules.process.common.networkservices.alias.model.Alias;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.model.Country;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.model.Geography;
import com.inttra.mercury.config.ServiceDefinition;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Singleton
public class GeographyService {
    private final String GEO_SERVICE_KEY = "geography";
    private final String GEO_ALIAS_SERVICE_KEY = "geography-alias";
    private final String COUNTRY_SERVICE_KEY = "country";


    private final NetworkServiceClient client;
    private final ServiceDefinition geoDefinition;
    private final ServiceDefinition geoAliasDefinition;
    private final ServiceDefinition countryDefinition;
    private final ServiceCache<String, Geography> locationCodeToGeographyCache;

    @Inject
    public GeographyService(@Named(GEO_SERVICE_KEY) final ServiceDefinition geoDefinition,
                            @Named(GEO_ALIAS_SERVICE_KEY) final ServiceDefinition geoAliasDefinition,
                            @Named(COUNTRY_SERVICE_KEY) final ServiceDefinition countryDefinition,
                            final NetworkServiceClient client) {
        this.client = client;
        this.geoDefinition = geoDefinition;
        this.geoAliasDefinition = geoAliasDefinition;
        this.countryDefinition = countryDefinition;
        this.locationCodeToGeographyCache = new ServiceCache<>(createCacheLoaderForLocationCodeToGeographyCache());
    }

    @ExternalCall
    public Optional<Geography> getByLocationCode(String code) {
        // if absent then trigger cache loader to load from geography service
        return locationCodeToGeographyCache.getValue(code);
    }

    @ExternalCall
    public Optional<Alias> getByAlias(String alias, int ownerId) {
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
        params.putSingle("ownerId", ownerId);
        final Alias al = client.get(geoAliasDefinition.getUri() + "/" + alias,  params , Alias.class);
        return Optional.ofNullable(al);
    }

    @ExternalCall
    public List<Geography> getByLocationCodes(List<String> codes) {
        final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();

        params.put("code", codes);

        final List<Geography> geographies = client.get(geoDefinition.getUri() + "/codes", params, new GenericType<List<Geography>>() {
        });

        return Optional.ofNullable(geographies).orElse(Collections.emptyList());
    }
    
    @ExternalCall
    public Optional<Country> getCountryById(Integer id) {
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
    	return Optional.ofNullable(client.get(countryDefinition.getUri() + "/" + id, params, Country.class));
    }
    
    @ExternalCall
    public Optional<Geography> getGeographyById(Integer id) {
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
        return Optional.ofNullable(client.get(geoDefinition.getUri() + "/" + id, params, Geography.class));
    }

    private CacheLoader<String, Optional<Geography>> createCacheLoaderForLocationCodeToGeographyCache() {
        return new CacheLoader<String, Optional<Geography>>() {
            @Override
            public Optional<Geography> load(final String code) throws Exception {
                final List<Geography> geography = client.get(geoDefinition.getUri() + "/" + code, null, new GenericType<List<Geography>>(){});

                if (geography == null || geography.isEmpty()) {
                    return Optional.empty();
                } else {
                    return Optional.ofNullable(geography.get(0));
                }
            }
        };
    }
}
