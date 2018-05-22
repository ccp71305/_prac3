package com.inttra.mercury.oceanschedules.process.common.eventhandler.exception;

import com.amazonaws.services.sqs.model.Message;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.EventHandlerConfig;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import junit.framework.Assert;
import mockit.Deencapsulation;
import mockit.Expectations;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 *
 *
 */
@RunWith(JMockit.class)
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

        new Expectations() {
            {
                sqsClient.sendMessage(anyString, anyString);
                times = 1;
            }
        };

        instance.handle(exceptionEvent);
    }

    /**
     * Test of handle method, of class QueueExceptionEventHandler.
     * valid exceptionEvent
     *
     * @param sqsClient mock object
     * @param message mock object
     */
    @Test
    public void testHandleValidExceptionEvent(@Mocked SQSClient sqsClient, @Mocked Message message) {
        System.out.println("testHandleValidExceptionEvent");
        ExceptionEvent exceptionEvent = new ExceptionEvent(message, "Something happened");
        QueueExceptionEventHandler instance = new QueueExceptionEventHandler(new EventHandlerConfig(), sqsClient);

        new Expectations() {
            {
                sqsClient.sendMessage(anyString, anyString);
                times = 1;
            }
        };

        instance.handle(exceptionEvent);
    }

    /**
     * Test of handle method, of class QueueExceptionEventHandler.
     * null exception event
     *
     * @param sqsClient mock object
     */
    @Test
    public void testMapExceptionEventNull(@Mocked SQSClient sqsClient) {
        System.out.println("testMapExceptionEventNull");
        ExceptionEvent exceptionEvent = null;
        QueueExceptionEventHandler instance = new QueueExceptionEventHandler(new EventHandlerConfig(), sqsClient);
        String messageString = Deencapsulation.invoke(instance, "mapExceptionEvent", new Class<?>[]{ExceptionEvent.class}, exceptionEvent);
        Assert.assertEquals(QueueExceptionEventHandler.NO_MESSAGE_CONTENT, messageString);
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
        String messageString = Deencapsulation.invoke(instance, "mapExceptionEvent", new Class<?>[]{ExceptionEvent.class}, exceptionEvent);
        Assert.assertEquals(QueueExceptionEventHandler.NO_MESSAGE_CONTENT, messageString);
    }

    /**
     * Test of handle method, of class QueueExceptionEventHandler.
     * null exception event
     *
     * @param sqsClient mock object
     */
    @Test
    public void testMapExceptionEventValid(@Mocked SQSClient sqsClient) {
        System.out.println("testMapExceptionEventNull");
        Message message = new Message();
        ExceptionEvent exceptionEvent = new ExceptionEvent(message, "some exception message");
        QueueExceptionEventHandler instance = new QueueExceptionEventHandler(new EventHandlerConfig(), sqsClient);
        String messageString = Deencapsulation.invoke(instance, "mapExceptionEvent", new Class<?>[]{ExceptionEvent.class}, exceptionEvent);
        Assert.assertEquals("{Attributes: {},MessageAttributes: {}}", messageString);
    }
}
