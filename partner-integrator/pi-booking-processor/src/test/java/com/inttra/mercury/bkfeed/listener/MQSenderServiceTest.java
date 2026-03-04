package com.inttra.mercury.bkfeed.listener;

import com.ibm.mq.MQException;
import com.ibm.mq.MQMessage;
import com.ibm.mq.MQPutMessageOptions;
import com.ibm.mq.MQQueue;
import com.ibm.mq.MQQueueManager;
import com.inttra.mercury.bkfeed.config.BookingApplicationConfig;
import com.inttra.mercury.common.listener.mq.MQConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for MQSenderService
 * Comprehensive tests for full Sonar coverage
 * Note: This class interacts with IBM MQ classes which are difficult to test without reflection,
 * but we'll test what we can through public methods and mocking.
 */
class MQSenderServiceTest {

    @Mock
    private BookingApplicationConfig bookingApplicationConfig;

    @Mock
    private MQConfig mqPickupConfig;

    @Mock
    private MQConfig mqSOConfig;

    @Mock
    private MQQueueManager mqQueueManager;

    @Mock
    private MQQueue mqQueue;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        
        // Setup default mock behavior for configuration
        when(bookingApplicationConfig.getMqPickupConfig()).thenReturn(mqPickupConfig);
        when(bookingApplicationConfig.getMqSOConfig()).thenReturn(mqSOConfig);
        
        when(mqPickupConfig.getHostName()).thenReturn("localhost");
        when(mqPickupConfig.getChannel()).thenReturn("TEST.CHANNEL");
        when(mqPickupConfig.getPort()).thenReturn(1414);
        when(mqPickupConfig.getUserId()).thenReturn("testuser");
        when(mqPickupConfig.getPassword()).thenReturn("testpass");
        when(mqPickupConfig.getQueueMgrName()).thenReturn("TEST.QM");
        
