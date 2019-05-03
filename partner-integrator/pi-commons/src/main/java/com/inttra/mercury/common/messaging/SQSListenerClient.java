package com.inttra.mercury.common.messaging;

import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.model.ReceiveMessageRequest;
import com.amazonaws.services.sqs.model.ReceiveMessageResult;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Singleton
public class SQSListenerClient {

    private final AmazonSQS amazonSQS;

    @Inject
    public SQSListenerClient(@Named("amazonSQSForListener") AmazonSQS amazonSQS) {
        this.amazonSQS = amazonSQS;
    }

    public ReceiveMessageResult receiveMessage(ReceiveMessageRequest receiveMessageRequest) {
        //ReceiveMessageRequest request = receiveMessageRequest.withMessageAttributeNames(FAILED_ATTEMPTS);
        return amazonSQS.receiveMessage(receiveMessageRequest);
    }
}
