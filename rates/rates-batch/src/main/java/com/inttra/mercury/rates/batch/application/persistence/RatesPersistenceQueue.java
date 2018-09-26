package com.inttra.mercury.rates.batch.application.persistence;

import com.amazonaws.services.sqs.model.Message;
import com.codahale.metrics.annotation.Timed;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.rholder.retry.RetryException;
import com.github.rholder.retry.Retryer;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.batch.infrastructure.DropOffQueue;
import com.inttra.mercury.rates.batch.infrastructure.queue.Bindings;
import com.inttra.mercury.rates.commons.application.persistence.QueueCommand;
import com.inttra.mercury.rates.commons.infrastructure.retryer.RetryerFactory;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ExecutionException;

@Slf4j
@Singleton
public class RatesPersistenceQueue {
    private final DropOffQueue persistenceQueue;
    private final ObjectMapper objectMapper;
    private final Retryer<Void> retryer = RetryerFactory.sqsRetryer("Cannot put message to persistence SQS queue");

    @Inject
    public RatesPersistenceQueue(@Bindings.DynamoDropOffQueue DropOffQueue persistenceQueue, ObjectMapper objectMapper) {
        this.persistenceQueue = persistenceQueue;
        this.objectMapper = objectMapper;
    }

    @Timed
    public void put(QueueCommand command) {
        try {
            retryer.call(() -> {
                sendToQueue(command);
                return null;
            });
        } catch (ExecutionException | RetryException e) {
            log.error("Unable to process command {}", command);
        }
    }

    private void sendToQueue(QueueCommand command) {
        try {
            String json = objectMapper.writeValueAsString(command);
            persistenceQueue.put(new Message().withBody(json));
        } catch (JsonProcessingException e) {
            log.error("Unable to convert save command to json: " + command, e);
            throw new RuntimeException(e);
        } catch (Exception e) {
            log.error("Unable to send command to queue", e);
            throw e;
        }
    }
}
