package com.inttra.mercury.rates.batch.application.persistence;

import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.batch.infrastructure.MessageQueue;
import com.inttra.mercury.rates.batch.infrastructure.queue.Bindings;
import com.inttra.mercury.rates.commons.application.persistence.QueueCommand;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Singleton
public class RatesPersistenceQueue {
    private final MessageQueue persistenceQueue;
    private final ObjectMapper objectMapper;

    @Inject
    public RatesPersistenceQueue(@Bindings.DynamoBackpressureQueue MessageQueue persistenceQueue, ObjectMapper objectMapper) {
        this.persistenceQueue = persistenceQueue;
        this.objectMapper = objectMapper;
    }

    public void put(CanonicalRate canonicalRate) {
        QueueCommand.CanonicalRateSaveCommand rateSaveCommand = QueueCommand.CanonicalRateSaveCommand.builder()
                .canonicalRate(canonicalRate)
                .build();
        try {
            String json = objectMapper.writeValueAsString(rateSaveCommand);
            persistenceQueue.put(new Message().withBody(json));
        } catch (JsonProcessingException e) {
            log.error("Unable to convert save command to json: " + rateSaveCommand, e);
        } catch (Exception e) {
            log.error("Unable to send command to queue", e);
        }
    }
}
