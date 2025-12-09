package com.inttra.mercury.oceanschedules.process.common.messaging;

import com.amazonaws.AmazonClientException;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.model.PublishRequest;
import com.amazonaws.services.sns.model.PublishResult;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class SNSClientTest {

    @Mock
    private AmazonSNS amazonSNS;

    private SNSClient snsClient;

    @Before
    public void setUp() {
        snsClient = new SNSClient(amazonSNS);
    }

    @Test
    public void testSendMessage_Success() {
        // Arrange
        String topicArn = "arn:aws:sns:us-east-1:123456789012:test-topic";
        String messageContent = "{\"orderId\":\"12345\",\"status\":\"COMPLETED\"}";
        PublishResult publishResult = new PublishResult().withMessageId("msg-123");
        
        when(amazonSNS.publish(any(PublishRequest.class))).thenReturn(publishResult);

        // Act
        snsClient.sendMessage(topicArn, messageContent);

        // Assert
        verify(amazonSNS, times(1)).publish(any(PublishRequest.class));
    }

    @Test
    public void testSendMessage_VerifyPublishRequestParameters() {
        // Arrange
        String topicArn = "arn:aws:sns:us-east-1:123456789012:test-topic";
        String messageContent = "{\"data\":\"test\"}";
        ArgumentCaptor<PublishRequest> requestCaptor = ArgumentCaptor.forClass(PublishRequest.class);
        
        when(amazonSNS.publish(any(PublishRequest.class))).thenReturn(new PublishResult());

        // Act
        snsClient.sendMessage(topicArn, messageContent);

        // Assert
        verify(amazonSNS).publish(requestCaptor.capture());
        PublishRequest capturedRequest = requestCaptor.getValue();
        
        assertNotNull(capturedRequest);
        assertEquals(topicArn, capturedRequest.getTopicArn());
        assertEquals(messageContent, capturedRequest.getMessage());
    }

    @Test
    public void testSendMessage_WithEmptyMessage() {
        // Arrange
        String topicArn = "arn:aws:sns:us-east-1:123456789012:test-topic";
        String messageContent = "";
        ArgumentCaptor<PublishRequest> requestCaptor = ArgumentCaptor.forClass(PublishRequest.class);
        
        when(amazonSNS.publish(any(PublishRequest.class))).thenReturn(new PublishResult());

        // Act
        snsClient.sendMessage(topicArn, messageContent);

        // Assert
        verify(amazonSNS).publish(requestCaptor.capture());
        assertEquals("", requestCaptor.getValue().getMessage());
    }

    @Test
    public void testSendMessage_WithNullMessage() {
        // Arrange
        String topicArn = "arn:aws:sns:us-east-1:123456789012:test-topic";
        String messageContent = null;
        ArgumentCaptor<PublishRequest> requestCaptor = ArgumentCaptor.forClass(PublishRequest.class);
        
        when(amazonSNS.publish(any(PublishRequest.class))).thenReturn(new PublishResult());

        // Act
        snsClient.sendMessage(topicArn, messageContent);

        // Assert
        verify(amazonSNS).publish(requestCaptor.capture());
        assertNull(requestCaptor.getValue().getMessage());
    }

    @Test
    public void testSendMessage_WithNullTopicArn() {
        // Arrange
        String topicArn = null;
        String messageContent = "{\"data\":\"test\"}";
        ArgumentCaptor<PublishRequest> requestCaptor = ArgumentCaptor.forClass(PublishRequest.class);
        
        when(amazonSNS.publish(any(PublishRequest.class))).thenReturn(new PublishResult());

        // Act
        snsClient.sendMessage(topicArn, messageContent);

        // Assert
        verify(amazonSNS).publish(requestCaptor.capture());
        assertNull(requestCaptor.getValue().getTopicArn());
    }

    @Test
    public void testSendMessage_WithLargeMessage() {
        // Arrange
        String topicArn = "arn:aws:sns:us-east-1:123456789012:test-topic";
        StringBuilder largeMessage = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            largeMessage.append("Large message content ");
        }
        String messageContent = largeMessage.toString();
        
        when(amazonSNS.publish(any(PublishRequest.class))).thenReturn(new PublishResult());

        // Act
        snsClient.sendMessage(topicArn, messageContent);

        // Assert
        verify(amazonSNS, times(1)).publish(any(PublishRequest.class));
    }

    @Test
    public void testSendMessage_WithSpecialCharacters() {
        // Arrange
        String topicArn = "arn:aws:sns:us-east-1:123456789012:test-topic";
        String messageContent = "{\"message\":\"Test with special chars: <>&\\\"'\"}";
        ArgumentCaptor<PublishRequest> requestCaptor = ArgumentCaptor.forClass(PublishRequest.class);
        
        when(amazonSNS.publish(any(PublishRequest.class))).thenReturn(new PublishResult());

        // Act
        snsClient.sendMessage(topicArn, messageContent);

        // Assert
        verify(amazonSNS).publish(requestCaptor.capture());
        assertEquals(messageContent, requestCaptor.getValue().getMessage());
    }

    @Test(expected = AmazonClientException.class)
    public void testSendMessage_ThrowsAmazonClientException() {
        // Arrange
        String topicArn = "arn:aws:sns:us-east-1:123456789012:test-topic";
        String messageContent = "{\"data\":\"test\"}";
        
        when(amazonSNS.publish(any(PublishRequest.class)))
            .thenThrow(new AmazonClientException("AWS service error"));

        // Act
        snsClient.sendMessage(topicArn, messageContent);

        // Assert - exception expected
    }

    @Test(expected = RuntimeException.class)
    public void testSendMessage_ThrowsRuntimeException() {
        // Arrange
        String topicArn = "arn:aws:sns:us-east-1:123456789012:test-topic";
        String messageContent = "{\"data\":\"test\"}";
        
        when(amazonSNS.publish(any(PublishRequest.class)))
            .thenThrow(new RuntimeException("Unexpected error"));

        // Act
        snsClient.sendMessage(topicArn, messageContent);

        // Assert - exception expected
    }

    @Test
    public void testSendMessage_MultipleCalls() {
        // Arrange
        String topicArn = "arn:aws:sns:us-east-1:123456789012:test-topic";
        String message1 = "{\"id\":1}";
        String message2 = "{\"id\":2}";
        String message3 = "{\"id\":3}";
        
        when(amazonSNS.publish(any(PublishRequest.class))).thenReturn(new PublishResult());

        // Act
        snsClient.sendMessage(topicArn, message1);
        snsClient.sendMessage(topicArn, message2);
        snsClient.sendMessage(topicArn, message3);

        // Assert
        verify(amazonSNS, times(3)).publish(any(PublishRequest.class));
    }

    @Test
    public void testSendMessage_DifferentTopicArns() {
        // Arrange
        String topicArn1 = "arn:aws:sns:us-east-1:123456789012:topic-1";
        String topicArn2 = "arn:aws:sns:us-west-2:123456789012:topic-2";
        String messageContent = "{\"data\":\"test\"}";
        ArgumentCaptor<PublishRequest> requestCaptor = ArgumentCaptor.forClass(PublishRequest.class);
        
        when(amazonSNS.publish(any(PublishRequest.class))).thenReturn(new PublishResult());

        // Act
        snsClient.sendMessage(topicArn1, messageContent);
        snsClient.sendMessage(topicArn2, messageContent);

        // Assert
        verify(amazonSNS, times(2)).publish(requestCaptor.capture());
        assertEquals(topicArn1, requestCaptor.getAllValues().get(0).getTopicArn());
        assertEquals(topicArn2, requestCaptor.getAllValues().get(1).getTopicArn());
    }

    @Test
    public void testImplementsMessageSenderInterface() {
        // Assert
        assertTrue(snsClient instanceof MessageSender);
    }

    @Test
    public void testConstructor_WithAmazonSNS() {
        // Arrange
        AmazonSNS mockSNS = mock(AmazonSNS.class);

        // Act
        SNSClient client = new SNSClient(mockSNS);

        // Assert
        assertNotNull(client);
    }

    @Test
    public void testSendMessage_WithJsonArrayMessage() {
        // Arrange
        String topicArn = "arn:aws:sns:us-east-1:123456789012:test-topic";
        String messageContent = "[{\"id\":1},{\"id\":2},{\"id\":3}]";
        ArgumentCaptor<PublishRequest> requestCaptor = ArgumentCaptor.forClass(PublishRequest.class);
        
        when(amazonSNS.publish(any(PublishRequest.class))).thenReturn(new PublishResult());

        // Act
        snsClient.sendMessage(topicArn, messageContent);

        // Assert
        verify(amazonSNS).publish(requestCaptor.capture());
        assertEquals(messageContent, requestCaptor.getValue().getMessage());
    }

    @Test
    public void testSendMessage_WithUnicodeCharacters() {
        // Arrange
        String topicArn = "arn:aws:sns:us-east-1:123456789012:test-topic";
        String messageContent = "{\"message\":\"Test with unicode: 你好世界 🚀\"}";
        ArgumentCaptor<PublishRequest> requestCaptor = ArgumentCaptor.forClass(PublishRequest.class);
        
        when(amazonSNS.publish(any(PublishRequest.class))).thenReturn(new PublishResult());

        // Act
        snsClient.sendMessage(topicArn, messageContent);

        // Assert
        verify(amazonSNS).publish(requestCaptor.capture());
        assertEquals(messageContent, requestCaptor.getValue().getMessage());
    }

    @Test
    public void testSendMessage_VerifyNoOtherInteractions() {
        // Arrange
        String topicArn = "arn:aws:sns:us-east-1:123456789012:test-topic";
        String messageContent = "{\"data\":\"test\"}";
        
        when(amazonSNS.publish(any(PublishRequest.class))).thenReturn(new PublishResult());

        // Act
        snsClient.sendMessage(topicArn, messageContent);

        // Assert
        verify(amazonSNS, times(1)).publish(any(PublishRequest.class));
        verifyNoMoreInteractions(amazonSNS);
    }
}
