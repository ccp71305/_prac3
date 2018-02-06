package com.inttra.mercury.oceanschedules.process.commons.messaging;

import com.amazonaws.SdkClientException;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.model.DeleteMessageRequest;
import com.amazonaws.services.sqs.model.MessageAttributeValue;
import com.amazonaws.services.sqs.model.ReceiveMessageRequest;
import com.amazonaws.services.sqs.model.ReceiveMessageResult;
import com.amazonaws.services.sqs.model.SendMessageRequest;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.commons.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.oceanschedules.process.commons.externalwrapper.exception.UnrecoverableAWSException;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

import static com.amazonaws.retry.RetryUtils.isClockSkewError;
import static com.amazonaws.retry.RetryUtils.isRetryableServiceException;
import static com.amazonaws.retry.RetryUtils.isThrottlingException;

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
    @ExternalCall(maxAttempts = 3, retryableException = {SdkClientException.class})
    public void sendMessage(String target, String content) {
        SendMessageRequest messageRequest = new SendMessageRequest();
        messageRequest.setQueueUrl(target);
        messageRequest.setMessageBody(content);
        sendMessage(target, messageRequest);
    }

    @ExternalCall(maxAttempts = 3, retryableException = {SdkClientException.class})
    public void sendMessage(String target, String content, int delay) {
        SendMessageRequest messageRequest = new SendMessageRequest();
        messageRequest.setQueueUrl(target);
        messageRequest.setMessageBody(content);
        messageRequest.setDelaySeconds(delay);
        sendMessage(target, messageRequest);
    }

    @ExternalCall(maxAttempts = 3, retryableException = {SdkClientException.class})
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
            if (!isRetryable(e)) {
                throw new RuntimeException(String.format("Sending failed to %s: %s", target, e.getMessage()), e);
            }

            throw e;
        }
    }

    @ExternalCall(maxAttempts = 3, isRecoverable = false)
    public void deleteMessage(String queueUrl, String messageReceiptHandle) {
        amazonSQS.deleteMessage(new DeleteMessageRequest(queueUrl, messageReceiptHandle));
    }

    @ExternalCall(maxAttempts = 3, isRecoverable = false)
    public ReceiveMessageResult receiveMessage(ReceiveMessageRequest receiveMessageRequest) {
        ReceiveMessageRequest request = receiveMessageRequest.withMessageAttributeNames(FAILED_ATTEMPTS);
        return amazonSQS.receiveMessage(request);
    }

    private boolean isRetryable(SdkClientException ex) {
        return isRetryableServiceException(ex) ||
                isThrottlingException(ex) ||
                isClockSkewError(ex) ||
                IOException.class.isInstance(ex.getCause());
    }
}
