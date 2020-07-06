package com.inttra.mercury.reportbridge.common.messaging;

import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.model.DeleteMessageRequest;
import com.amazonaws.services.sqs.model.ReceiveMessageRequest;
import com.amazonaws.services.sqs.model.ReceiveMessageResult;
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

    public void deleteMessage(String queueUrl, String messageReceiptHandle) {
        amazonSQS.deleteMessage(new DeleteMessageRequest(queueUrl, messageReceiptHandle));
    }

    public ReceiveMessageResult receiveMessage(ReceiveMessageRequest receiveMessageRequest) {
        ReceiveMessageRequest request = receiveMessageRequest.withMessageAttributeNames(FAILED_ATTEMPTS);
        return amazonSQS.receiveMessage(request);
    }

}
