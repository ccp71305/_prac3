package com.inttra.mercury.rates.commons.infrastructure.external.geography;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rates.commons.infrastructure.GeographyClient;
import com.inttra.mercury.rates.commons.infrastructure.external.AuthClient;
import com.inttra.mercury.rest.ServiceLocator;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.NotFoundException;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import java.util.List;
import java.util.Optional;

@Slf4j
@Singleton
public class GeographyServiceClient implements GeographyClient {

    private static final String SERVICE_NAME = "geography";
    private static final String GET_LOCATION_BY_UNLOCCODE = "/network/reference/geography/{code}";

    private final Client jerseyClient;
    private final String serviceUrl;
    private final AuthClient authClient;

    @Inject
    public GeographyServiceClient(final Client jerseyClient,
                                  final ServiceLocator serviceLocator,
                                  final AuthClient authClient) {
        this.jerseyClient = jerseyClient;
        final ServiceDefinition serviceDefinition = serviceLocator.findService(SERVICE_NAME)
                .orElseThrow(() -> new RuntimeException("Cannot find service:" + SERVICE_NAME));
        this.serviceUrl = serviceDefinition.getUri();
        this.authClient = authClient;
    }

    @Override
    public Optional<Geography> getByUnlocCode(final String unlocCode) {
        final Token token = authClient.getToken();
        final Invocation.Builder request = jerseyClient.target(serviceUrl)
                .path(GET_LOCATION_BY_UNLOCCODE)
                .resolveTemplate("code", unlocCode)
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, token.getTokenType() + " " + token.getAccessToken());

        try {
            final List<Geography> geographies = request.get(new GenericType<List<Geography>>(){});
            if (geographies.isEmpty()) {
                return Optional.empty();
            }
            return Optional.of(geographies.get(0));
        } catch (NotFoundException ex) {
            log.error("Cannot get geography with unlocCode: " + unlocCode, ex);
            return Optional.empty();
        }
    }

}
