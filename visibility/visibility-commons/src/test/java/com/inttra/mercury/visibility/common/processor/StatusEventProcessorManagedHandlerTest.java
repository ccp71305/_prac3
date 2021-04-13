package com.inttra.mercury.visibility.common.processor;

import mockit.Mocked;
import mockit.Verifications;
import org.junit.Test;

public class StatusEventProcessorManagedHandlerTest {
    @Mocked
    StatusEventProcessor statusEventProcessor;


    @Test
    public void start() throws Exception {
        StatusEventProcessorManagedHandler statusEventProcessorManagedHandler = new StatusEventProcessorManagedHandler(statusEventProcessor);
        statusEventProcessorManagedHandler.start();
        try {
            Thread.sleep(10);
        } catch(Exception e) {
            //do nothing
        }
        new Verifications() {{
            statusEventProcessor.start(); times = 1;
        }};
        statusEventProcessorManagedHandler.stop();
    }

    @Test
    public void stop() throws Exception {
        StatusEventProcessorManagedHandler statusEventProcessorManagedHandler = new StatusEventProcessorManagedHandler(statusEventProcessor);
        statusEventProcessorManagedHandler.start();
        try {
            Thread.sleep(10);
        } catch(Exception e) {
            //do nothing
        }
        statusEventProcessorManagedHandler.stop();
        new Verifications() {{
            statusEventProcessor.start(); times = 1;
            statusEventProcessor.stop(); times = 1;
        }};

    }
}