package com.inttra.mercury.common.messaging;

import com.amazonaws.SdkClientException;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.model.DeleteMessageRequest;
import com.amazonaws.services.sqs.model.SendMessageRequest;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Singleton
public class SQSClient implements MessageSender {

    private static final String STRING_DATA_TYPE = "String";
    private final AmazonSQS amazonSQS;

    @Inject
    public SQSClient(@Named("amazonSQSForSender") AmazonSQS amazonSQS) {
        this.amazonSQS = amazonSQS;
    }

    @Override
    public void sendMessage(String target, String content) {
        try {
            SendMessageRequest messageRequest = new SendMessageRequest();
            messageRequest.setQueueUrl(target);
            messageRequest.setMessageBody(content);
            sendMessage(target, messageRequest);
        } catch (SdkClientException ex) {
            throw new RecoverableException(ex);
        }
    }

    public void sendMessage(String target, String content, int delay) {
        try {
            SendMessageRequest messageRequest = new SendMessageRequest();
            messageRequest.setQueueUrl(target);
            messageRequest.setMessageBody(content);
            messageRequest.setDelaySeconds(delay);
            sendMessage(target, messageRequest);
        } catch (SdkClientException ex) {
            throw new RecoverableException(ex);
        }
    }

    private void sendMessage(String target, SendMessageRequest messageRequest) {
        amazonSQS.sendMessage(messageRequest);
    }

    public void deleteMessage(String queueUrl, String messageReceiptHandle) {
        amazonSQS.deleteMessage(new DeleteMessageRequest(queueUrl, messageReceiptHandle));
    }
}
