package com.inttra.mercury.oceanschedules.collector.client.networkservices.country;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.cache.local.WithLocalCache;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.collector.client.networkservices.NetworkServiceClient;
import com.inttra.mercury.oceanschedules.collector.client.networkservices.country.model.Country;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.GenericType;
import java.util.Optional;


/**
 * handles retrieving of country details from network services
 *
 */
@Slf4j
public class CountryClient {
    private static final String COUNTRY_SERVICE_KEY = "country";
    private final NetworkServiceClient client;
    private final ServiceDefinition countryServiceDefinition;
    @Inject
    public CountryClient(@Named(COUNTRY_SERVICE_KEY) ServiceDefinition countryServiceDefinition,
                         NetworkServiceClient client) {
        this.client = client;
        this.countryServiceDefinition = countryServiceDefinition;
    }

    @WithLocalCache(cacheName = "COUNTRY_BY_ID_CACHE", maximumSize = 1000, expireAfterWriteInMinutes = 30)
    public Optional<Country> getCountryById(Integer id) {
        String url = countryServiceDefinition.getUri() + "/" + id.toString();
        return client.get(url, null, null, new GenericType<Country>(){});
    }

}

