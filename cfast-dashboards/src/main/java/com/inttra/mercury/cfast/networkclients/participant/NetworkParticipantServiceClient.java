package com.inttra.mercury.cfast.networkclients.participant;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.cfast.networkclients.AuthClient;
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
public class NetworkParticipantServiceClient {
    private static final String SERVICE_NAME = "network-participant";
    private static final String GET_NP_PATH = "/network/reference/participants";
    private static final String GET_NP_BY_ID_PATH = "/network/reference/participants/{networkParticipantId}";

    private final Client jerseyClient;
    private final String npServiceUrl;
    private final AuthClient authClient;

    @Inject
    public NetworkParticipantServiceClient(final Client jerseyClient,
                                           final ServiceLocator serviceLocator,
                                           final AuthClient authClient) {
        this.jerseyClient = jerseyClient;
        final ServiceDefinition npService = serviceLocator.findService(SERVICE_NAME)
                .orElseThrow(() -> new RuntimeException("Cannot find service:" + SERVICE_NAME));
        this.npServiceUrl = npService.getUri();
        this.authClient = authClient;
    }

    public Optional<NetworkParticipant> getNetworkParticipantByInttraCompanyId(final Integer inttraCompanyId) {
        final Token token = authClient.getToken();
        final Invocation.Builder request = jerseyClient.target(npServiceUrl + GET_NP_PATH)
                .queryParam("inttraCompanyId", inttraCompanyId)
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, token.getTokenType() + " " + token.getAccessToken());

        try {
            final List<NetworkParticipant> networkParticipants = request.get(new GenericType<List<NetworkParticipant>>() {
            });
            if (networkParticipants != null && !networkParticipants.isEmpty()) {
                return Optional.of(networkParticipants.get(0));
            }
            return Optional.empty();
        } catch (NotFoundException ex) {
            log.error("Cannot get networkParticipant with inttraCompanyId: " + inttraCompanyId, ex);
            return Optional.empty();
        }
    }

    public Optional<NetworkParticipant> getNetworkParticipantById(final Integer networkParticipantId) {
        final Token token = authClient.getToken();
        final Invocation.Builder request = jerseyClient.target(npServiceUrl + GET_NP_BY_ID_PATH)
                .resolveTemplate("networkParticipantId", networkParticipantId)
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, token.getTokenType() + " " + token.getAccessToken());

        try {
            final NetworkParticipant networkParticipant = request.get(NetworkParticipant.class);
            return Optional.ofNullable(networkParticipant);
        } catch (NotFoundException ex) {
            log.error("Cannot get networkParticipant with id: " + networkParticipantId, ex);
            return Optional.empty();
        }
    }

    public int getGlobalParticipantId(final Integer inttraCompanyId) throws NetworkParticipantNotFoundException {
        final NetworkParticipant networkParticipant = getNetworkParticipantByInttraCompanyId(
                inttraCompanyId)
                .orElseThrow(() -> new NetworkParticipantNotFoundException(inttraCompanyId));
        return getGlobalParticipantId(networkParticipant);
    }

    public static int getGlobalParticipantId(NetworkParticipant networkParticipant) {
        final Integer globalParentId = networkParticipant.getGlobalParentId();
        return globalParentId != null ? globalParentId : networkParticipant.getId();
    }
}
