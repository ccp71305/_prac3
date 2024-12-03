package com.inttra.mercury.visibility.common.logging;

import com.inttra.mercury.messaging.logging.EventGenerator;
import com.inttra.mercury.messaging.logging.EventLogger;
import com.inttra.mercury.messaging.logging.EventPublisher;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.util.RandomGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class EventLogHandlerTest {

    EventLogHandler eventLogHandler;

    @Mock
    EventLogger eventLogger;

    @Mock
    RandomGenerator randomGenerator;

    @Test
    void logEvent() {
        eventLogHandler = new EventLogHandler(eventLogger, randomGenerator, null);
        doReturn("123").when(randomGenerator).randomUUID();
        doNothing().when(eventLogger).logCloseRunEvent(any(), any(), any(), any(), any(), any(), anyBoolean(), any(), any());
        eventLogHandler.logEvent(new MetaData.Builder(
                "workflowId",
                "parentWorkflowId",
                "rootWorkflowId",
                "bucket",
                "fileName",
                "component",
                null).build(),"someMessage", "test" , true, new HashMap<>(),null);
        verify(randomGenerator, times(2)).randomUUID();
        verify(eventLogger).logCloseRunEvent(any(), any(), any(), any(), any(), any(), anyBoolean(), any(), any());
    }
}