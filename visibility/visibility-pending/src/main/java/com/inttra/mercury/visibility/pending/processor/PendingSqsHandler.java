package com.inttra.mercury.visibility.pending.processor;

import com.amazonaws.services.sqs.model.Message;
import com.google.inject.Inject;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.visibility.common.config.SQSConfig;
import com.inttra.mercury.visibility.common.config.ThreadPoolConfig;
import com.inttra.mercury.visibility.common.processor.sqs.SqsMessageHandler;
import lombok.extern.slf4j.Slf4j;

import java.util.function.Consumer;

@Slf4j
public class PendingSqsHandler extends SqsMessageHandler {

    @Inject
    public PendingSqsHandler(SQSClient sqsClient,
                             SQSConfig sqsConfig,
                             ThreadPoolConfig threadPoolConfig,
                             Consumer<Message> task) {
        super(sqsClient, sqsConfig, threadPoolConfig, task);
    }

    @Override
    protected void taskFinallyHandler(Message sqsMessage) {
        // DO nothing. SQS Message deletion is managed by the task itself
    }

}
