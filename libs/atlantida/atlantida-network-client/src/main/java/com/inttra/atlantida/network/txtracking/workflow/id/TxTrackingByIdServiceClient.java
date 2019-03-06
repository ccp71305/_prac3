package com.inttra.atlantida.network.txtracking.workflow.id;

import com.google.inject.Inject;
import com.inttra.atlantida.network.NetworkServiceConfig;
import com.inttra.atlantida.network.auth.AccessToken;
import com.inttra.atlantida.network.auth.AuthClient;
import com.inttra.atlantida.network.txtracking.TxTrackingByIdClient;
import com.inttra.atlantida.network.txtracking.TxTrackingWorkflow;
import com.inttra.atlantida.network.txtracking.TxTrackingWorkflowNotFoundException;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import java.util.Optional;

public class TxTrackingByIdServiceClient implements TxTrackingByIdClient {
    private static final String GET_BY_ID_PATH = "/network/utility/tx-tracking/workflow/{workflowId}";
    private static final String ERROR_MESSAGE = "Cannot retrieve the transaction tracking workflow via workflowId";

    private final Client jerseyClient;
    private final AuthClient authClient;
    private final NetworkServiceConfig networkServiceConfig;

    @Inject
    public TxTrackingByIdServiceClient(Client jerseyClient,
                                       AuthClient authClient,
                                       NetworkServiceConfig networkServiceConfig) {
        this.authClient = authClient;
        this.jerseyClient = jerseyClient;
        this.networkServiceConfig = networkServiceConfig;
    }

    @Override
    public TxTrackingWorkflow workflowById(String workflowId) throws TxTrackingWorkflowNotFoundException {
        final AccessToken token = authClient.requestToken();
        final Invocation.Builder request = jerseyClient.target(networkServiceConfig.getUri())
                .path(GET_BY_ID_PATH)
                .resolveTemplate("workflowId", workflowId)
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, token.getTokenType() + " " + token.getAccessToken());
        WorkFlowByIdResponse workFlowByIdResponse = request.get(WorkFlowByIdResponse.class);
        return Optional.ofNullable(workFlowByIdResponse)
                .map(WorkFlowByIdResponse::getWorkflow)
                .orElseThrow(() -> new TxTrackingWorkflowNotFoundException(ERROR_MESSAGE));
    }
}
