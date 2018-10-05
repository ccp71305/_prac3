package com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.companyid;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rates.commons.infrastructure.NetworkParticipantByCompanyIdClient;
import com.inttra.mercury.rates.commons.infrastructure.external.AuthClient;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.NetworkParticipant;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.NetworkParticipantNotFoundException;
import com.inttra.mercury.rest.ServiceLocator;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import java.util.List;
import java.util.Optional;

@Slf4j
@Singleton
public class NetworkParticipantByCompanyIdServiceClient implements NetworkParticipantByCompanyIdClient {
    private static final String SERVICE_NAME = "network-participant";
    private static final String GET_NP_PATH = "/network/reference/participants";

    private final Client jerseyClient;
    private final String npServiceUrl;
    private final AuthClient authClient;

    @Inject
    public NetworkParticipantByCompanyIdServiceClient(final Client jerseyClient,
                                                      final ServiceLocator serviceLocator,
                                                      final AuthClient authClient) {
        this.jerseyClient = jerseyClient;
        final ServiceDefinition npService = serviceLocator.findService(SERVICE_NAME)
                .orElseThrow(() -> new RuntimeException("Cannot find service:" + SERVICE_NAME));
        this.npServiceUrl = npService.getUri();
        this.authClient = authClient;
    }

    @Override
    public NetworkParticipant getNetworkParticipantByInttraCompanyId(final Integer inttraCompanyId)
            throws NetworkParticipantNotFoundException {
        final Token token = authClient.getToken();
        final Invocation.Builder request = jerseyClient.target(npServiceUrl + GET_NP_PATH)
                .queryParam("inttraCompanyId", inttraCompanyId)
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, token.getTokenType() + " " + token.getAccessToken());

        final List<NetworkParticipant> networkParticipants = request.get(new GenericType<List<NetworkParticipant>>() {
        });

        if (networkParticipants != null && !networkParticipants.isEmpty() && networkParticipants.get(0) != null) {
            return networkParticipants.get(0);
        }
        throw new NetworkParticipantNotFoundException("Cannot obtain network participant via company id");
    }
}
