package com.inttra.atlantida.network.txtracking.event.reprocess;

import com.google.inject.Inject;
import com.inttra.atlantida.network.NetworkServiceConfig;
import com.inttra.atlantida.network.auth.AccessToken;
import com.inttra.atlantida.network.auth.AuthClient;
import com.inttra.atlantida.network.txtracking.TxTrackingReprocessEvent;
import com.inttra.atlantida.network.txtracking.TxTrackingReprocessEventClient;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;

public class ReprocessEventServiceClient implements TxTrackingReprocessEventClient {
    private static final String REPROCESS_PATH = "/network/utility/tx-tracking/reprocess/{workflowId}/{runId}";

    private final Client jerseyClient;
    private final AuthClient authClient;
    private final NetworkServiceConfig networkServiceConfig;

    @Inject
    public ReprocessEventServiceClient(Client jerseyClient,
                                       AuthClient authClient,
                                       NetworkServiceConfig networkServiceConfig) {
        this.authClient = authClient;
        this.jerseyClient = jerseyClient;
        this.networkServiceConfig = networkServiceConfig;
    }

    @Override
    public TxTrackingReprocessEvent reprocessEvents(String workflowId, String runId) {
        final AccessToken token = authClient.requestToken();
        final Invocation.Builder reprocessRequest = jerseyClient.target(networkServiceConfig.getUri())
                .path(REPROCESS_PATH)
                .resolveTemplate("workflowId", workflowId)
                .resolveTemplate("eventId", runId)
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, token.getTokenType() + " " + token.getAccessToken());
        ReprocessEventResponse reprocessResponse = reprocessRequest.get(ReprocessEventResponse.class);

        return reprocessResponse;
    }
}
