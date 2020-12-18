package com.inttra.mercury.messaging.sqs;

import com.amazonaws.services.sqs.model.ReceiveMessageRequest;
import com.amazonaws.services.sqs.model.ReceiveMessageResult;

public interface SQSReader {
    public static String READER_NAME = "amazonSQSReader";
    public ReceiveMessageResult receiveMessage(ReceiveMessageRequest receiveRequest);
}
