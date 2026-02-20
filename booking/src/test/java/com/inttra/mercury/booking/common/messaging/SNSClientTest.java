package com.inttra.mercury.booking.common.messaging;

import com.inttra.mercury.booking.externalwrapper.exception.UnrecoverableAWSException;
import com.inttra.mercury.cloudsdk.notification.api.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

/**
 * Unit tests for SNSClient (cloud-sdk migration).
 * Validates sendMessage using NotificationService.
 */
@ExtendWith(MockitoExtension.class)
public class SNSClientTest {

    @Mock
    private NotificationService mockNotificationService;

    private SNSClient snsClient;

    @BeforeEach
    public void setUp() {
        snsClient = new SNSClient(mockNotificationService);
    }

    @Nested
    @DisplayName("sendMessage")
    class SendMessageTests {

        @Test
        @DisplayName("should publish message successfully")
        public void sendMessage_success() {
            String target = "arn:aws:sns:us-east-1:123456789:booking-topic";
            String content = "Test notification message";

            snsClient.sendMessage(target, content);

            verify(mockNotificationService, times(1)).publish(target, content);
        }

        @Test
        @DisplayName("should throw UnrecoverableAWSException when publish fails")
        public void sendMessage_throwsUnrecoverableAWSException() {
            String target = "arn:aws:sns:us-east-1:123456789:booking-topic";
            String content = "Test notification message";

            RuntimeException cause = new RuntimeException("SNS unavailable");
            doThrow(cause).when(mockNotificationService).publish(target, content);

            assertThatThrownBy(() -> snsClient.sendMessage(target, content))
                    .isInstanceOf(UnrecoverableAWSException.class)
                    .hasMessageContaining("Sending failed to")
                    .hasMessageContaining(target)
                    .hasCause(cause);
        }

        @Test
        @DisplayName("should include exception message in UnrecoverableAWSException")
        public void sendMessage_exceptionMessageIncluded() {
            String target = "arn:aws:sns:us-east-1:123456789:topic";
            String content = "content";

            RuntimeException cause = new RuntimeException("Connection timeout");
            doThrow(cause).when(mockNotificationService).publish(target, content);

            assertThatThrownBy(() -> snsClient.sendMessage(target, content))
                    .isInstanceOf(UnrecoverableAWSException.class)
                    .hasMessageContaining("Connection timeout");
        }

        @Test
        @DisplayName("should publish empty content successfully")
        public void sendMessage_emptyContent() {
            String target = "arn:aws:sns:us-east-1:123456789:topic";
            snsClient.sendMessage(target, "");

            verify(mockNotificationService).publish(target, "");
        }

        @Test
        @DisplayName("should publish null content successfully")
        public void sendMessage_nullContent() {
            String target = "arn:aws:sns:us-east-1:123456789:topic";
            snsClient.sendMessage(target, null);

            verify(mockNotificationService).publish(target, null);
        }

        @Test
        @DisplayName("should handle different exception types")
        public void sendMessage_handlesIllegalStateException() {
            String target = "arn:aws:sns:us-east-1:123456789:topic";
            String content = "content";

            IllegalStateException cause = new IllegalStateException("Bad state");
            doThrow(cause).when(mockNotificationService).publish(target, content);

            assertThatThrownBy(() -> snsClient.sendMessage(target, content))
                    .isInstanceOf(UnrecoverableAWSException.class)
                    .hasCause(cause);
        }
    }
}