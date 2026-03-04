package com.inttra.mercury.webbl.common.messaging;

import com.inttra.mercury.cloudsdk.notification.api.NotificationService;
import com.inttra.mercury.webbl.externalwrapper.exception.UnrecoverableAWSException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class SNSClientTest {

    @Test
    void testSendMessageSuccess() {
        NotificationService mockNotificationService = mock(NotificationService.class);
        SNSClient snsClient = new SNSClient(mockNotificationService);

        String target = "arn:aws:sns:us-east-1:123456789012:MyTopic";
        String content = "Test message";

        snsClient.sendMessage(target, content);

        verify(mockNotificationService).publish(target, content);
    }

    @Test
    void testSendMessageFailure() {
        NotificationService mockNotificationService = mock(NotificationService.class);
        SNSClient snsClient = new SNSClient(mockNotificationService);

        String target = "arn:aws:sns:us-east-1:123456789012:MyTopic";
        String content = "Test message";

        doThrow(new RuntimeException("SNS error")).when(mockNotificationService).publish(target, content);

        assertThatThrownBy(() -> snsClient.sendMessage(target, content))
                .isInstanceOf(UnrecoverableAWSException.class)
                .hasMessageContaining("Sending failed to")
                .hasCauseInstanceOf(RuntimeException.class);
    }
}