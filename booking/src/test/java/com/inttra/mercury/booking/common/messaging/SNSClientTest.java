package com.inttra.mercury.booking.common.messaging;

import com.amazonaws.SdkClientException;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.model.PublishRequest;
import com.inttra.mercury.booking.common.AWSUtil;
import com.inttra.mercury.booking.externalwrapper.exception.UnrecoverableAWSException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class SNSClientTest {

    private AmazonSNS mockAmazonSNS;
    private SNSClient snsClient;

    @BeforeEach
    public void setUp() {
        mockAmazonSNS = mock(AmazonSNS.class);
        snsClient = new SNSClient(mockAmazonSNS);
    }

    @Test
    public void testSendMessageSuccess() {
        String target = "arn:aws:sns:region:account-id:topic";
        String content = "Test message";

        snsClient.sendMessage(target, content);

        ArgumentCaptor<PublishRequest> captor = ArgumentCaptor.forClass(PublishRequest.class);
        verify(mockAmazonSNS, times(1)).publish(captor.capture());

        PublishRequest capturedRequest = captor.getValue();
        assertEquals(target, capturedRequest.getTopicArn());
        assertEquals(content, capturedRequest.getMessage());
    }

    @Test
    public void testSendMessageRetryableException() {
        String target = "arn:aws:sns:region:account-id:topic";
        String content = "Test message";

        SdkClientException retryableException = new SdkClientException("Retryable error");
        when(mockAmazonSNS.publish(any(PublishRequest.class))).thenThrow(retryableException);
        try (MockedStatic<AWSUtil> mockedAWSUtil = mockStatic(AWSUtil.class)) {
            mockedAWSUtil.when(() -> AWSUtil.isRetryable(any())).thenReturn(true);

            SdkClientException thrown = assertThrows(SdkClientException.class, () -> snsClient.sendMessage(target, content));
            assertEquals("Retryable error", thrown.getMessage());
            
        }
        
    }

    @Test
    public void testSendMessageUnrecoverableException() {
        String target = "arn:aws:sns:region:account-id:topic";
        String content = "Test message";

        SdkClientException unrecoverableException = new SdkClientException("Unrecoverable error");
        when(mockAmazonSNS.publish(any(PublishRequest.class))).thenThrow(unrecoverableException);
        try (MockedStatic<AWSUtil> mockedAWSUtil = mockStatic(AWSUtil.class)) {
            mockedAWSUtil.when(() -> AWSUtil.isRetryable(any())).thenReturn(false);

            UnrecoverableAWSException thrown = assertThrows(UnrecoverableAWSException.class, () -> snsClient.sendMessage(target, content));
            assertTrue(thrown.getMessage().contains("Sending failed to"));
            assertEquals(unrecoverableException, thrown.getCause());

        }
    }
}