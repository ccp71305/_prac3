package com.inttra.mercury.connections.service;

import com.google.inject.Inject;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.connections.model.Alias;
import com.inttra.mercury.rest.ServiceLocator;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import java.util.Optional;

@Slf4j
public class AliasServiceClient {

    private static final String SERVICE_NAME = "alias";
    private static final String PARTICIPANT = "PARTICIPANT";

    private final Client jerseyClient;
    private final ServiceDefinition resolveAliasServiceDef;
    private final ServiceDefinition addAliasServiceDef;

    @Inject
    public AliasServiceClient(final Client jerseyClient, final ServiceLocator serviceLocator) {
        this.jerseyClient = jerseyClient;
        resolveAliasServiceDef = serviceLocator.findService(SERVICE_NAME, "GET")
                .orElseThrow(() -> new RuntimeException("Cannot find service:" + SERVICE_NAME));
        addAliasServiceDef = serviceLocator.findService(SERVICE_NAME, "POST")
                .orElseThrow(() -> new RuntimeException("Cannot find service:" + SERVICE_NAME));
    }

    public Optional<Alias> getAliasBetweenNetworkParticipants(final int aliasOwnerId,
                                                              final int aliasRefId,
                                                              final String accessToken) {
        final Invocation.Builder request = jerseyClient.target(resolveAliasServiceDef.getUri())
                .resolveTemplate("owner", PARTICIPANT)
                .resolveTemplate("ownerId", aliasOwnerId)
                .resolveTemplate("refType", PARTICIPANT)
                .queryParam("refId", aliasRefId)
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, accessToken);

        try {
            return Optional.ofNullable(request.method(resolveAliasServiceDef.getMethod(), Alias.class));
        } catch (Exception ex) {
            log.error("Cannot get alias between participants: " + aliasOwnerId + " and " + aliasRefId, ex);
            return Optional.empty();
        }
    }

    public Optional<Alias> getNetworkParticipantByAlias(final int aliasOwnerId,
                                                              final String alias,
                                                              final String accessToken) {
        final Invocation.Builder request = jerseyClient.target(resolveAliasServiceDef.getUri())
                .resolveTemplate("owner", PARTICIPANT)
                .resolveTemplate("ownerId", aliasOwnerId)
                .resolveTemplate("refType", PARTICIPANT)
                .queryParam("alias", alias)
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, accessToken);

        try {
            return Optional.ofNullable(request.method(resolveAliasServiceDef.getMethod(), Alias.class));
        } catch (Exception ex) {
            log.error("Cannot get participants for owner: " + aliasOwnerId + " with alias: " + alias, ex);
            return Optional.empty();
        }
    }


    public Optional<Alias> create(final Alias alias, final String accessToken) {
        final Invocation.Builder request = jerseyClient.target(addAliasServiceDef.getUri())
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, accessToken);

        try {
            return Optional.ofNullable(request.post(Entity.entity(alias, MediaType.APPLICATION_JSON_TYPE), Alias.class));
        } catch (Exception ex) {
            log.error("Cannot create alias: " + alias, ex);
            return Optional.empty();
        }
    }
}
