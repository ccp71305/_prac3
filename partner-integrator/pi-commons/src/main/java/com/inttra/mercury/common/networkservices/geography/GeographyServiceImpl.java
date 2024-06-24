package com.inttra.mercury.common.networkservices.geography;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.common.networkservices.geography.model.Country;
import com.inttra.mercury.common.networkservices.geography.model.Geography;
import com.inttra.mercury.config.ServiceDefinition;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Singleton
public class GeographyServiceImpl implements GeographyService {
    private final String GEO_SERVICE_KEY = "geography";
    private final String GEO_ALIAS_SERVICE_KEY = "geography-alias";
    private final String COUNTRY_SERVICE_KEY = "country";


    private final NetworkServiceClient client;
    private final ServiceDefinition geoDefinition;
    private final ServiceDefinition geoAliasDefinition;
    private final ServiceDefinition countryDefinition;

    @Inject
    public GeographyServiceImpl(@Named(GEO_SERVICE_KEY) final ServiceDefinition geoDefinition,
                                @Named(GEO_ALIAS_SERVICE_KEY) final ServiceDefinition geoAliasDefinition,
                                @Named(COUNTRY_SERVICE_KEY) final ServiceDefinition countryDefinition,
                                final NetworkServiceClient client) {
        this.client = client;
        this.geoDefinition = geoDefinition;
        this.geoAliasDefinition = geoAliasDefinition;
        this.countryDefinition = countryDefinition;
    }

    @Override
    public Optional<Geography> getByLocationCode(String code) {
        final Optional<List<Geography>> geography = client.get(geoDefinition.getUri() + "/" + code, null, new GenericType<List<Geography>>(){});

        return geography.flatMap(l -> (l.isEmpty() || l.get(0) == null) ? Optional.empty() : Optional.of(l.get(0)));
    }

    @Override
    public List<Geography> getByLocationCodes(List<String> codes) {
        final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();

        params.put("code", codes);

        final Optional<List<Geography>> geographies = client.get(geoDefinition.getUri() + "/codes", params, new GenericType<List<Geography>>() {
        });

        return geographies.orElse(Collections.emptyList());
    }

    @Override
    public Optional<Country> getCountryById(Integer id) {
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
    	// service returns null if record doesn't exist
    	return client.get(countryDefinition.getUri() + "/" + id, params, Country.class);
    }

    @Override
    public Optional<Geography> getGeographyById(Integer id) {
    	final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
    	return client.get(geoDefinition.getUri() + "/search/" + id, params, Geography.class);	
    }

    @Override
    public Optional<Country> getCountryByISOCode(String isoCodeValue){
        final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();
        params.add("ISOAlpha2",isoCodeValue);

        final Optional<List<Country>> countryList = client.get(countryDefinition.getUri(), params, new GenericType<List<Country>>(){});
        return countryList.flatMap(cl -> (cl.isEmpty() || cl.get(0) == null) ? Optional.empty() : Optional.of(cl.get(0)));
    }


}
