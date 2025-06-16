package com.inttra.mercury.booking.cargoscreen.processor;

import com.inttra.mercury.booking.cargoscreen.processor.sqs.SqsMessageHandler;
import com.inttra.mercury.booking.cargoscreen.processor.sqs.SqsMessageHandlerManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;

class SqsMessageHandlerManagerTest {

    @Mock
    SqsMessageHandler sqsMessageHandler;

    SqsMessageHandlerManager sqsMessageHandlerManager;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.initMocks(this);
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