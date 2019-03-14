package com.inttra.mercury.rates.batch.application.persistence;

import com.codahale.metrics.annotation.Timed;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.rholder.retry.RetryException;
import com.github.rholder.retry.Retryer;
import com.github.rholder.retry.RetryerBuilder;
import com.github.rholder.retry.StopStrategies;
import com.github.rholder.retry.WaitStrategies;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.appianway.MetaData;
import com.inttra.atlantida.network.retry.LoggingRetryListener;
import com.inttra.atlantida.queue.DropOffQueue;
import com.inttra.atlantida.queue.SimpleQueueMessage;
import com.inttra.mercury.rates.batch.infrastructure.queue.Bindings;
import com.inttra.mercury.rates.commons.application.persistence.QueueCommand;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

@Slf4j
@Singleton
public class RatesPersistenceQueue {
    private final DropOffQueue persistenceQueue;
    private final ObjectMapper objectMapper;
    private final Retryer<Void> retryer = RetryerBuilder.<Void>newBuilder()
            .retryIfRuntimeException()
            .withWaitStrategy(WaitStrategies.exponentialWait(200, 2, TimeUnit.SECONDS))
            .withStopStrategy(StopStrategies.stopAfterAttempt(5))
            .withRetryListener(new LoggingRetryListener("Cannot put message to persistence SQS queue"))
            .build();

    @Inject
    public RatesPersistenceQueue(@Bindings.DynamoDropOffQueue DropOffQueue persistenceQueue, ObjectMapper objectMapper) {
        this.persistenceQueue = persistenceQueue;
        this.objectMapper = objectMapper;
    }

    @Timed
    public void put(MetaData metaData, QueueCommand command) {
        try {
            retryer.call(() -> {
                sendToQueue(metaData, command);
                return null;
            });
        } catch (ExecutionException | RetryException e) {
            log.error("Unable to process command {}", command);
        }
    }

    private void sendToQueue(MetaData metaData, QueueCommand command) {
        try {
            String commandJson = objectMapper.writeValueAsString(command);
            metaData.getProjections().put(QueueCommand.COMMAND, commandJson);
            String metaDataJson = objectMapper.writeValueAsString(metaData);
            persistenceQueue.put(SimpleQueueMessage.builder()
                    .body(metaDataJson)
                    .build());
        } catch (JsonProcessingException e) {
            log.error("Unable to convert save command to json: " + command, e);
            throw new RuntimeException(e);
        } catch (Exception e) {
            log.error("Unable to send command to queue", e);
            throw e;
        }
    }
}
