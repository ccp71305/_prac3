package com.inttra.atlantida.network.country;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.network.Bindings;
import com.inttra.atlantida.network.auth.AccessToken;
import com.inttra.atlantida.network.auth.AuthClient;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;

@Singleton
@Slf4j
public class CountryServiceClient implements CountryClient {
    private static final String GET_COUNTRY_BY_ID = "/network/reference/country/{countryId}";

    private final Client jerseyClient;
    private final String serviceUrl;
    private final AuthClient authClient;

    @Inject
    public CountryServiceClient(Client jerseyClient,
                                @Bindings.Retryer AuthClient authClient,
                                String hostBaseUri) {
        this.jerseyClient = jerseyClient;
        this.serviceUrl = hostBaseUri + GET_COUNTRY_BY_ID;
        this.authClient = authClient;
    }

    @Override
    public Country getByCountryId(Integer countryId) throws CountryNotFoundException {
        final AccessToken token = authClient.requestToken();
        final Invocation.Builder request = jerseyClient.target(serviceUrl)
                .path(GET_COUNTRY_BY_ID)
                .resolveTemplate("countryId", countryId)
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, token.getTokenType() + " " + token.getAccessToken());

        final SimpleCountry country = request.get(new GenericType<SimpleCountry>() {
        });

        if (country == null) {
            throw new CountryNotFoundException("Cannot find country by id: " + countryId);
        }

        return country;
    }
}
