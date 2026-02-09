package com.inttra.mercury.booking.bridge;

import com.inttra.mercury.booking.bridge.common.event.EventGenerator;
import com.inttra.mercury.booking.bridge.common.event.EventLogger;
import com.inttra.mercury.booking.bridge.common.messaging.SNSClient;
import com.inttra.mercury.booking.bridge.common.messaging.SQSClient;
import com.inttra.mercury.cloudsdk.messaging.api.QueueMessage;
import com.inttra.mercury.booking.bridge.config.BookingBridgeConfig;
import com.inttra.mercury.booking.bridge.dao.XlogDetailDao;
import com.inttra.mercury.booking.bridge.inbound.BookingBridgeProcessorTask;
import com.inttra.mercury.booking.bridge.inbound.service.BookingBridgeService;
import com.inttra.mercury.booking.bridge.model.XlogDetail;
import com.inttra.mercury.booking.bridge.mq.MQConfig;
import com.inttra.mercury.booking.bridge.mq.MQService;
import com.inttra.mercury.booking.bridge.networkservices.NetworkServiceClient;
import com.inttra.mercury.booking.bridge.networkservices.messageRegister.MessageRegisterService;
import com.inttra.mercury.booking.bridge.util.Json;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.cloudsdk.notification.workflow.Event;
import com.inttra.mercury.cloudsdk.notification.workflow.MetaData;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 *
 */
@Slf4j
public class BookingBridgeProcessorTaskTest {
    private static BookingBridgeService bookingBridgeService;
    private static BookingBridgeProcessorTask processor;
    private static BookingBridgeConfig bookingBridgeConfig;
    private static EventLogger eventLogger;
    private static SQSClient sqsClient;
    private static NetworkServiceClient networkServiceClient;
    private static XlogDetailDao xlogDetailDao;
    private static MQService mqService;
    private static SNSClient snsClient;
    private static MessageRegisterService messageRegisterService;
    private static BookingBridgeService bookingBridgeServiceSpy;
    private static ServiceDefinition serviceDefinition;
    private static MessageRegisterService messageRegisterServiceSpy;
    static MQConfig mqConfig;

    @BeforeAll
    public static void setup() {
        bookingBridgeConfig = mock(BookingBridgeConfig.class);
        eventLogger = mock(EventLogger.class);
        sqsClient = mock(SQSClient.class);
        networkServiceClient = mock(NetworkServiceClient.class);
        xlogDetailDao = mock(XlogDetailDao.class);
        mqService = mock(MQService.class);
        snsClient =  mock(SNSClient.class);
        serviceDefinition = mock(ServiceDefinition.class);
        messageRegisterService = new MessageRegisterService(serviceDefinition,networkServiceClient);
        messageRegisterServiceSpy = spy(messageRegisterService);
        bookingBridgeService = new BookingBridgeService(xlogDetailDao,eventLogger,bookingBridgeConfig,messageRegisterServiceSpy,mqService);
        bookingBridgeServiceSpy = spy(bookingBridgeService);
        mqConfig = mock(MQConfig.class);
        processor = new BookingBridgeProcessorTask(bookingBridgeServiceSpy,eventLogger,bookingBridgeConfig,sqsClient);
    }

    @BeforeEach
    //this is so that method invocation counts are correct. otherwise it will accumulate
    public void reset() {
        Mockito.reset(bookingBridgeServiceSpy);
        Mockito.reset(eventLogger);
        Mockito.reset(messageRegisterServiceSpy);
        Mockito.reset(xlogDetailDao);
    }

    @Test
    public void testValidRequest() throws Exception {
        //Given
        MetaData metaData = new MetaData.Builder("wf1",
                "pwf1","rwf1","testbucket","testfile",
                "booking-inbond", LocalDateTime.now()).build();
        metaData.getProjections().put(MetaData.Projection.XLOG_ID,"12345");

        //When
        @SuppressWarnings("unchecked")
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getPayload()).thenReturn(Json.toJsonString(metaData));

        Map<String,String> respC = new HashMap<>();
        respC.put("response","CREATED");
        when(networkServiceClient.post(any(),any(),any())).thenReturn(respC);

        Map<String,String> respU = new HashMap<>();
        respU.put("response","UPDATED");
        when(networkServiceClient.put(any(),any(),any())).thenReturn(respU);

        when(xlogDetailDao.findByXlogId(any())).thenReturn(Collections.emptyList());
        doReturn(null).when(xlogDetailDao).save(any(XlogDetail.class));

