package com.inttra.mercury.booking.client;

import com.inttra.mercury.booking.model.Common.Artifacts.LocationAlias;
import javax.inject.Singleton;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.google.inject.Inject;
import javax.ws.rs.client.Client;
import com.inttra.mercury.rest.ServiceLocator;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.booking.client.AuthClient;
import com.inttra.mercury.auth.model.Token;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.Invocation.Builder;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.GenericType;

import java.util.List;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkLocation;


@Singleton
public class NetworkLocationServiceClient {

    private static final Logger logger =
        LoggerFactory.getLogger(NetworkLocationServiceClient.class);

    private static final String SERVICE_NAME = "geography";

    private final Client jerseyClient;

    private final String npServiceUrl;

    private final AuthClient authClient;

    @Inject
    public NetworkLocationServiceClient(
        final Client jerseyClient, final ServiceLocator serviceLocator, final AuthClient authClient) {
        this.jerseyClient = jerseyClient;
        final ServiceDefinition npService =
            serviceLocator
                .findService(SERVICE_NAME)
                .orElseThrow(() -> new RuntimeException("Cannot find service:" + SERVICE_NAME));
        this.npServiceUrl = npService.getUri();
        this.authClient = authClient;
        logger.info(String.format("NetworkLocationServiceClient service URL is %s", npServiceUrl));
    }

    public NetworkLocation getLocationFromUNCLOCCode(String unlocode){
        Token token = authClient.getToken();
        Invocation.Builder request =
            jerseyClient
                .target(
                    String.format(
                        "%s/network/reference/geography/{code}", npServiceUrl))
                .resolveTemplate("code", unlocode)
                .request(javax.ws.rs.core.MediaType.APPLICATION_JSON_TYPE)
                .header(
                    HttpHeaders.AUTHORIZATION,
                    String.format("%s %s", token.getTokenType(), token.getAccessToken()));
        try {
            List<NetworkLocation> resultLocations = request.get(new GenericType<List<NetworkLocation>>() {});
            if(resultLocations.size() > 0)
                return  resultLocations.get(0);
            else
                return null;
        } catch (javax.ws.rs.NotFoundException e) {
            return null;
        }
    }

    public LocationAlias getAlias(Integer ownerId, String alias){
        Token token = authClient.getToken();
        Invocation.Builder request =
            jerseyClient
                .target(
                    String.format(
                        "%s/network/geography/aliases/{alias}", npServiceUrl))
                .resolveTemplate("alias", alias)
                .queryParam("participantId", ownerId)
                .request(javax.ws.rs.core.MediaType.APPLICATION_JSON_TYPE)
                .header(
                    HttpHeaders.AUTHORIZATION,
                    String.format("%s %s", token.getTokenType(), token.getAccessToken()));

        try {
            return request.get(LocationAlias.class);
        } catch (javax.ws.rs.NotFoundException e) {
            return null;
        }
    }

}
