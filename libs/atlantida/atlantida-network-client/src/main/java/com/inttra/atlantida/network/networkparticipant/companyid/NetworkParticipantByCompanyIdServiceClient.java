package com.inttra.atlantida.network.networkparticipant.companyid;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.network.NetworkServiceConfig;
import com.inttra.atlantida.network.auth.AccessToken;
import com.inttra.atlantida.network.auth.AuthClient;
import com.inttra.atlantida.network.networkparticipant.SimpleNetworkParticipant;
import com.inttra.atlantida.network.participant.NetworkParticipant;
import com.inttra.atlantida.network.participant.NetworkParticipantByCompanyIdClient;
import com.inttra.atlantida.network.participant.NetworkParticipantNotFoundException;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Slf4j
@Singleton
public class NetworkParticipantByCompanyIdServiceClient implements NetworkParticipantByCompanyIdClient {
    private static final String GET_NP_PATH = "/network/reference/participants";

    private final Client jerseyClient;
    private final NetworkServiceConfig networkServiceConfig;
    private final AuthClient authClient;

    @Inject
    public NetworkParticipantByCompanyIdServiceClient(Client jerseyClient,
                                                      AuthClient authClient,
                                                      NetworkServiceConfig networkServiceConfig) {
        this.jerseyClient = jerseyClient;
        this.authClient = authClient;
        this.networkServiceConfig = networkServiceConfig;
    }

    @Override
    public NetworkParticipant getNetworkParticipantByInttraCompanyId(final Integer inttraCompanyId)
            throws NetworkParticipantNotFoundException {
        final AccessToken token = authClient.requestToken();
        final Invocation.Builder request = jerseyClient.target(networkServiceConfig.getUri())
                .path(GET_NP_PATH)
                .queryParam("inttraCompanyId", inttraCompanyId)
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, token.getTokenType() + " " + token.getAccessToken());

        final List<SimpleNetworkParticipant> networkParticipants = request.get(new GenericType<List<SimpleNetworkParticipant>>() {
        });

        if (networkParticipants != null && !networkParticipants.isEmpty() && networkParticipants.get(0) != null) {
            return networkParticipants.get(0);
        }
        throw new NetworkParticipantNotFoundException("Cannot obtain network participant via company id");
    }
}
