package com.inttra.mercury.visibility.common.processor;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class StatusEventProcessorManagedHandlerTest {
    @Mock
    StatusEventProcessor statusEventProcessor;

    @Test
    public void start() throws Exception {
        StatusEventProcessorManagedHandler statusEventProcessorManagedHandler = new StatusEventProcessorManagedHandler(statusEventProcessor);
        statusEventProcessorManagedHandler.start();
        try {
            Thread.sleep(100);
        } catch(Exception e) {
            //do nothing
        }
        verify(statusEventProcessor, times(1)).start();
        statusEventProcessorManagedHandler.stop();
    }

    @Test
    public void stop() throws Exception {
        StatusEventProcessorManagedHandler statusEventProcessorManagedHandler = new StatusEventProcessorManagedHandler(statusEventProcessor);
        statusEventProcessorManagedHandler.start();
        try {
            Thread.sleep(100);
        } catch(Exception e) {
            //do nothing
        }
        statusEventProcessorManagedHandler.stop();
        verify(statusEventProcessor, times(1)).start();
        verify(statusEventProcessor, times(1)).stop();
    }
}