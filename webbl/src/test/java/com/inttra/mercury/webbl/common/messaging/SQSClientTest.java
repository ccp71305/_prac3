package com.inttra.mercury.webbl.common.messaging;


import com.inttra.mercury.cloudsdk.messaging.api.MessagingClient;
import com.inttra.mercury.cloudsdk.messaging.api.QueueMessage;
import com.inttra.mercury.cloudsdk.messaging.model.ReceiveMessageOptions;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SQSClientTest {

    @SuppressWarnings("unchecked")
    private final MessagingClient<String> mockMessagingClient = mock(MessagingClient.class);
    private final SQSClient sqsClient = new SQSClient(mockMessagingClient);

    @Test
    void testSendMessageSuccess() {
        String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789012/MyQueue";
        String messageBody = "Test message";

        sqsClient.sendMessage(queueUrl, messageBody);

        verify(mockMessagingClient).sendMessage(eq(queueUrl), eq(messageBody));
    }

    @Test
    void testSendMessageFailure() {
        String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789012/MyQueue";
        doThrow(new RuntimeException("Send failed")).when(mockMessagingClient).sendMessage(anyString(), anyString());

        assertThatThrownBy(() -> sqsClient.sendMessage(queueUrl, "msg"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Sending failed to");
    }

    @Test
    void testDeleteMessage() {
        String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789012/MyQueue";
        String receiptHandle = "receipt-handle-123";

        sqsClient.deleteMessage(queueUrl, receiptHandle);

        verify(mockMessagingClient).deleteMessage(eq(queueUrl), eq(receiptHandle));
    }

    @Test
    @SuppressWarnings("unchecked")
    void testReceiveMessage() {
        String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789012/MyQueue";
        QueueMessage<String> mockMsg = mock(QueueMessage.class);
        when(mockMessagingClient.receiveMessages(any(ReceiveMessageOptions.class))).thenReturn(List.of(mockMsg));

        List<QueueMessage<String>> result = sqsClient.receiveMessage(queueUrl, 10, 5);

        assertThat(result).hasSize(1);
        verify(mockMessagingClient).receiveMessages(any(ReceiveMessageOptions.class));
    }
}