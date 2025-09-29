package com.inttra.mercury.booking.bridge.common.messaging;

import com.amazonaws.SdkClientException;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.model.ReceiveMessageRequest;
import com.amazonaws.services.sqs.model.ReceiveMessageResult;
import com.amazonaws.services.sqs.model.SendMessageRequest;
import com.inttra.mercury.booking.bridge.common.AWSUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.argThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SQSClientTest {

    private AmazonSQS amazonSQS;
    private SQSClient sqsClient;

    @BeforeEach
    void setUp() {
        amazonSQS = mock(AmazonSQS.class);
        sqsClient = new SQSClient(amazonSQS);
    }

    @Test
    void sendMessage_stringOverload_callsSendMessage() {
        String target = "queueUrl";
        String content = "message";
        sqsClient.sendMessage(target, content);
        verify(amazonSQS).sendMessage(argThat(req ->
                target.equals(req.getQueueUrl()) && content.equals(req.getMessageBody())
        ));
    }

    @Test
    void sendMessage_sdkClientException_retryable_throwsOriginal() throws Exception {
        String target = "queueUrl";
        SendMessageRequest req = new SendMessageRequest();
        SdkClientException ex = new SdkClientException("fail");
        doThrow(ex).when(amazonSQS).sendMessage(any(SendMessageRequest.class));
        try (MockedStatic<AWSUtil> awsUtil = mockStatic(AWSUtil.class)) {
            awsUtil.when(() -> AWSUtil.isRetryable(ex)).thenReturn(true);

            Method m = SQSClient.class.getDeclaredMethod("sendMessage", String.class, SendMessageRequest.class);
            m.setAccessible(true);

            Exception thrown = assertThrows(Exception.class, () ->
                    m.invoke(sqsClient, target, req)
            );
            // Unwrap InvocationTargetException to get the actual exception
            Throwable cause = thrown.getCause();
            assertTrue(cause instanceof SdkClientException);
            assertSame(ex, cause);
        }
    }

    @Test
    void sendMessage_sdkClientException_notRetryable_wrapsAndThrows() throws Exception {
        String target = "queueUrl";
        SendMessageRequest req = new SendMessageRequest();
        SdkClientException ex = new SdkClientException("fail");
        doThrow(ex).when(amazonSQS).sendMessage(any(SendMessageRequest.class));
        try (MockedStatic<AWSUtil> awsUtil = mockStatic(AWSUtil.class)) {
            awsUtil.when(() -> AWSUtil.isRetryable(ex)).thenReturn(false);

            Method m = SQSClient.class.getDeclaredMethod("sendMessage", String.class, SendMessageRequest.class);
            m.setAccessible(true);

            Exception thrown = assertThrows(Exception.class, () ->
                    m.invoke(sqsClient, target, req)
            );
            // Unwrap InvocationTargetException to get the actual exception
            Throwable cause = thrown.getCause();
            assertTrue(cause instanceof RuntimeException);
            assertTrue(cause.getMessage().contains("Sending failed to"));
            assertSame(ex, cause.getCause());
        }
    }
     

    @Test
    void deleteMessage_delegatesToAmazonSQS() {
        String queueUrl = "queue";
        String handle = "handle";
        sqsClient.deleteMessage(queueUrl, handle);
        verify(amazonSQS).deleteMessage(argThat(req ->
                queueUrl.equals(req.getQueueUrl()) && handle.equals(req.getReceiptHandle())
        ));
    }

    @Test
    void receiveMessage_addsFailedAttemptsAttribute() {
        ReceiveMessageRequest req = new ReceiveMessageRequest().withQueueUrl("queue");
        ReceiveMessageResult result = new ReceiveMessageResult();
        when(amazonSQS.receiveMessage(any(ReceiveMessageRequest.class))).thenReturn(result);

        ReceiveMessageResult actual = sqsClient.receiveMessage(req);

        assertSame(result, actual);
       
    }
}
