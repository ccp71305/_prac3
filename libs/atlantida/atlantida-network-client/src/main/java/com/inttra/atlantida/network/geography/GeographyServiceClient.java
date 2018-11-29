package com.inttra.atlantida.network.geography;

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
import java.util.List;

@Slf4j
@Singleton
public class GeographyServiceClient implements GeographyClient {
    private static final String GET_LOCATION_BY_UNLOCCODE = "/network/reference/geography/{code}";

    private final Client jerseyClient;
    private final String serviceUrl;
    private final AuthClient authClient;

    @Inject
    public GeographyServiceClient(Client jerseyClient,
                                  @Bindings.Retryer AuthClient authClient,
                                  String hostBaseUri) {
        this.jerseyClient = jerseyClient;
        this.serviceUrl = hostBaseUri + GET_LOCATION_BY_UNLOCCODE;
        this.authClient = authClient;
    }

    @Override
    public Geography getByUnloCode(final String unloCode) throws GeographyNotFoundException {
        final AccessToken token = authClient.requestToken();
        final Invocation.Builder request = jerseyClient.target(serviceUrl)
                .path(GET_LOCATION_BY_UNLOCCODE)
                .resolveTemplate("code", unloCode)
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, token.getTokenType() + " " + token.getAccessToken());

        final List<SimpleGeography> geographies = request.get(new GenericType<List<SimpleGeography>>() {
        });

        if (geographies != null && !geographies.isEmpty() && geographies.get(0) != null) {
            return geographies.get(0);
        }
        throw new GeographyNotFoundException("Cannot get geography by code: " + unloCode);
    }

}