        doNothing().when(mqService).sendToQueue(any());
        doNothing().when(mqService).commit();

        doNothing().when(snsClient).sendMessage(any(), any());
        when(bookingBridgeConfig.getMqConfig()).thenReturn(mqConfig);
        when(mqConfig.getQueueName()).thenReturn("MIS.PICKUP.I");

        @SuppressWarnings("unchecked")
        Consumer<QueueMessage<String>> successCallback = mock(Consumer.class);
        Future<?> f = processor.process(Collections.singletonList(message), successCallback);
        //Then
        try {
            f.get();
            verify(xlogDetailDao).save(any(XlogDetail.class));
            ArgumentCaptor<Map<String, String>> tokens = ArgumentCaptor.forClass(Map.class);
            verify(eventLogger).logCloseRunEvent(any(), eq(Event.SubType.CLOSE_WORKFLOW),
                    any(), any(), eq(true), tokens.capture());
            verify(messageRegisterServiceSpy).releaseLock(any());
            verify(successCallback).accept(eq(message));
            assertTrue(tokens.getValue().containsKey(EventGenerator.TOKEN_ROUTING_STATUS));
            assertTrue(tokens.getValue().get(EventGenerator.TOKEN_ROUTING_STATUS).equals("ROUTED"));
            assertTrue(tokens.getValue().containsKey(EventGenerator.TOKEN_IGNORED));
            assertTrue(tokens.getValue().get(EventGenerator.TOKEN_IGNORED).equals("false"));
        } catch (Exception e) {
            e.printStackTrace();
            fail();
        }
    }

    @Test
    public void testXlogExistsInXlogDetail() throws Exception {
        //Given
        MetaData metaData = new MetaData.Builder("wf1",
                "pwf1","rwf1","testbucket","testfile",
                "booking-inbond", LocalDateTime.now()).build();
        metaData.getProjections().put(MetaData.Projection.XLOG_ID,"12345");

        //When
        @SuppressWarnings("unchecked")
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getPayload()).thenReturn(Json.toJsonString(metaData));

        Map<String,String> respC = new HashMap<>();
        respC.put("response","CREATED");
        when(networkServiceClient.post(any(),any(),any())).thenReturn(respC);

        Map<String,String> respU = new HashMap<>();
        respU.put("response","UPDATED");
        when(networkServiceClient.put(any(),any(),any())).thenReturn(respU);

        Date now = new Date();
        when(xlogDetailDao.findByXlogId(any())).
                thenReturn(Arrays.asList(new XlogDetail("12345", now, now)));

        doNothing().when(snsClient).sendMessage(any(), any());

        Consumer<QueueMessage<String>> successCallback = mock(Consumer.class);
        Future<?> f = processor.process(Collections.singletonList(message), successCallback);
        //Then
        try {
            f.get();
            verify(xlogDetailDao,never()).save(any(XlogDetail.class));
            verify(xlogDetailDao).findByXlogId(any());
            ArgumentCaptor<Map<String, String>> tokens = ArgumentCaptor.forClass(Map.class);
            verify(eventLogger).logCloseRunEvent(any(), eq(Event.SubType.CLOSE_WORKFLOW),
                    any(), any(), eq(true), tokens.capture());
            verify(messageRegisterServiceSpy).releaseLock(eq("BRIDGE_12345"));
            verify(successCallback).accept(eq(message));
            assertTrue(tokens.getValue().containsKey(EventGenerator.TOKEN_ROUTING_STATUS));
            assertTrue(tokens.getValue().get(EventGenerator.TOKEN_ROUTING_STATUS).equals("IGNORED"));
            assertTrue(tokens.getValue().containsKey(EventGenerator.TOKEN_IGNORED));
            assertTrue(tokens.getValue().get(EventGenerator.TOKEN_IGNORED).equals("true"));

        } catch (Exception e) {
            e.printStackTrace();
            fail();
        }
    }


    @Test
    public void testXlogLocked() throws Exception {
        //Given
        MetaData metaData = new MetaData.Builder("wf1",
                "pwf1","rwf1","testbucket","testfile",
                "booking-inbond", LocalDateTime.now()).build();
        metaData.getProjections().put(MetaData.Projection.XLOG_ID,"12345");

        //When
        @SuppressWarnings("unchecked")
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getPayload()).thenReturn(Json.toJsonString(metaData));

        Map<String,String> respC = new HashMap<>();
        respC.put("response","DUPLICATE");
        when(networkServiceClient.post(any(),any(),any())).thenReturn(respC);

        doNothing().when(snsClient).sendMessage(any(), any());

        @SuppressWarnings("unchecked")
        Consumer<QueueMessage<String>> successCallback = mock(Consumer.class);
        Future<?> f = processor.process(Collections.singletonList(message), successCallback);
        //Then
        try {
            f.get();
            verify(xlogDetailDao,never()).findByXlogId(any());
            @SuppressWarnings("unchecked")
            ArgumentCaptor<Map<String, String>> tokens = ArgumentCaptor.forClass(Map.class);
            verify(eventLogger).logCloseRunEvent(any(), eq(Event.SubType.CLOSE_WORKFLOW),
                    any(), any(), eq(true), tokens.capture());
            verify(messageRegisterServiceSpy,never()).releaseLock(any());
            verify(successCallback).accept(eq(message));
            assertTrue(tokens.getValue().containsKey(EventGenerator.TOKEN_ROUTING_STATUS));
            assertTrue(tokens.getValue().get(EventGenerator.TOKEN_ROUTING_STATUS).equals("IGNORED"));
            assertTrue(tokens.getValue().containsKey(EventGenerator.TOKEN_IGNORED));
            assertTrue(tokens.getValue().get(EventGenerator.TOKEN_IGNORED).equals("true"));

        } catch (Exception e) {
            e.printStackTrace();
            fail();
        }
    }

    @Test
    void exceptionHandlerShouldMoveMessageToDLQ() throws InterruptedException, ExecutionException {
        MetaData metaData = new MetaData.Builder("wf1",
                "pwf1","rwf1","testbucket","testfile",
                "booking-inbond", LocalDateTime.now()).build();
        metaData.getProjections().put(MetaData.Projection.XLOG_ID,"12345");

        //When
        @SuppressWarnings("unchecked")
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getPayload()).thenReturn(Json.toJsonString(metaData));
        when(message.getMessageId()).thenReturn("123");

        Map<String,String> respC = new HashMap<>();
        respC.put("response","CREATED");
        when(networkServiceClient.post(any(),any(),any())).thenReturn(respC);

        Map<String,String> respU = new HashMap<>();
        respU.put("response","UPDATED");
        when(networkServiceClient.put(any(),any(),any())).thenReturn(respU);

        when(xlogDetailDao.findByXlogId(any()))
                .thenThrow(new RuntimeException("Simulated failure"));


        String dlqUrl = "test-queue_dlq";
        when(bookingBridgeConfig.getInQueueUrl()).thenReturn("test-queue");
        doNothing().when(sqsClient).sendMessage(eq(dlqUrl), eq("Test message body"));
        @SuppressWarnings("unchecked")
        Consumer<QueueMessage<String>> successCallback = mock(Consumer.class);
        try {
            Future<?> f = processor.process(Collections.singletonList(message), successCallback);
            f.get();
        }catch (Exception e) {
            e.printStackTrace();
            fail();
        }
    }

    @Test
    void exceptionHandlerShouldLogErrorWhenDLQFails() {
        MetaData metaData = new MetaData.Builder("wf1",
                "pwf1","rwf1","testbucket","testfile",
                "booking-inbond", LocalDateTime.now()).build();
        metaData.getProjections().put(MetaData.Projection.XLOG_ID,"12345");

        //When
        @SuppressWarnings("unchecked")
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getPayload()).thenReturn(Json.toJsonString(metaData));
        when(message.getMessageId()).thenReturn("123");

        Map<String,String> respC = new HashMap<>();
        respC.put("response","CREATED");
        when(networkServiceClient.post(any(),any(),any())).thenReturn(respC);

        Map<String,String> respU = new HashMap<>();
        respU.put("response","UPDATED");
        when(networkServiceClient.put(any(),any(),any())).thenReturn(respU);

        when(xlogDetailDao.findByXlogId(any()))
                .thenThrow(new RuntimeException("Simulated failure"));


        String dlqUrl = "test-queue_dlq";
        when(bookingBridgeConfig.getInQueueUrl()).thenReturn("test-queue");
        doThrow(new RuntimeException()).when(sqsClient).sendMessage(eq(dlqUrl), any());
        Consumer<QueueMessage<String>> successCallback = mock(Consumer.class);
        try {
            Future<?> f = processor.process(Collections.singletonList(message), successCallback);
            f.get();
            verify(sqsClient, times(1)).sendMessage(eq(dlqUrl), any());
        }catch (Exception e) {
            e.printStackTrace();
            fail();
        }
    }
    

}
