package com.inttra.atlantida.network.txtracking.workflow.id;

import com.github.rholder.retry.RetryException;
import com.github.rholder.retry.Retryer;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.network.Bindings;
import com.inttra.atlantida.network.retry.RetryerFactory;
import com.inttra.atlantida.network.txtracking.TxTrackingByIdClient;
import com.inttra.atlantida.network.txtracking.TxTrackingWorkflow;
import com.inttra.atlantida.network.txtracking.TxTrackingWorkflowNotFoundException;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ExecutionException;

@Singleton
@Slf4j
public class RetryingTxTrackingByIdClient implements TxTrackingByIdClient {
    private static final String RETRYER_MESSAGE = "Could not get TxTrackingWorkflow by workflowId";

    private final TxTrackingByIdClient txTrackingByIdClient;
    private final Retryer<TxTrackingWorkflow> retryer;

    @Inject
    RetryingTxTrackingByIdClient(
            @Bindings.Raw TxTrackingByIdClient txTrackingByIdClient,
            RetryerFactory retryerFactory) {
        this.txTrackingByIdClient = txTrackingByIdClient;
        this.retryer = retryerFactory.httpRetryer(RETRYER_MESSAGE,
                throwable -> throwable instanceof TxTrackingWorkflowNotFoundException);
    }

    @Override
    public TxTrackingWorkflow workflowById(String workflowId) throws TxTrackingWorkflowNotFoundException {
        try {
            return retryer.call(() -> txTrackingByIdClient.workflowById(workflowId));
        } catch (ExecutionException | RetryException e) {
            log.error("Failed to get TxTrackingWorkflow after several attempts", e);
            throw new TxTrackingWorkflowNotFoundException(e.getMessage());
        }
    }
}