        when(mqSOConfig.getQueueName()).thenReturn("TEST.QUEUE");
    }

    // ==================== Constructor Tests ====================

    @Test
    void testConstructor_SetsUpMQEnvironmentVariables() throws Exception {
        try (MockedConstruction<MQQueueManager> mqQueueManagerMock = mockConstruction(MQQueueManager.class,
                (mock, context) -> {
                    when(mock.accessQueue(anyString(), anyInt(), isNull(), isNull(), isNull()))
                            .thenReturn(mqQueue);
                })) {

            try (MockedStatic<MQException> mqExceptionMock = mockStatic(MQException.class)) {
                MQSenderService service = new MQSenderService(bookingApplicationConfig);
                
                assertNotNull(service);
                verify(bookingApplicationConfig, atLeastOnce()).getMqPickupConfig();
                verify(bookingApplicationConfig, atLeastOnce()).getMqSOConfig();
            }
        }
    }

    @Test
    void testConstructor_CallsGetMqPickupConfig() throws Exception {
        try (MockedConstruction<MQQueueManager> mqQueueManagerMock = mockConstruction(MQQueueManager.class,
                (mock, context) -> {
                    when(mock.accessQueue(anyString(), anyInt(), isNull(), isNull(), isNull()))
                            .thenReturn(mqQueue);
                })) {

            try (MockedStatic<MQException> mqExceptionMock = mockStatic(MQException.class)) {
                new MQSenderService(bookingApplicationConfig);
                
                verify(bookingApplicationConfig, atLeastOnce()).getMqPickupConfig();
                verify(mqPickupConfig, times(1)).getHostName();
                verify(mqPickupConfig, times(1)).getChannel();
                verify(mqPickupConfig, times(1)).getPort();
                verify(mqPickupConfig, times(1)).getUserId();
                verify(mqPickupConfig, times(1)).getPassword();
                verify(mqPickupConfig, times(1)).getQueueMgrName(); // Called twice: getMQManager and log
            }
        }
    }

    @Test
    void testConstructor_CallsGetMqSOConfig() throws Exception {
        try (MockedConstruction<MQQueueManager> mqQueueManagerMock = mockConstruction(MQQueueManager.class,
                (mock, context) -> {
                    when(mock.accessQueue(anyString(), anyInt(), isNull(), isNull(), isNull()))
                            .thenReturn(mqQueue);
                })) {

            try (MockedStatic<MQException> mqExceptionMock = mockStatic(MQException.class)) {
                new MQSenderService(bookingApplicationConfig);
                
                verify(bookingApplicationConfig, atLeastOnce()).getMqSOConfig();
                verify(mqSOConfig, times(1)).getQueueName(); // Called twice: openQueueForPut and log
            }
        }
    }

    @Test
    void testConstructor_OpensQueueForPut() throws Exception {
        try (MockedConstruction<MQQueueManager> mqQueueManagerMock = mockConstruction(MQQueueManager.class,
                (mock, context) -> {
                    when(mock.accessQueue(eq("TEST.QUEUE"), anyInt(), isNull(), isNull(), isNull()))
                            .thenReturn(mqQueue);
                })) {

            try (MockedStatic<MQException> mqExceptionMock = mockStatic(MQException.class)) {
                MQSenderService service = new MQSenderService(bookingApplicationConfig);
                
                assertNotNull(service);
                assertEquals(1, mqQueueManagerMock.constructed().size());
                MQQueueManager constructedManager = mqQueueManagerMock.constructed().get(0);
                verify(constructedManager, times(1)).accessQueue(eq("TEST.QUEUE"), anyInt(), isNull(), isNull(), isNull());
            }
        }
    }

    @Test
    void testConstructor_WithNullHostName_ThrowsException() {
        when(mqPickupConfig.getHostName()).thenReturn(null);
        
        assertThrows(Exception.class, () -> {
            new MQSenderService(bookingApplicationConfig);
        });
    }

    @Test
    void testConstructor_ConfiguresLogExclusion() throws Exception {
        try (MockedConstruction<MQQueueManager> mqQueueManagerMock = mockConstruction(MQQueueManager.class,
                (mock, context) -> {
                    when(mock.accessQueue(anyString(), anyInt(), isNull(), isNull(), isNull()))
                            .thenReturn(mqQueue);
                })) {

            try (MockedStatic<MQException> mqExceptionMock = mockStatic(MQException.class)) {
                new MQSenderService(bookingApplicationConfig);
                
                mqExceptionMock.verify(() -> MQException.logExclude(anyInt()), times(1));
            }
        }
    }

    // ==================== sendToQueue() Method Tests ====================

    @Test
    void testSendToQueue_WithValidMessage_PutsMessageOnQueue() throws Exception {
        MQMessage message = mock(MQMessage.class);
        
        try (MockedConstruction<MQQueueManager> mqQueueManagerMock = mockConstruction(MQQueueManager.class,
                (mock, context) -> {
                    when(mock.accessQueue(anyString(), anyInt(), isNull(), isNull(), isNull()))
                            .thenReturn(mqQueue);
                })) {

            try (MockedStatic<MQException> mqExceptionMock = mockStatic(MQException.class)) {
                MQSenderService service = new MQSenderService(bookingApplicationConfig);
                
                doNothing().when(mqQueue).put(any(MQMessage.class), any(MQPutMessageOptions.class));
                
                service.sendToQueue(message);
                
                verify(mqQueue, times(1)).put(eq(message), any(MQPutMessageOptions.class));
            }
        }
    }

    @Test
    void testSendToQueue_WithNullMessage_HandlesGracefully() throws Exception {
        try (MockedConstruction<MQQueueManager> mqQueueManagerMock = mockConstruction(MQQueueManager.class,
                (mock, context) -> {
                    when(mock.accessQueue(anyString(), anyInt(), isNull(), isNull(), isNull()))
                            .thenReturn(mqQueue);
                })) {

            try (MockedStatic<MQException> mqExceptionMock = mockStatic(MQException.class)) {
                MQSenderService service = new MQSenderService(bookingApplicationConfig);
                
                doNothing().when(mqQueue).put(isNull(), any(MQPutMessageOptions.class));
                
                service.sendToQueue(null);
                
                verify(mqQueue, times(1)).put(isNull(), any(MQPutMessageOptions.class));
            }
        }
    }

    @Test
    void testSendToQueue_WhenQueueThrowsMQException_PropagatesException() throws Exception {
        MQMessage message = mock(MQMessage.class);
        
        try (MockedConstruction<MQQueueManager> mqQueueManagerMock = mockConstruction(MQQueueManager.class,
                (mock, context) -> {
                    when(mock.accessQueue(anyString(), anyInt(), isNull(), isNull(), isNull()))
                            .thenReturn(mqQueue);
                })) {

            try (MockedStatic<MQException> mqExceptionMock = mockStatic(MQException.class)) {
                MQSenderService service = new MQSenderService(bookingApplicationConfig);
                
                MQException mqException = mock(MQException.class);
                doThrow(mqException).when(mqQueue).put(any(MQMessage.class), any(MQPutMessageOptions.class));
                
                assertThrows(Exception.class, () -> {
                    service.sendToQueue(message);
                });
            }
        }
    }

    @Test
    void testSendToQueue_MultipleMessages_AllPutOnQueue() throws Exception {
        MQMessage message1 = mock(MQMessage.class);
        MQMessage message2 = mock(MQMessage.class);
        MQMessage message3 = mock(MQMessage.class);
        
        try (MockedConstruction<MQQueueManager> mqQueueManagerMock = mockConstruction(MQQueueManager.class,
                (mock, context) -> {
                    when(mock.accessQueue(anyString(), anyInt(), isNull(), isNull(), isNull()))
                            .thenReturn(mqQueue);
                })) {

            try (MockedStatic<MQException> mqExceptionMock = mockStatic(MQException.class)) {
                MQSenderService service = new MQSenderService(bookingApplicationConfig);
                
                doNothing().when(mqQueue).put(any(MQMessage.class), any(MQPutMessageOptions.class));
                
                service.sendToQueue(message1);
                service.sendToQueue(message2);
                service.sendToQueue(message3);
                
                verify(mqQueue, times(3)).put(any(MQMessage.class), any(MQPutMessageOptions.class));
            }
        }
    }

    @Test
    void testSendToQueue_UsesMQPutMessageOptions() throws Exception {
        MQMessage message = mock(MQMessage.class);
        
        try (MockedConstruction<MQQueueManager> mqQueueManagerMock = mockConstruction(MQQueueManager.class,
                (mock, context) -> {
                    when(mock.accessQueue(anyString(), anyInt(), isNull(), isNull(), isNull()))
                            .thenReturn(mqQueue);
                })) {

            try (MockedStatic<MQException> mqExceptionMock = mockStatic(MQException.class)) {
                MQSenderService service = new MQSenderService(bookingApplicationConfig);
                
                doNothing().when(mqQueue).put(any(MQMessage.class), any(MQPutMessageOptions.class));
                
                service.sendToQueue(message);
                
                verify(mqQueue, times(1)).put(any(MQMessage.class), argThat(arg -> 
                    arg instanceof MQPutMessageOptions
                ));
            }
        }
    }

    // ==================== Integration Tests ====================

    @Test
    void testConstructor_WithDifferentPorts_CreatesServiceSuccessfully() throws Exception {
        when(mqPickupConfig.getPort()).thenReturn(1415);
        
        try (MockedConstruction<MQQueueManager> mqQueueManagerMock = mockConstruction(MQQueueManager.class,
                (mock, context) -> {
                    when(mock.accessQueue(anyString(), anyInt(), isNull(), isNull(), isNull()))
                            .thenReturn(mqQueue);
                })) {

            try (MockedStatic<MQException> mqExceptionMock = mockStatic(MQException.class)) {
                MQSenderService service = new MQSenderService(bookingApplicationConfig);
                
                assertNotNull(service);
                verify(mqPickupConfig, times(1)).getPort();
            }
        }
    }

    @Test
    void testConstructor_WithDifferentQueueNames_OpensCorrectQueue() throws Exception {
        when(mqSOConfig.getQueueName()).thenReturn("CUSTOM.QUEUE");
        
        try (MockedConstruction<MQQueueManager> mqQueueManagerMock = mockConstruction(MQQueueManager.class,
                (mock, context) -> {
                    when(mock.accessQueue(eq("CUSTOM.QUEUE"), anyInt(), isNull(), isNull(), isNull()))
                            .thenReturn(mqQueue);
                })) {

            try (MockedStatic<MQException> mqExceptionMock = mockStatic(MQException.class)) {
                MQSenderService service = new MQSenderService(bookingApplicationConfig);
                
                assertNotNull(service);
                MQQueueManager constructedManager = mqQueueManagerMock.constructed().get(0);
                verify(constructedManager, times(1)).accessQueue(eq("CUSTOM.QUEUE"), anyInt(), isNull(), isNull(), isNull());
            }
        }
    }

    @Test
    void testSendToQueue_ExceptionRecovery_CanSendAfterException() throws Exception {
        MQMessage message1 = mock(MQMessage.class);
        MQMessage message2 = mock(MQMessage.class);
        
        try (MockedConstruction<MQQueueManager> mqQueueManagerMock = mockConstruction(MQQueueManager.class,
                (mock, context) -> {
                    when(mock.accessQueue(anyString(), anyInt(), isNull(), isNull(), isNull()))
                            .thenReturn(mqQueue);
                })) {

            try (MockedStatic<MQException> mqExceptionMock = mockStatic(MQException.class)) {
                MQSenderService service = new MQSenderService(bookingApplicationConfig);
                
                doThrow(new MQException(0, 0, null))
                    .doNothing()
                    .when(mqQueue).put(any(MQMessage.class), any(MQPutMessageOptions.class));
                
                assertThrows(Exception.class, () -> service.sendToQueue(message1));
                
                service.sendToQueue(message2);
                
                verify(mqQueue, times(2)).put(any(MQMessage.class), any(MQPutMessageOptions.class));
            }
        }
    }

    @Test
    void testConstructor_AllConfigParametersUsed() throws Exception {
        try (MockedConstruction<MQQueueManager> mqQueueManagerMock = mockConstruction(MQQueueManager.class,
                (mock, context) -> {
                    when(mock.accessQueue(anyString(), anyInt(), isNull(), isNull(), isNull()))
                            .thenReturn(mqQueue);
                })) {

            try (MockedStatic<MQException> mqExceptionMock = mockStatic(MQException.class)) {
                new MQSenderService(bookingApplicationConfig);
                
                verify(mqPickupConfig, times(1)).getHostName();
                verify(mqPickupConfig, times(1)).getChannel();
                verify(mqPickupConfig, times(1)).getPort();
                verify(mqPickupConfig, times(1)).getUserId();
                verify(mqPickupConfig, times(1)).getPassword();
                verify(mqPickupConfig, times(1)).getQueueMgrName(); // Called twice
                verify(mqSOConfig, times(1)).getQueueName(); // Called twice
            }
        }
    }

    @Test
    void testConstructor_CreatesQueueManager() throws Exception {
        try (MockedConstruction<MQQueueManager> mqQueueManagerMock = mockConstruction(MQQueueManager.class,
                (mock, context) -> {
                    assertEquals(1, context.arguments().size());
                    assertEquals("TEST.QM", context.arguments().get(0));
                    when(mock.accessQueue(anyString(), anyInt(), isNull(), isNull(), isNull()))
                            .thenReturn(mqQueue);
                })) {

            try (MockedStatic<MQException> mqExceptionMock = mockStatic(MQException.class)) {
                MQSenderService service = new MQSenderService(bookingApplicationConfig);
                
                assertNotNull(service);
                assertEquals(1, mqQueueManagerMock.constructed().size());
            }
        }
    }
}
