package com.inttra.mercury.rates.commons.infrastructure.external.countryidentifier;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rates.commons.infrastructure.CountryClient;
import com.inttra.mercury.rates.commons.infrastructure.external.AuthClient;
import com.inttra.mercury.rest.ServiceLocator;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.NotFoundException;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import java.util.Optional;

@Singleton
@Slf4j
public class CountryServiceClient implements CountryClient {
    private static final String SERVICE_NAME = "geography";
    private static final String GET_COUNTRY_BY_ID = "/network/reference/country/{countryId}";

    private final Client jerseyClient;
    private final String serviceUrl;
    private final AuthClient authClient;

    @Inject
    public CountryServiceClient(final Client jerseyClient,
                                final ServiceLocator serviceLocator,
                                final AuthClient authClient) {
        this.jerseyClient = jerseyClient;
        final ServiceDefinition serviceDefinition = serviceLocator.findService(SERVICE_NAME)
                .orElseThrow(() -> new RuntimeException("Cannot find service:" + SERVICE_NAME));
        this.serviceUrl = serviceDefinition.getUri();
        this.authClient = authClient;
    }

    @Override
    public Optional<Country> getByCountryId(Integer countryId) {
        final Token token = authClient.getToken();
        final Invocation.Builder request = jerseyClient.target(serviceUrl)
                .path(GET_COUNTRY_BY_ID)
                .resolveTemplate("countryId", countryId)
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, token.getTokenType() + " " + token.getAccessToken());

        try {
            final Country country = request.get(new GenericType<Country>() {
            });
            return Optional.ofNullable(country);
        } catch (NotFoundException ex) {
            log.error("Cannot get country with id: " + countryId, ex);
            return Optional.empty();
        }
    }
}
