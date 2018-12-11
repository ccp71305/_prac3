package com.inttra.mercury.cfast.batch.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.appianway.AppianWayConstants;
import com.inttra.atlantida.appianway.MetaData;
import com.inttra.atlantida.appianway.event.Event;
import com.inttra.atlantida.queue.PickUpQueue;
import com.inttra.atlantida.queue.QueueMessage;
import com.inttra.atlantida.queue.QueueMessagesHandler;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

@Slf4j
@Singleton
public class CfastBatchDynamoWriter implements QueueMessagesHandler {
    private final QueueCommandHandler queueCommandHandler;
    private final ObjectMapper objectMapper;
    private final TxTracker txTracker;

    @Inject
    public CfastBatchDynamoWriter(QueueCommandHandler queueCommandHandler,
                                  ObjectMapper objectMapper, TxTracker txTracker) {
        this.queueCommandHandler = queueCommandHandler;
        this.objectMapper = objectMapper;
        this.txTracker = txTracker;
    }

    @Override
    public void onMessagesPolled(PickUpQueue sourceQueue, List<QueueMessage> messages) {
        if (messages != null && !messages.isEmpty()) {
            for (QueueMessage message : messages) {
                handleMessage(sourceQueue, message);
            }
        }
    }

    private void handleMessage(PickUpQueue sourceQueue, QueueMessage message) {
        MetaData metaData = getMetaData(message);
        String command = metaData.getProjections().get(AppianWayConstants.Projection.COMMAND);
        Event startRunEvent = txTracker.logStartRunEvent(metaData, sourceQueue.toString(), command);
        try {
            QueueCommand queueCommand = objectMapper.readValue(command, QueueCommand.class);
            queueCommand.visit(queueCommandHandler);

            txTracker.logSuccessCloseDynamoWorkflow(metaData);
            txTracker.logDynamoSuccessCloseRun(metaData, startRunEvent, command);

            sourceQueue.ack(message.getReceiptHandle());
        } catch (Exception e) {
            log.error("Unable to handle backpressure message: " + message, e);
            txTracker.logFailCloseDynamoWorkflow(metaData);
            txTracker.logDynamoFailCloseRun(metaData, startRunEvent, command, e.getMessage());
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
