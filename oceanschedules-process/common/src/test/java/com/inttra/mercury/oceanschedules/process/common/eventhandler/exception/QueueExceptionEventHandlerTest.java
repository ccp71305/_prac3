package com.inttra.mercury.oceanschedules.process.common.eventhandler.exception;

import com.amazonaws.services.sqs.model.Message;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.EventHandlerConfig;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import mockit.Mocked;
import mockit.Verifications;
import org.junit.Test;

/**
 *
 *
 */
public class QueueExceptionEventHandlerTest {

    public QueueExceptionEventHandlerTest() {
    }

    /**
     * Test of handle method, of class QueueExceptionEventHandler.
     * null exceptionEvent
     *
     * @param sqsClient mock object
     */
    @Test
    public void testHandleNullExceptionEvent(@Mocked SQSClient sqsClient) {
        System.out.println("testHandleNullExceptionEvent");
        ExceptionEvent exceptionEvent = null;
        QueueExceptionEventHandler instance = new QueueExceptionEventHandler(new EventHandlerConfig(), sqsClient);

        instance.handle(exceptionEvent);
        new Verifications() {
            {
                sqsClient.sendMessage(anyString, QueueExceptionEventHandler.NO_MESSAGE_CONTENT);
                times = 1;
            }
        };

    }

    /**
     * Test of handle method, of class QueueExceptionEventHandler.
     * valid exceptionEvent
     *
     * @param sqsClient mock object
     */
    @Test
    public void testHandleValidExceptionEvent(@Mocked SQSClient sqsClient) {
        System.out.println("testHandleValidExceptionEvent");
        Message message = new Message();
        String errorMessage = message.toString();
        ExceptionEvent exceptionEvent = new ExceptionEvent(message, "Something happened");
        QueueExceptionEventHandler instance = new QueueExceptionEventHandler(new EventHandlerConfig(), sqsClient);

        instance.handle(exceptionEvent);
        new Verifications() {
            {
                sqsClient.sendMessage(anyString, errorMessage);
                times = 1;
            }
        };
    }


    /**
     * Test of handle method, of class QueueExceptionEventHandler.
     * empty exception event
     *
     * @param sqsClient mock object
     */
    @Test
    public void testMapExceptionEventEmpty(@Mocked SQSClient sqsClient) {
        System.out.println("testMapExceptionEventEmpty");
        ExceptionEvent exceptionEvent = new ExceptionEvent(null, null);
        QueueExceptionEventHandler instance = new QueueExceptionEventHandler(new EventHandlerConfig(), sqsClient);
        instance.handle(exceptionEvent);
        new Verifications() {
            {
                sqsClient.sendMessage(anyString, QueueExceptionEventHandler.NO_MESSAGE_CONTENT);
                times = 1;
            }
        };
    }

}
