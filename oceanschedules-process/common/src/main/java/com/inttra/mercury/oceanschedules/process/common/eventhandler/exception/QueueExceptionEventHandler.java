package com.inttra.mercury.oceanschedules.process.common.eventhandler.exception;

import com.amazonaws.services.sqs.model.Message;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.EventHandlerConfig;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;

/**
 * Event handler for the Oceanschedules process. This handler will control logging and messaging to exception event queues.
 *
 */
@Singleton
public class QueueExceptionEventHandler implements ExceptionEventHandler<ExceptionEvent> {

    private static final String EMPTY_STRING = "";
    private final SQSClient sqsClient;
    private final String errorQueueUrl;

    @Inject
    public QueueExceptionEventHandler(EventHandlerConfig config, SQSClient sqsClient) {
        this.sqsClient = sqsClient;
        errorQueueUrl = config.getErrorQueueUrl();
    }

    @Override
    public void handle(ExceptionEvent exceptionEvent) {
        writeToExceptionQueue(mapExceptionEvent(exceptionEvent));
    }

    private void writeToExceptionQueue(String eventContent) {
        sqsClient.sendMessage(errorQueueUrl, eventContent);
    }

    private String mapExceptionEvent(ExceptionEvent exceptionEvent) {
        Message message = exceptionEvent.getMessage();
        if (message != null) {
            return message.toString();
        }
        return EMPTY_STRING;
    }
}
