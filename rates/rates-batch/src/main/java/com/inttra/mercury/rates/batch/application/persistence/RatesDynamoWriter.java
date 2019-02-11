package com.inttra.mercury.rates.batch.application.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.queue.PickUpQueue;
import com.inttra.atlantida.queue.QueueMessage;
import com.inttra.atlantida.queue.QueueMessagesHandler;
import com.inttra.mercury.rates.commons.application.persistence.QueueCommand;
import com.inttra.mercury.rates.commons.application.persistence.QueueCommandHandler;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.List;

@Slf4j
@Singleton
public class RatesDynamoWriter implements QueueMessagesHandler {
    private final ObjectMapper objectMapper;
    private final QueueCommandHandler queueCommandHandler;

    @Inject
    public RatesDynamoWriter(ObjectMapper objectMapper, QueueCommandHandler queueCommandHandler) {
        this.objectMapper = objectMapper;
        this.queueCommandHandler = queueCommandHandler;
    }

    @Override
    public void onMessagesPolled(PickUpQueue queue, List<QueueMessage> messages) {
        if (messages != null && !messages.isEmpty()) {
            for (QueueMessage message : messages) {
                try {
                    QueueCommand queueCommand = objectMapper.readValue(message.getBody(), QueueCommand.class);
                    queueCommand.visit(queueCommandHandler);
                    queue.ack(message.getReceiptHandle());
                } catch (IOException e) {
                    log.error("Unable to read the message: " + message, e);
                } catch (Exception e) {
                    log.error("Unable to handle backpressure message: " + message, e);
                }
            }
        }
    }
}
