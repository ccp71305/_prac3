package com.inttra.mercury.visibility.common.processor.sqs;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SqsMessageHandlerManagerTest {

    @Mock
    SqsMessageHandler sqsMessageHandler;

    SqsMessageHandlerManager sqsMessageHandlerManager;

    @BeforeEach
    public void setUp() {
        sqsMessageHandlerManager = new SqsMessageHandlerManager(sqsMessageHandler);
    }

    @Test
    void start() throws Exception {
        doNothing().when(sqsMessageHandler).start();
        sqsMessageHandlerManager.start();
        sqsMessageHandlerManager.stop();
        Thread.sleep(1000);
        verify(sqsMessageHandler).start();
    }

    @Test
    void stop() throws Exception {
        doNothing().when(sqsMessageHandler).stop();
        sqsMessageHandlerManager.stop();
        verify(sqsMessageHandler).stop();
    }
}