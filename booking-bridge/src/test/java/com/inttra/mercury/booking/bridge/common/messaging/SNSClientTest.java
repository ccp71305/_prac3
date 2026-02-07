package com.inttra.mercury.booking.bridge.common.messaging;

import com.inttra.mercury.cloudsdk.notification.api.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * Test class for SNSClient using cloud-sdk-api.
 * Migrated from AWS SDK 1.x to cloud-sdk-aws.
 */
public class SNSClientTest {

    private NotificationService mockNotificationService;
    private SNSClient snsClient;

    @BeforeEach
    public void setUp() {
        mockNotificationService = mock(NotificationService.class);
        snsClient = new SNSClient(mockNotificationService);
    }

    @Test
    public void testSendMessage() {
        String target = "arn:aws:sns:region:account-id:topic";
        String content = "Test message";

        // No need to mock since publish is void - just call and verify
        snsClient.sendMessage(target, content);

        verify(mockNotificationService).publish(eq(target), eq(content));
    }

    @Test
    public void testSendMessageException() {
        String target = "arn:aws:sns:region:account-id:topic";
        String content = "Test message";

        RuntimeException exception = new RuntimeException("Service unavailable");
        doThrow(exception).when(mockNotificationService).publish(anyString(), anyString());

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> snsClient.sendMessage(target, content));
        assertEquals("Sending failed to " + target + ": Service unavailable", thrown.getMessage());
        assertEquals(exception, thrown.getCause());
    }
}