package com.inttra.mercury.visibility.common.processor;

import mockit.Mocked;
import mockit.Verifications;
import org.junit.Before;
import org.junit.Test;

public class StatusEventProcessorManagedHandlerTest {
    @Mocked
    StatusEventProcessor statusEventProcessor;

    StatusEventProcessorManagedHandler statusEventProcessorManagedHandler;

    @Before
    public void setup() {
        statusEventProcessorManagedHandler = new StatusEventProcessorManagedHandler(statusEventProcessor);
    }

    @Test
    public void testStartProcess() throws Exception {
        statusEventProcessorManagedHandler.start();
        new Verifications() {{
            statusEventProcessor.start(); times = 1;
        }};
        statusEventProcessorManagedHandler.stop();
    }

    @Test
    public void testStopProcess() throws Exception {
        statusEventProcessorManagedHandler.start();
        statusEventProcessorManagedHandler.stop();
        new Verifications() {{
            statusEventProcessor.stop(); times = 1;
        }};
    }
}