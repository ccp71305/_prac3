package com.inttra.atlantida.network.txtracking.text;

import com.github.rholder.retry.RetryException;
import com.github.rholder.retry.Retryer;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.network.Bindings;
import com.inttra.atlantida.network.retry.RetryerFactory;
import com.inttra.atlantida.network.txtracking.TxTrackingByTextClient;
import com.inttra.atlantida.network.txtracking.TxTrackingWorkflow;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.concurrent.ExecutionException;

@Singleton
@Slf4j
public class RetryingTxTrackingByTextClient implements TxTrackingByTextClient {
    private static final String RETRYER_MESSAGE = "Could not get transaction tracking workflows by text";

    private final TxTrackingByTextClient txTrackingByTextClient;
    private final Retryer<List<? extends TxTrackingWorkflow>> retryer;

    @Inject
    RetryingTxTrackingByTextClient(
            @Bindings.Raw TxTrackingByTextClient txTrackingByTextClient,
            RetryerFactory retryerFactory) {
        this.txTrackingByTextClient = txTrackingByTextClient;
        this.retryer = retryerFactory.httpRetryer(RETRYER_MESSAGE);
    }

    @Override
    public List<? extends TxTrackingWorkflow> workflowsByText(String text) {
        try {
            return retryer.call(() -> txTrackingByTextClient.workflowsByText(text));
        } catch (ExecutionException | RetryException e) {
            log.error("Failed to get transaction tracking workflows after several attempts", e);
            throw new RuntimeException(e.getMessage());
        }
    }
}
