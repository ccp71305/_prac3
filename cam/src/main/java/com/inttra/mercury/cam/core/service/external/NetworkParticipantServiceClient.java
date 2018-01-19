package com.inttra.mercury.cam.core.service.external;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.Alias;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rest.ServiceLocator;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.NotFoundException;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Singleton
public class NetworkParticipantServiceClient {
    public static final String CAM_MODULE = "ContainerAllocationManagement";

    private static final String SERVICE_NAME = "network-participant";
    private static final String GET_NP_PATH = "/network/reference/participants";
    private static final String GET_NP_BY_ID_PATH = "/network/reference/participants/{networkParticipantId}";
    private static final String GET_NP_BY_PATH = "/network/reference/participants";
    private static final String VERIFY_CONNECTION_PATH = "/network/connections/verify";
    private static final String CONTAINER_TYPE_PATH = "/network/containertype/all";
    private static final String GET_ALIAS_PATH = "/network/participants/aliases/{alias}";
    private static final String GET_ALIAS_BETWEEN_PATH = "/network/participants/{participantId}/aliases";

    //clean up after migration complete
    private static final String MIGRATION_CONNECTION = "/network/connections/list-customers";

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

    public Optional<NetworkParticipant> findNetworkParticipantByScac(String scac) {
        final Token token = authClient.getToken();
        final Invocation.Builder request = jerseyClient.target(npServiceUrl + GET_NP_BY_PATH)
                .queryParam("scacCode", scac)
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, token.getTokenType() + " " + token.getAccessToken());

        try {
            final List<NetworkParticipant> networkParticipants = request.get(new GenericType<List<NetworkParticipant>>() {
            });

            if (networkParticipants != null && !networkParticipants.isEmpty()) {
                return Optional.of(networkParticipants.get(0));
            } else {
                return Optional.empty();
            }
        } catch (NotFoundException ex) {
            log.error("Cannot get networkParticipant with scacCode: " + scac, ex);
            return Optional.empty();
        }
    }

    public List<NetworkParticipant> findNetworkParticipantsByGlobalParentId(Integer globalParentId) {
        final Token token = authClient.getToken();
        final Invocation.Builder request = jerseyClient.target(npServiceUrl + GET_NP_BY_PATH)
                .queryParam("globalParentId", globalParentId)
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, token.getTokenType() + " " + token.getAccessToken());

        try {
            return request.get(new GenericType<List<NetworkParticipant>>() {
            });
        } catch (NotFoundException ex) {
            log.error("Cannot find networkParticipants with globalParentId: " + globalParentId, ex);
            return Collections.emptyList();
        }
    }

    public Map<Integer, Boolean> verifyConnectionBetweenParticipants(final Integer globalParticipantId,
                                                                     final String type,
                                                                     final List<Integer> idsToVerify) {
        final Token token = authClient.getToken();
        final Invocation.Builder request = jerseyClient.target(npServiceUrl + VERIFY_CONNECTION_PATH)
                .queryParam("globalParticipantId", globalParticipantId)
                .queryParam("module", CAM_MODULE)
                .queryParam("type", type)
                .queryParam("targetId", idsToVerify.toArray())
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, token.getTokenType() + " " + token.getAccessToken());

        try {
            final Map<Integer, Boolean> result = request.get(new GenericType<Map<Integer, Boolean>>() {
            });
            return result != null ? result : Collections.emptyMap();
        } catch (NotFoundException ex) {
            log.error(String.format(
                    "Cannot verify connections of type %s for participant %d",
                    type,
                    globalParticipantId), ex);
            return Collections.emptyMap();
        }
    }

    public List<ContainerType> getContainerTypes() {
        final Token token = authClient.getToken();
        final Invocation.Builder request = jerseyClient.target(npServiceUrl + CONTAINER_TYPE_PATH)
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, token.getTokenType() + " " + token.getAccessToken());

        try {
            return request.get(new GenericType<List<ContainerType>>() {
            });
        } catch (NotFoundException ex) {
            log.error("Cannot retrieve container types", ex);
            return Collections.emptyList();
        }
    }

    public Optional<Alias> findAlias(final String aliasName, Integer ownerId) {
        final Token token = authClient.getToken();
        final Invocation.Builder request = jerseyClient.target(npServiceUrl)
                .path(GET_ALIAS_PATH)
                .resolveTemplate("alias", aliasName)
                .queryParam("participantId", ownerId)
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, token.getTokenType() + " " + token.getAccessToken());

        try {
            final Alias alias = request.get(Alias.class);
            return Optional.of(alias);
        } catch (NotFoundException ex) {
            log.error(String.format("Cannot get alias with name=%s and ownerId=%s", aliasName, ownerId), ex);
            return Optional.empty();
        }
    }

    public Optional<Alias> getAliasBetween(Integer refId, Integer ownerId) {
        final Token token = authClient.getToken();
        final Invocation.Builder request = jerseyClient.target(npServiceUrl)
                .path(GET_ALIAS_BETWEEN_PATH)
                .resolveTemplate("participantId", refId)
                .queryParam("ownerId", ownerId)
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, token.getTokenType() + " " + token.getAccessToken());

        try {
            final Alias alias = request.get(Alias.class);
            return Optional.of(alias);
        } catch (NotFoundException ex) {
            log.error(String.format("Cannot get alias between refId=%s and ownerId=%s", refId, ownerId), ex);
            return Optional.empty();
        }
    }

    public List<Customer> getCustomers(Integer from, Integer size) {
        final Token token = authClient.getToken();
        final Invocation.Builder request = jerseyClient.target(npServiceUrl + MIGRATION_CONNECTION)
                .queryParam("from", from)
                .queryParam("size", size)
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, token.getTokenType() + " " + token.getAccessToken());

        try {
            return request.get(new GenericType<List<Customer>>() {
            });
        } catch (Exception ex) {
            log.error("Cannot get customers: ", ex);
            throw new RuntimeException(ex);
        }
    }

    public Integer getGlobalParticipantId(final Integer inttraCompanyId) throws NetworkParticipantNotFoundException {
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
