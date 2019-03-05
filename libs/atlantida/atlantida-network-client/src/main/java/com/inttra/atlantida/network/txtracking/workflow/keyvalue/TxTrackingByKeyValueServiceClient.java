package com.inttra.atlantida.network.txtracking.workflow.keyvalue;

import com.google.inject.Inject;
import com.inttra.atlantida.network.NetworkServiceConfig;
import com.inttra.atlantida.network.auth.AccessToken;
import com.inttra.atlantida.network.auth.AuthClient;
import com.inttra.atlantida.network.txtracking.TxTrackingByKeyValueClient;
import com.inttra.atlantida.network.txtracking.TxTrackingWorkflowList;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import java.util.Map;

public class TxTrackingByKeyValueServiceClient implements TxTrackingByKeyValueClient {
    private static final String PATH = "/network/utility/tx-tracking/workflow";
    private static final String ERROR_MESSAGE = "Cannot retrieve any transaction tracking workflows by key-value";

    private final Client jerseyClient;
    private final AuthClient authClient;
    private final NetworkServiceConfig networkServiceConfig;

    @Inject
    public TxTrackingByKeyValueServiceClient(Client jerseyClient,
                                             AuthClient authClient,
                                             NetworkServiceConfig networkServiceConfig) {
        this.authClient = authClient;
        this.jerseyClient = jerseyClient;
        this.networkServiceConfig = networkServiceConfig;
    }

    @Override
    public TxTrackingWorkflowList workflowsByKeyValue(Map<String, String> queryParams) {
        final AccessToken token = authClient.requestToken();
        WebTarget target = jerseyClient.target(networkServiceConfig.getUri())
                .path(PATH);
        for (Map.Entry<String, String> entry : queryParams.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            target = target.queryParam(key, value);
        }
        final Invocation.Builder request = target
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, token.getTokenType() + " " + token.getAccessToken());
        WorkFlowsByKeyValueResponse workFlowByTextResponse = request.get(WorkFlowsByKeyValueResponse.class);
        if (workFlowByTextResponse == null || workFlowByTextResponse.getWorkflows() == null) {
            throw new RuntimeException(ERROR_MESSAGE);
        }
        return workFlowByTextResponse;
    }
}
