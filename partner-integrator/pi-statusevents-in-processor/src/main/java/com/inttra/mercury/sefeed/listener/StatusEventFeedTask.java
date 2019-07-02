package com.inttra.mercury.sefeed.listener;

import com.amazonaws.services.sqs.model.Message;
import com.google.inject.Inject;
import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.messaging.SQSClient;
import com.inttra.mercury.common.task.AbstractTask;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class StatusEventFeedTask extends AbstractTask {
    private StatusEventFeedProcessor task;

    @Inject
    public StatusEventFeedTask(final SQSClient sqsClient,
                               StatusEventFeedProcessor task) {
        super(sqsClient);
        this.task = task;
    }

    @Override
    public void process(final Message message,
                        final String pickupQueueUrl) {
        log.debug("Message -> " + message.getBody());
        try {
            task.processMessage(message.getBody(), null);
        } catch (EException ex) {
            log.error("Error processing SE message", ex);
            throw new RuntimeException(ex);
        }
    }
}
