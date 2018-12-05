package com.inttra.atlantida.network.txtracking.text;

import com.google.inject.Inject;
import com.inttra.atlantida.network.NetworkServiceConfig;
import com.inttra.atlantida.network.auth.AccessToken;
import com.inttra.atlantida.network.auth.AuthClient;
import com.inttra.atlantida.network.txtracking.TxTrackingByTextClient;
import com.inttra.atlantida.network.txtracking.TxTrackingWorkflow;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import java.util.List;

public class TxTrackingByTextServiceClient implements TxTrackingByTextClient {
    private static final String SEARCH_PATH = "/network/utility/tx-tracking/search";
    private static final String ERROR_MESSAGE = "Cannot retrieve any transaction tracking workflows by text";

    private final Client jerseyClient;
    private final AuthClient authClient;
    private final NetworkServiceConfig networkServiceConfig;

    @Inject
    public TxTrackingByTextServiceClient(Client jerseyClient,
                                         AuthClient authClient,
                                         NetworkServiceConfig networkServiceConfig) {
        this.authClient = authClient;
        this.jerseyClient = jerseyClient;
        this.networkServiceConfig = networkServiceConfig;
    }

    @Override
    public List<? extends TxTrackingWorkflow> workflowsByText(String text) {
        final AccessToken token = authClient.requestToken();
        final Invocation.Builder request = jerseyClient.target(networkServiceConfig.getUri() + SEARCH_PATH)
                .resolveTemplate("q", text)
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, token.getTokenType() + " " + token.getAccessToken());
        WorkFlowsByTextResponse workFlowByTextResponse = request.get(WorkFlowsByTextResponse.class);
        if (workFlowByTextResponse == null || workFlowByTextResponse.getWorkflows() == null) {
            throw new RuntimeException(ERROR_MESSAGE);
        }
        return workFlowByTextResponse.getWorkflows();
    }
}
