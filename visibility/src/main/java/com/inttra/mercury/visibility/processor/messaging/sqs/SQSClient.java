package com.inttra.mercury.visibility.processor.messaging.sqs;

import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.model.DeleteMessageRequest;
import com.amazonaws.services.sqs.model.MessageAttributeValue;
import com.amazonaws.services.sqs.model.ReceiveMessageRequest;
import com.amazonaws.services.sqs.model.ReceiveMessageResult;
import com.amazonaws.services.sqs.model.SendMessageRequest;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Singleton
public class SQSClient {

    private static final String FAILED_ATTEMPTS = "failedAttempts";
    private static final String STRING_DATA_TYPE = "String";
    private final AmazonSQS amazonSQS;

    @Inject
    public SQSClient(AmazonSQS amazonSQS) {
        this.amazonSQS = amazonSQS;
    }

    public void sendMessage(String target, String content) {
        SendMessageRequest messageRequest = new SendMessageRequest();
        messageRequest.setQueueUrl(target);
        messageRequest.setMessageBody(content);
        sendMessage(messageRequest);
    }

    public void sendMessage(String target, String content, int delay) {
        SendMessageRequest messageRequest = new SendMessageRequest();
        messageRequest.setQueueUrl(target);
        messageRequest.setMessageBody(content);
        messageRequest.setDelaySeconds(delay);
        sendMessage(messageRequest);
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
        sendMessage(messageRequest);
    }

    private void sendMessage(SendMessageRequest messageRequest) {
        amazonSQS.sendMessage(messageRequest);
    }

    public void deleteMessage(String queueUrl, String messageReceiptHandle) {
        log.debug("Deleting {} from SQS {}", messageReceiptHandle, queueUrl);
        amazonSQS.deleteMessage(new DeleteMessageRequest(queueUrl, messageReceiptHandle));
    }

    public ReceiveMessageResult receiveMessage(ReceiveMessageRequest receiveMessageRequest) {
        ReceiveMessageRequest request = receiveMessageRequest.withMessageAttributeNames(FAILED_ATTEMPTS);
        return amazonSQS.receiveMessage(request);
    }

}
