package com.inttra.mercury.booking.common.messaging;

import com.inttra.mercury.cloudsdk.messaging.api.MessagingClient;
import com.inttra.mercury.cloudsdk.messaging.api.QueueMessage;
import com.inttra.mercury.cloudsdk.messaging.model.ReceiveMessageOptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for SQSClient (cloud-sdk migration).
 * Validates sendMessage, deleteMessage, receiveMessage using MessagingClient<String>.
 */
@ExtendWith(MockitoExtension.class)
public class SQSClientTest {

    @Mock
    private MessagingClient<String> mockMessagingClient;

    private SQSClient sqsClient;

    @BeforeEach
    public void setUp() {
        sqsClient = new SQSClient(mockMessagingClient);
    }

    // ========================================
    // sendMessage tests
    // ========================================

    @Nested
    @DisplayName("sendMessage")
    class SendMessageTests {

        @Test
        @DisplayName("should send message successfully")
        public void sendMessage_success() {
            String target = "https://sqs.us-east-1.amazonaws.com/123456789/test-queue";
            String content = "Test message body";

            sqsClient.sendMessage(target, content);

            verify(mockMessagingClient, times(1)).sendMessage(target, content);
        }

        @Test
        @DisplayName("should propagate exception wrapped in RuntimeException when send fails")
        public void sendMessage_exceptionWrappedInRuntimeException() {
            String target = "https://sqs.us-east-1.amazonaws.com/123456789/test-queue";
            String content = "Test message body";

            doThrow(new RuntimeException("SQS unavailable"))
                    .when(mockMessagingClient).sendMessage(target, content);

            assertThatThrownBy(() -> sqsClient.sendMessage(target, content))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Sending failed to")
                    .hasMessageContaining(target)
                    .hasCauseInstanceOf(RuntimeException.class);
        }

        @Test
        @DisplayName("should wrap checked exception cause in RuntimeException")
        public void sendMessage_wrapsException() {
            String target = "https://sqs.us-east-1.amazonaws.com/123456789/queue";
            String content = "content";

            RuntimeException cause = new RuntimeException("network error");
            doThrow(cause).when(mockMessagingClient).sendMessage(target, content);

            assertThatThrownBy(() -> sqsClient.sendMessage(target, content))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Sending failed to " + target)
                    .hasCause(cause);
        }

        @Test
        @DisplayName("should send empty content successfully")
        public void sendMessage_emptyContent() {
            String target = "https://sqs.us-east-1.amazonaws.com/123456789/queue";
            sqsClient.sendMessage(target, "");

            verify(mockMessagingClient).sendMessage(target, "");
        }

        @Test
        @DisplayName("should send null content successfully")
        public void sendMessage_nullContent() {
            String target = "https://sqs.us-east-1.amazonaws.com/123456789/queue";
            sqsClient.sendMessage(target, null);

            verify(mockMessagingClient).sendMessage(target, null);
        }
    }

    // ========================================
    // deleteMessage tests
    // ========================================

    @Nested
    @DisplayName("deleteMessage")
    class DeleteMessageTests {

        @Test
        @DisplayName("should delete message successfully")
        public void deleteMessage_success() {
            String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789/test-queue";
            String receiptHandle = "receipt-handle-123";

            sqsClient.deleteMessage(queueUrl, receiptHandle);

            verify(mockMessagingClient, times(1)).deleteMessage(queueUrl, receiptHandle);
        }

        @Test
        @DisplayName("should propagate exception when delete fails")
        public void deleteMessage_exception() {
            String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789/test-queue";
            String receiptHandle = "receipt-handle-123";

            RuntimeException deleteException = new RuntimeException("Delete failed");
            doThrow(deleteException).when(mockMessagingClient).deleteMessage(queueUrl, receiptHandle);

            assertThatThrownBy(() -> sqsClient.deleteMessage(queueUrl, receiptHandle))
                    .isInstanceOf(RuntimeException.class)
                    .isSameAs(deleteException);
        }
    }

    // ========================================
    // receiveMessage tests
    // ========================================

    @Nested
    @DisplayName("receiveMessage")
    class ReceiveMessageTests {

        @Test
        @DisplayName("should receive messages successfully")
        @SuppressWarnings("unchecked")
        public void receiveMessage_success() {
            String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789/test-queue";
            int maxMessages = 10;
            int waitTimeSeconds = 20;

            QueueMessage<String> msg1 = mock(QueueMessage.class);
            when(msg1.getMessageId()).thenReturn("msg-1");

            QueueMessage<String> msg2 = mock(QueueMessage.class);
            when(msg2.getMessageId()).thenReturn("msg-2");

            List<QueueMessage<String>> expectedMessages = Arrays.asList(msg1, msg2);
            when(mockMessagingClient.receiveMessages(any(ReceiveMessageOptions.class)))
                    .thenReturn(expectedMessages);

            List<QueueMessage<String>> result = sqsClient.receiveMessage(queueUrl, maxMessages, waitTimeSeconds);

            assertThat(result).hasSize(2);
            assertThat(result.get(0).getMessageId()).isEqualTo("msg-1");
            assertThat(result.get(1).getMessageId()).isEqualTo("msg-2");

            ArgumentCaptor<ReceiveMessageOptions> optionsCaptor = ArgumentCaptor.forClass(ReceiveMessageOptions.class);
            verify(mockMessagingClient).receiveMessages(optionsCaptor.capture());

            ReceiveMessageOptions capturedOptions = optionsCaptor.getValue();
            assertThat(capturedOptions.getQueueUrl()).isEqualTo(queueUrl);
            assertThat(capturedOptions.getMaxMessages()).isEqualTo(maxMessages);
            assertThat(capturedOptions.getWaitTimeSeconds()).isEqualTo(waitTimeSeconds);
        }

        @Test
        @DisplayName("should return empty list when no messages available")
        public void receiveMessage_noMessages() {
            String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789/test-queue";

            when(mockMessagingClient.receiveMessages(any(ReceiveMessageOptions.class)))
                    .thenReturn(Collections.emptyList());

            List<QueueMessage<String>> result = sqsClient.receiveMessage(queueUrl, 10, 20);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("should propagate exception when receive fails")
        public void receiveMessage_exception() {
            String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789/test-queue";

            RuntimeException receiveException = new RuntimeException("SQS receive failed");
            when(mockMessagingClient.receiveMessages(any(ReceiveMessageOptions.class)))
                    .thenThrow(receiveException);

            assertThatThrownBy(() -> sqsClient.receiveMessage(queueUrl, 10, 20))
                    .isInstanceOf(RuntimeException.class)
                    .isSameAs(receiveException);
        }

        @Test
        @DisplayName("should pass correct options for single message request")
        public void receiveMessage_singleMessageOptions() {
            String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789/test-queue";

            when(mockMessagingClient.receiveMessages(any(ReceiveMessageOptions.class)))
                    .thenReturn(Collections.emptyList());

            sqsClient.receiveMessage(queueUrl, 1, 0);

            ArgumentCaptor<ReceiveMessageOptions> captor = ArgumentCaptor.forClass(ReceiveMessageOptions.class);
            verify(mockMessagingClient).receiveMessages(captor.capture());

            ReceiveMessageOptions options = captor.getValue();
            assertThat(options.getMaxMessages()).isEqualTo(1);
            assertThat(options.getWaitTimeSeconds()).isEqualTo(0);
        }
    }
}
