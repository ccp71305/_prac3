package com.inttra.mercury.rates.batch.application.persistence;

import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.batch.infrastructure.MessageQueue;
import com.inttra.mercury.rates.batch.infrastructure.MessagesHandler;
import com.inttra.mercury.rates.commons.application.persistence.QueueCommand;
import com.inttra.mercury.rates.commons.application.persistence.QueueCommandHandler;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.List;

@Slf4j
@Singleton
public class RatesDynamoWriter implements MessagesHandler {
    private final ObjectMapper objectMapper;
    private final QueueCommandHandler queueCommandHandler;

    @Inject
    public RatesDynamoWriter(ObjectMapper objectMapper, QueueCommandHandler queueCommandHandler) {
        this.objectMapper = objectMapper;
        this.queueCommandHandler = queueCommandHandler;
    }

    @Override
    public void onMessagesPolled(MessageQueue queue, List<Message> messages) {
        if (messages != null && !messages.isEmpty()) {
            for (Message message : messages) {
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
        } else {
            log.debug("Polled 0 messages. DynamoDB backpressure queue is empty.");
        }
    }
}
