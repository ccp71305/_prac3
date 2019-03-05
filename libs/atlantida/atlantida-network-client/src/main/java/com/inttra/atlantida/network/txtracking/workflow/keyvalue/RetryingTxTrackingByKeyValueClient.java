package com.inttra.atlantida.network.txtracking.workflow.keyvalue;

import com.github.rholder.retry.RetryException;
import com.github.rholder.retry.Retryer;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.network.Bindings;
import com.inttra.atlantida.network.retry.RetryerFactory;
import com.inttra.atlantida.network.txtracking.TxTrackingByKeyValueClient;
import com.inttra.atlantida.network.txtracking.TxTrackingWorkflowList;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.ExecutionException;

@Singleton
@Slf4j
public class RetryingTxTrackingByKeyValueClient implements TxTrackingByKeyValueClient {
    private static final String RETRYER_MESSAGE = "Could not get transaction tracking workflows by key-value";

    private final TxTrackingByKeyValueClient txTrackingByKeyValueClient;
    private final Retryer<TxTrackingWorkflowList> retryer;

    @Inject
    RetryingTxTrackingByKeyValueClient(
            @Bindings.Raw TxTrackingByKeyValueClient txTrackingByKeyValueClient,
            RetryerFactory retryerFactory) {
        this.txTrackingByKeyValueClient = txTrackingByKeyValueClient;
        this.retryer = retryerFactory.httpRetryer(RETRYER_MESSAGE);
    }

    @Override
    public TxTrackingWorkflowList workflowsByKeyValue(Map<String, String> queryParams) {
        try {
            return retryer.call(() -> txTrackingByKeyValueClient.workflowsByKeyValue(queryParams));
        } catch (ExecutionException | RetryException e) {
            log.error("Failed to get transaction tracking workflows after several attempts", e);
            throw new RuntimeException(e.getMessage());
        }
    }
}
