package com.inttra.mercury.rates.batch.application.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.appianway.MetaData;
import com.inttra.atlantida.appianway.event.Event;
import com.inttra.atlantida.queue.PickUpQueue;
import com.inttra.atlantida.queue.QueueMessage;
import com.inttra.atlantida.queue.QueueMessagesHandler;
import com.inttra.mercury.rates.batch.infrastructure.appianway.TxTracking;
import com.inttra.mercury.rates.commons.application.persistence.QueueCommand;
import com.inttra.mercury.rates.commons.application.persistence.QueueCommandHandler;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

@Slf4j
@Singleton
public class RatesDynamoWriter implements QueueMessagesHandler {
    private final ObjectMapper objectMapper;
    private final QueueCommandHandler queueCommandHandler;
    private final TxTracking txTracking;

    @Inject
    public RatesDynamoWriter(ObjectMapper objectMapper, QueueCommandHandler queueCommandHandler, TxTracking txTracking) {
        this.objectMapper = objectMapper;
        this.queueCommandHandler = queueCommandHandler;
        this.txTracking = txTracking;
    }

    @Override
    public void onMessagesPolled(PickUpQueue queue, List<QueueMessage> messages) {
        if (messages != null && !messages.isEmpty()) {
            for (QueueMessage message : messages) {
                handleMessage(queue, message);
            }
        }
    }

    private void handleMessage(PickUpQueue queue, QueueMessage message) {
        MetaData metaData = getMetaData(message);
        String command = metaData.getProjections().get(QueueCommand.COMMAND);
        Event startRunEvent = txTracking.logStartRunEvent(metaData, queue.toString(), command);

        try {
            QueueCommand queueCommand = objectMapper.readValue(command, QueueCommand.class);
            queueCommand.visit(queueCommandHandler);

            txTracking.logSuccessCloseDynamoWorkflow(metaData);
            txTracking.logDynamoSuccessCloseRun(metaData, startRunEvent, command);

            queue.ack(message.getReceiptHandle());
        } catch (IOException e) {
            log.error("Unable to read the message: " + message, e);
            txTracking.logFailCloseDynamoWorkflow(metaData);
            txTracking.logDynamoFailCloseRun(metaData, startRunEvent, command, e.getMessage());
        } catch (Exception e) {
            log.error("Unable to handle backpressure message: " + message, e);
            txTracking.logFailCloseDynamoWorkflow(metaData);
            txTracking.logDynamoFailCloseRun(metaData, startRunEvent, command, e.getMessage());
        }
    }

    private MetaData getMetaData(QueueMessage message) {
        try {
            return objectMapper.readValue(message.getBody(), MetaData.class);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
