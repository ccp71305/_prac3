package com.inttra.mercury.webbl.common.messaging;


import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.model.SendMessageRequest;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class SQSClientTest {

    @Test
    void testSendMessageSuccess() {
        AmazonSQS mockAmazonSQS = mock(AmazonSQS.class);
        SQSClient sqsClient = new SQSClient(mockAmazonSQS);

        String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789012/MyQueue";
        String messageBody = "Test message";

        sqsClient.sendMessage(queueUrl, messageBody);

        verify(mockAmazonSQS).sendMessage(argThat((SendMessageRequest request) ->
                request.getQueueUrl().equals(queueUrl) && request.getMessageBody().equals(messageBody)));
    }

}