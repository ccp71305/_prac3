package com.inttra.mercury.oceanschedules.process.common.eventhandler.exception;

import com.amazonaws.services.sqs.model.Message;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.EventHandlerConfig;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 *
 *
 */
@RunWith(MockitoJUnitRunner.class)
public class QueueExceptionEventHandlerTest {

    @Mock
    private SQSClient sqsClient;

    public QueueExceptionEventHandlerTest() {
    }

    /**
     * Test of handle method, of class QueueExceptionEventHandler.
     * null exceptionEvent
     */
    @Test
    public void testHandleNullExceptionEvent() {
        System.out.println("testHandleNullExceptionEvent");
        ExceptionEvent exceptionEvent = null;
        EventHandlerConfig config = new EventHandlerConfig();
        config.setErrorQueueUrl("test-queue-url");
        QueueExceptionEventHandler instance = new QueueExceptionEventHandler(config, sqsClient);

        instance.handle(exceptionEvent);
        verify(sqsClient, times(1)).sendMessage(anyString(), eq(QueueExceptionEventHandler.NO_MESSAGE_CONTENT));
    }

    /**
     * Test of handle method, of class QueueExceptionEventHandler.
     * valid exceptionEvent
     */
    @Test
    public void testHandleValidExceptionEvent() {
        System.out.println("testHandleValidExceptionEvent");
        Message message = new Message();
        String errorMessage = message.toString();
        ExceptionEvent exceptionEvent = new ExceptionEvent(message, "Something happened");
        EventHandlerConfig config = new EventHandlerConfig();
        config.setErrorQueueUrl("test-queue-url");
        QueueExceptionEventHandler instance = new QueueExceptionEventHandler(config, sqsClient);

        instance.handle(exceptionEvent);
        verify(sqsClient, times(1)).sendMessage(anyString(), eq(errorMessage));
    }


    /**
     * Test of handle method, of class QueueExceptionEventHandler.
     * empty exception event
     */
    @Test
    public void testMapExceptionEventEmpty() {
        System.out.println("testMapExceptionEventEmpty");
        ExceptionEvent exceptionEvent = new ExceptionEvent(null, null);
        EventHandlerConfig config = new EventHandlerConfig();
        config.setErrorQueueUrl("test-queue-url");
        QueueExceptionEventHandler instance = new QueueExceptionEventHandler(config, sqsClient);
        instance.handle(exceptionEvent);
        verify(sqsClient, times(1)).sendMessage(anyString(), eq(QueueExceptionEventHandler.NO_MESSAGE_CONTENT));
    }

}
