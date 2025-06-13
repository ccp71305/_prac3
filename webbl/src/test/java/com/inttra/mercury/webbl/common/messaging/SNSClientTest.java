package com.inttra.mercury.webbl.common.messaging;

import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.model.PublishRequest;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class SNSClientTest {

    @Test
    void testSendMessageSuccess() {
        AmazonSNS mockAmazonSNS = mock(AmazonSNS.class);
        SNSClient snsClient = new SNSClient(mockAmazonSNS);

        String target = "arn:aws:sns:us-east-1:123456789012:MyTopic";
        String content = "Test message";

        snsClient.sendMessage(target, content);

        verify(mockAmazonSNS).publish(argThat((PublishRequest request) ->
                request.getTopicArn().equals(target) && request.getMessage().equals(content)));
    }

}