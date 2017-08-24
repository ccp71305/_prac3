package com.inttra.mercury.connections.service;

import com.google.inject.Inject;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.connections.model.Alias;
import com.inttra.mercury.rest.ServiceLocator;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import java.util.Optional;

@Slf4j
public class AliasServiceClient {

    private static final String SERVICE_NAME = "alias";
    private static final String PARTICIPANT = "PARTICIPANT";

    private final Client jerseyClient;
    private final ServiceDefinition serviceDefinition;

    @Inject
    public AliasServiceClient(final Client jerseyClient, final ServiceLocator serviceLocator) {
        this.jerseyClient = jerseyClient;
        this.serviceDefinition = serviceLocator.findService(SERVICE_NAME, "GET")
                .orElseThrow(() -> new RuntimeException("Cannot find service:" + SERVICE_NAME));
    }

    public Optional<Alias> getAliasBetweenNetworkParticipants(final int aliasOwnerId,
                                                              final int aliasRefId,
                                                              final String auth_token) {
        final Invocation.Builder request = jerseyClient.target(serviceDefinition.getUri())
                .resolveTemplate("owner", PARTICIPANT)
                .resolveTemplate("ownerId", aliasOwnerId)
                .resolveTemplate("refType", PARTICIPANT)
                .queryParam("refId", aliasRefId)
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, auth_token);

        try {
            return Optional.ofNullable(request.method(serviceDefinition.getMethod(), Alias.class));
        } catch (Exception ex) {
            log.error("Cannot get alias between participants: " + aliasOwnerId + " and " + aliasRefId, ex);
            return Optional.empty();
        }
    }
}
