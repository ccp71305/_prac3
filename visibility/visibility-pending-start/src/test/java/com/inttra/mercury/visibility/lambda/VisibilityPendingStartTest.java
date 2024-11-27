package com.inttra.mercury.visibility.lambda;

import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.events.ScheduledEvent;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.model.SendMessageResult;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class VisibilityPendingStartTest {
    @Mock
    private AmazonSQS sqsClient;

    @Mock
    private LambdaLogger logger;

    private VisibilityPendingStart visibilityPendingStart;

    @BeforeEach
    public void setup() {
        visibilityPendingStart = new VisibilityPendingStart(sqsClient, "sqs");
    }

    @Test
    public void successfulSending() {
        doReturn(new SendMessageResult()).when(sqsClient).sendMessage(anyString(), anyString());
        visibilityPendingStart.handleRequest(new ScheduledEvent());
        verify(sqsClient, times(2560)).sendMessage(anyString(), anyString());
    }
}