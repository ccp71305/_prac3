package com.inttra.mercury.common.task;

import com.amazonaws.services.sqs.model.Message;
import com.codahale.metrics.annotation.Metered;
import com.inttra.mercury.common.messaging.SQSClient;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public abstract class AbstractTask implements Task {

    private static final String MESSAGES_PROCESSED = "messages-processed";

    private SQSClient sqs;
    private String queueUrl;

    public AbstractTask(SQSClient sqsClient) {
        this.sqs = sqsClient;
    }

    public abstract void process(Message message, String queueUrl);

    @Metered(name = MESSAGES_PROCESSED)
    @Override
    public void execute(Message message, String queueUrl) {

        long startTime = System.currentTimeMillis();
        try {
            log.info("Received message with Id :{}", message.getMessageId());
            this.queueUrl = queueUrl;
            process(message, queueUrl);
            deleteMessage(message);
            log.info("Processed message with Id :{} in {}ms", message.getMessageId(), System.currentTimeMillis() - startTime);
        } catch (Exception ex) {
            log.warn("Message is not processed; Message will reappear ", ex);
        }
    }

    private void deleteMessage(Message message) {
        String messageReceiptHandle = message.getReceiptHandle();
        sqs.deleteMessage(queueUrl, messageReceiptHandle);
    }
}
