package com.inttra.atlantida.network.txtracking.event.id;

import com.github.rholder.retry.RetryException;
import com.github.rholder.retry.Retryer;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.network.Bindings;
import com.inttra.atlantida.network.retry.RetryerFactory;
import com.inttra.atlantida.network.txtracking.TxTrackingEvent;
import com.inttra.atlantida.network.txtracking.TxTrackingEventByIdClient;
import com.inttra.atlantida.network.txtracking.TxTrackingEventNotFoundException;
import com.inttra.atlantida.network.txtracking.TxTrackingWorkflowNotFoundException;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ExecutionException;

@Singleton
@Slf4j
public class RetryingTxTrackingEventByIdClient implements TxTrackingEventByIdClient {
    private static final String RETRYER_MESSAGE = "Could not get TxTracking Event by id";

    private final TxTrackingEventByIdClient txTrackingEventByIdClient;
    private final Retryer<TxTrackingEvent> retryer;

    @Inject
    RetryingTxTrackingEventByIdClient(
            @Bindings.Raw TxTrackingEventByIdClient txTrackingEventByIdClient,
            RetryerFactory retryerFactory) {
        this.txTrackingEventByIdClient = txTrackingEventByIdClient;
        this.retryer = retryerFactory.httpRetryer(RETRYER_MESSAGE,
                throwable -> throwable instanceof TxTrackingWorkflowNotFoundException);
    }

    @Override
    public TxTrackingEvent eventById(String eventId) throws TxTrackingEventNotFoundException {
        try {
            return retryer.call(() -> txTrackingEventByIdClient.eventById(eventId));
        } catch (ExecutionException | RetryException e) {
            log.error("Failed to get TxTracking Event after several attempts", e);
            throw new TxTrackingEventNotFoundException(e.getMessage());
        }
    }
}
