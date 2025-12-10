package com.inttra.mercury.oceanschedules.util.sns;

import com.amazonaws.AmazonServiceException;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.model.PublishRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class SNSClientTest {
    @Mock
    private AmazonSNS amazonSNS;

    private SNSClient snsClient;

    @BeforeEach
    public void setUp() {
        snsClient = new SNSClient(amazonSNS);
    }

    /**
     * Test null target
     */
    @Test
    public void sendMessageWithNullTarget() {
        assertThrows(IllegalArgumentException.class, () -> {
            snsClient.sendMessage(null, "some data");
        });
    }

    /**
     * Test empty content
     */
    @Test
    public void sendMessageWithEmptyContent() {
        assertThrows(IllegalArgumentException.class, () -> {
            snsClient.sendMessage("target", "");
        });
    }

    /**
     * Test valid submission with no retries
     */
    @Test
    public void sendMessageNoRetries() {
        when(amazonSNS.publish(any(PublishRequest.class))).thenReturn(null);

        snsClient.sendMessage("target", "some content");
    }

    /**
     * Test valid submission with One retries
     */
    @Test
    public void sendMessageOneRetry() {
        AmazonServiceException exception = new AmazonServiceException("mocked error");
        exception.setStatusCode(429);
        
        when(amazonSNS.publish(any(PublishRequest.class)))
                .thenThrow(exception)
                .thenReturn(null);

        snsClient.sendMessage("target", "some content");
    }

    /**
     * Test valid submission with two retries
     */
    @Test
    public void sendMessageThreeRetry() {
        AmazonServiceException exception1 = new AmazonServiceException("mocked error - 1");
        exception1.setStatusCode(429);
        AmazonServiceException exception2 = new AmazonServiceException("mocked error - 2");
        exception2.setStatusCode(429);
        
        when(amazonSNS.publish(any(PublishRequest.class)))
                .thenThrow(exception1)
                .thenThrow(exception2)
                .thenReturn(null);

        snsClient.sendMessage("target", "some content");
    }

    /**
     * Test failed submission with all failed retries
     */
    @Test
    public void sendMessageFail() {
        AmazonServiceException exception1 = new AmazonServiceException("mocked error - 1");
        exception1.setStatusCode(429);
        AmazonServiceException exception2 = new AmazonServiceException("mocked error - 2");
        exception2.setStatusCode(429);
        AmazonServiceException exception3 = new AmazonServiceException("mocked error - 3");
        exception3.setStatusCode(429);
        
        when(amazonSNS.publish(any(PublishRequest.class)))
                .thenThrow(exception1)
                .thenThrow(exception2)
                .thenThrow(exception3)
                .thenReturn(null);

        assertThrows(RuntimeException.class, () -> {
            snsClient.sendMessage("target", "some content");
        });
    }

}