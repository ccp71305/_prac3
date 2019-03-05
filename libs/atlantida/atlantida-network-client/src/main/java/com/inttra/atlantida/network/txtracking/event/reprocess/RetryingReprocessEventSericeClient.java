package com.inttra.atlantida.network.txtracking.event.reprocess;

import com.github.rholder.retry.RetryException;
import com.github.rholder.retry.Retryer;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.network.Bindings;
import com.inttra.atlantida.network.retry.RetryerFactory;
import com.inttra.atlantida.network.txtracking.TxTrackingReprocessEvent;
import com.inttra.atlantida.network.txtracking.TxTrackingReprocessEventClient;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ExecutionException;

@Singleton
@Slf4j
public class RetryingReprocessEventSericeClient implements TxTrackingReprocessEventClient {
    private static final String RETRYER_MESSAGE = "Could not reprocess events";

    private final TxTrackingReprocessEventClient reprocessEventServiceClient;
    private final Retryer<TxTrackingReprocessEvent> retryer;

    @Inject
    RetryingReprocessEventSericeClient(
            @Bindings.Raw TxTrackingReprocessEventClient reprocessEventServiceClient,
            RetryerFactory retryerFactory) {
        this.reprocessEventServiceClient = reprocessEventServiceClient;
        this.retryer = retryerFactory.httpRetryer(RETRYER_MESSAGE);
    }

    @Override
    public TxTrackingReprocessEvent reprocessEvents(String workflowId, String runId) {
        try {
            return retryer.call(() -> reprocessEventServiceClient.reprocessEvents(workflowId, runId));
        } catch (ExecutionException | RetryException e) {
            log.error("Failed to get reprocess events after several attempts", e);
            throw new RuntimeException(e.getMessage());
        }
    }
}
