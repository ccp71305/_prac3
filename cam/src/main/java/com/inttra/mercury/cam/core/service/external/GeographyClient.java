package com.inttra.mercury.cam.core.service.external;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.cam.core.model.Geography;
import com.inttra.mercury.config.ServiceDefinition;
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
public class GeographyClient {

    private static final String SERVICE_NAME = "geography";
    private static final String GET_LOCATION_BY_UNLOCCODE = "/network/reference/geography/{code}";
    private static final String GET_GEOGRAPHY_BY_ID = "/network/reference/geography/search/{locationId}";

    private final Client jerseyClient;
    private final String serviceUrl;
    private final AuthClient authClient;

    @Inject
    public GeographyClient(final Client jerseyClient,
                           final ServiceLocator serviceLocator,
                           final AuthClient authClient) {
        this.jerseyClient = jerseyClient;
        final ServiceDefinition serviceDefinition = serviceLocator.findService(SERVICE_NAME)
                .orElseThrow(() -> new RuntimeException("Cannot find service:" + SERVICE_NAME));
        this.serviceUrl = serviceDefinition.getUri();
        this.authClient = authClient;
    }

    public Optional<Geography> getGeographyById(final Integer locationId) {
        final Token token = authClient.getToken();
        final Invocation.Builder request = jerseyClient.target(serviceUrl + GET_GEOGRAPHY_BY_ID)
                .resolveTemplate("locationId", locationId)
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, token.getTokenType() + " " + token.getAccessToken());

        try {
            final Geography geography = request.get(Geography.class);
            return Optional.ofNullable(geography);
        } catch (Exception ex) {
            log.error("Cannot get geography with id: " + locationId, ex);
            return Optional.empty();
        }
    }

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
