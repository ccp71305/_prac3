package com.inttra.mercury.oceanschedules.process.common.messaging;

import com.amazonaws.SdkClientException;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.model.DeleteMessageRequest;
import com.amazonaws.services.sqs.model.Message;
import com.amazonaws.services.sqs.model.MessageAttributeValue;
import com.amazonaws.services.sqs.model.QueueAttributeName;
import com.amazonaws.services.sqs.model.ReceiveMessageRequest;
import com.amazonaws.services.sqs.model.ReceiveMessageResult;
import com.amazonaws.services.sqs.model.SendMessageRequest;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.AWSUtil;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;

@Slf4j
@Singleton
public class SQSClient implements MessageSender {

    private static final String FAILED_ATTEMPTS = "failedAttempts";
    private static final String STRING_DATA_TYPE = "String";
    private final AmazonSQS amazonSQS;

    @Inject
    public SQSClient(AmazonSQS amazonSQS) {
        this.amazonSQS = amazonSQS;
    }

    @Override
    public void sendMessage(String target, String content) {
        SendMessageRequest messageRequest = new SendMessageRequest();
        messageRequest.setQueueUrl(target);
        messageRequest.setMessageBody(content);
        sendMessage(target, messageRequest);
    }

    public void sendMessage(String target, String content, int delay) {
        SendMessageRequest messageRequest = new SendMessageRequest();
        messageRequest.setQueueUrl(target);
        messageRequest.setMessageBody(content);
        messageRequest.setDelaySeconds(delay);
        sendMessage(target, messageRequest);
    }

    public void sendMessage(String target, String content, int delay, int failedAttempts) {
        SendMessageRequest messageRequest = new SendMessageRequest();
        messageRequest.setQueueUrl(target);
        messageRequest.setMessageBody(content);
        messageRequest.setDelaySeconds(delay);

        MessageAttributeValue attribute = new MessageAttributeValue()
                .withDataType(STRING_DATA_TYPE)
                .withStringValue(String.valueOf(failedAttempts));

        messageRequest.addMessageAttributesEntry(FAILED_ATTEMPTS, attribute);
        sendMessage(target, messageRequest);
    }

    private void sendMessage(String target, SendMessageRequest messageRequest) {
        try {
            amazonSQS.sendMessage(messageRequest);
        } catch (SdkClientException e) {
            if (!AWSUtil.isRetryable(e)) {
                throw new RuntimeException(String.format("Sending failed to %s: %s", target, e.getMessage()), e);
            }

            throw e;
        }
    }

    public void deleteMessage(String queueUrl, String messageReceiptHandle) {
        log.debug("Deleting {} from SQS {}", messageReceiptHandle, queueUrl);
        amazonSQS.deleteMessage(new DeleteMessageRequest(queueUrl, messageReceiptHandle));
    }

    public ReceiveMessageResult receiveMessage(ReceiveMessageRequest receiveMessageRequest) {
        ReceiveMessageRequest request = receiveMessageRequest.withMessageAttributeNames(FAILED_ATTEMPTS);
        return amazonSQS.receiveMessage(request);
    }

    public List<Message> receiveMessage(String target, int maxMessages, int waitInSeconds) {
        ReceiveMessageRequest request = new ReceiveMessageRequest()
                .withQueueUrl(target)
                .withMaxNumberOfMessages(maxMessages)
                .withWaitTimeSeconds(waitInSeconds)
                .withMessageAttributeNames(FAILED_ATTEMPTS)
                .withAttributeNames(QueueAttributeName.All);
        ReceiveMessageResult receiveMessageResult = amazonSQS.receiveMessage(request);
        return (receiveMessageResult == null || receiveMessageResult.getMessages() == null)
                ? Collections.emptyList()
                : receiveMessageResult.getMessages();
    }

}
