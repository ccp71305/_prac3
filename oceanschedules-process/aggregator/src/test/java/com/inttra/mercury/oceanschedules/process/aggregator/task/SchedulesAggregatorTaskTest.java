package com.inttra.mercury.oceanschedules.process.aggregator.task;

import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.process.aggregator.config.AwsConfig;
import com.inttra.mercury.oceanschedules.process.aggregator.config.OceanSchedulesAggregatorConfig;
import com.inttra.mercury.oceanschedules.process.aggregator.service.ScheduleAggregatorService;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.exception.ExceptionEvent;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.exception.ExceptionEventHandler;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.EventLogger;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.model.Event;
import com.inttra.mercury.oceanschedules.process.common.listener.model.MetaData;
import com.inttra.mercury.oceanschedules.process.common.listener.model.SNSNotification;
import com.inttra.mercury.oceanschedules.process.common.networkservices.messageRegister.MessageRegisterService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive test suite for SchedulesAggregatorTask
 * Coverage includes:
 * - Constructor initialization
 * - Message processing (valid/invalid scenarios)
 * - MetaData extraction and validation
 * - Message blocking/registration logic
 * - Event logging (start/close events)
 * - Error handling and exception scenarios
 */
@ExtendWith(MockitoExtension.class)
class SchedulesAggregatorTaskTest {

    @Mock
    private OceanSchedulesAggregatorConfig config;
    
    @Mock
    private AwsConfig awsConfig;

    @Mock
    private MessageRegisterService messageRegisterService;

    @Mock
    private EventLogger eventLogger;
    
    @Mock
    private ExceptionEventHandler<ExceptionEvent> exceptionEventHandler;

    @Mock
    private ScheduleAggregatorService scheduleAggregatorService;

    @InjectMocks
    private SchedulesAggregatorTask task;

    @Captor
    private ArgumentCaptor<ExceptionEvent> exceptionEventCaptor;
    
    @Captor
    private ArgumentCaptor<String> stringCaptor;

    private ObjectMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = ObjectMapperUtil.getDefaultMapper();
        lenient().when(config.getAwsConfig()).thenReturn(awsConfig);
        lenient().when(awsConfig.getComponentName()).thenReturn("test-component");
        lenient().when(awsConfig.getInQueueUrl()).thenReturn("test-queue-url");
        
        // Recreate task with properly mocked dependencies
        task = new SchedulesAggregatorTask(config, messageRegisterService, eventLogger, 
                scheduleAggregatorService, exceptionEventHandler);
    }

    // ========== Constructor Tests ==========

    @Test
    void testConstructor_withValidDependencies_shouldCreateInstance() {
        SchedulesAggregatorTask newTask = new SchedulesAggregatorTask(
                config,
                messageRegisterService,
                eventLogger,
                scheduleAggregatorService,
                exceptionEventHandler
        );

        assertNotNull(newTask);
    }

    @Test
    void testConstructor_withNullDependencies_shouldAllowCreation() {
        assertDoesNotThrow(() -> new SchedulesAggregatorTask(null, null, null, null, null));
    }

    // ========== getMetaData Tests ==========

    @Test
    void testGetMetaData_withValidMessage_shouldReturnMetaData() throws Exception {
        // Arrange
        Message message = new Message();
        message.setMessageId("test-id");
        
        MetaData expectedMetaData = MetaData.builder()
                .rootWorkflowId("root-123")
                .workflowId("workflow-456")
                .projections(Map.of("scac", "MAEU"))
                .build();
        
        SNSNotification sns = new SNSNotification();
        sns.setMessage(mapper.writeValueAsString(expectedMetaData));
        message.setBody(mapper.writeValueAsString(sns));

        // Act
        MetaData result = task.getMetaData(message);

        // Assert
        assertNotNull(result);
        assertEquals("root-123", result.getRootWorkflowId());
        assertEquals("workflow-456", result.getWorkflowId());
        assertEquals("MAEU", result.getProjections().get("scac"));
    }

    @Test
    void testGetMetaData_withNullMessage_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> task.getMetaData(null));
    }

    @Test
    void testGetMetaData_withEmptyBody_shouldThrowException() {
        Message message = new Message();
        message.setBody("");

        assertThrows(IllegalArgumentException.class, () -> task.getMetaData(message));
    }

    @Test
    void testGetMetaData_withNullBody_shouldThrowException() {
        Message message = new Message();
        message.setBody(null);

        assertThrows(IllegalArgumentException.class, () -> task.getMetaData(message));
    }

    @Test
    void testGetMetaData_withInvalidJson_shouldThrowException() {
        Message message = new Message();
        message.setBody("invalid-json");

        assertThrows(Exception.class, () -> task.getMetaData(message));
    }

    @Test
    void testGetMetaData_withEmptySNSMessage_shouldThrowException() throws Exception {
        Message message = new Message();
        SNSNotification sns = new SNSNotification();
        sns.setMessage("");
        message.setBody(mapper.writeValueAsString(sns));

        assertThrows(IllegalArgumentException.class, () -> task.getMetaData(message));
    }

    @Test
    void testGetMetaData_withNullSNSMessage_shouldThrowException() throws Exception {
        Message message = new Message();
        SNSNotification sns = new SNSNotification();
        sns.setMessage(null);
        message.setBody(mapper.writeValueAsString(sns));

        assertThrows(IllegalArgumentException.class, () -> task.getMetaData(message));
    }

    @Test
    void testGetMetaData_withComplexMetaData_shouldParseCorrectly() throws Exception {
        Message message = new Message();
        message.setMessageId("complex-id");
        
        Map<String, String> projections = new HashMap<>();
        projections.put("scac", "MSCU");
        projections.put("carrier", "MSC");
        projections.put("region", "EMEA");
        
        MetaData expectedMetaData = MetaData.builder()
                .rootWorkflowId("root-999")
                .workflowId("workflow-999")
                .projections(projections)
                .build();
        
        SNSNotification sns = new SNSNotification();
        sns.setMessage(mapper.writeValueAsString(expectedMetaData));
        message.setBody(mapper.writeValueAsString(sns));

        MetaData result = task.getMetaData(message);

        assertNotNull(result);
        assertEquals("root-999", result.getRootWorkflowId());
        assertEquals(3, result.getProjections().size());
        assertEquals("MSCU", result.getProjections().get("scac"));
        assertEquals("MSC", result.getProjections().get("carrier"));
        assertEquals("EMEA", result.getProjections().get("region"));
    }

    // ========== process Tests - Valid Messages ==========

    @Test
    void testProcess_withValidMessage_shouldProcessSuccessfully() throws Exception {
        // Arrange
        Message message = createValidMessage("MAEU", "root-1");
        
        Event mockEvent = mock(Event.class);
        when(mockEvent.getRunId()).thenReturn("run-123");
        when(eventLogger.logStartRunEvent(any(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(mockEvent);
        when(messageRegisterService.blockMessage(anyString(), anyInt())).thenReturn(true);

        // Act
        task.process(List.of(message));

        // Assert
        verify(messageRegisterService).blockMessage(eq("AGGREGATOR-MAEU"), eq(3600));
        verify(eventLogger).logStartRunEvent(any(MetaData.class), anyString(), anyString(), 
                eq("test-queue-url"), eq("test-component"));
        verify(scheduleAggregatorService).processSchedules(eq("MAEU"), anyString(), any(MetaData.class));
        verify(eventLogger).logCloseRunEvent(any(MetaData.class), any(Event.class), eq("run-123"), 
                anyString(), eq("test-component"), eq(true), anyMap());
    }

    @Test
    void testProcess_withMultipleMessages_shouldProcessAll() throws Exception {
        // Arrange
        Message message1 = createValidMessage("MAEU", "root-1");
        Message message2 = createValidMessage("MSCU", "root-2");
        
        Event mockEvent = mock(Event.class);
        when(mockEvent.getRunId()).thenReturn("run-123");
        when(eventLogger.logStartRunEvent(any(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(mockEvent);
        when(messageRegisterService.blockMessage(anyString(), anyInt())).thenReturn(true);

        // Act
        task.process(List.of(message1, message2));

        // Assert
        verify(messageRegisterService).blockMessage(eq("AGGREGATOR-MAEU"), eq(3600));
        verify(messageRegisterService).blockMessage(eq("AGGREGATOR-MSCU"), eq(3600));
        verify(scheduleAggregatorService, times(2)).processSchedules(anyString(), anyString(), any(MetaData.class));
    }

    @Test
    void testProcess_withEmptyMessageList_shouldNotFail() {
        assertDoesNotThrow(() -> task.process(List.of()));
        verifyNoInteractions(scheduleAggregatorService);
    }

    @Test
    void testProcess_whenMessageBlocked_shouldSkipProcessing() throws Exception {
        // Arrange
        Message message = createValidMessage("MAEU", "root-1");
        when(messageRegisterService.blockMessage(anyString(), anyInt())).thenReturn(false);

        // Act
        task.process(List.of(message));

        // Assert
        verify(messageRegisterService).blockMessage(eq("AGGREGATOR-MAEU"), eq(3600));
        verify(scheduleAggregatorService, never()).processSchedules(anyString(), anyString(), any(MetaData.class));
        verify(eventLogger, never()).logStartRunEvent(any(), anyString(), anyString(), anyString(), anyString());
    }

    // ========== process Tests - Invalid Messages ==========

    @Test
    void testProcess_withInvalidMessage_noBody_shouldHandleGracefully() {
        Message message = new Message();
        message.setMessageId("id-no-body");
        message.setBody("");

        assertDoesNotThrow(() -> task.process(List.of(message)));
        verifyNoInteractions(scheduleAggregatorService);
    }

    @Test
    void testProcess_withNullProjections_shouldHandleError() throws Exception {
        // Arrange
        Message message = new Message();
        message.setMessageId("id-null-proj");
        
        MetaData metaData = MetaData.builder()
                .rootWorkflowId("root-123")
                .projections(null)
                .build();
        
        SNSNotification sns = new SNSNotification();
        sns.setMessage(mapper.writeValueAsString(metaData));
        message.setBody(mapper.writeValueAsString(sns));

        // Act
        task.process(List.of(message));

        // Assert
        verify(exceptionEventHandler).handle(exceptionEventCaptor.capture());
        ExceptionEvent capturedEvent = exceptionEventCaptor.getValue();
        assertNotNull(capturedEvent);
        verifyNoInteractions(scheduleAggregatorService);
    }

    @Test
    void testProcess_withEmptyScac_shouldHandleError() throws Exception {
        // Arrange
        Message message = createValidMessage("", "root-123");

        // Act
        task.process(List.of(message));

        // Assert
        verify(exceptionEventHandler).handle(any(ExceptionEvent.class));
        verifyNoInteractions(scheduleAggregatorService);
    }

    @Test
    void testProcess_withNullScac_shouldHandleError() throws Exception {
        // Arrange
        Message message = new Message();
        message.setMessageId("id-null-scac");
        
        MetaData metaData = MetaData.builder()
                .rootWorkflowId("root-123")
                .projections(new HashMap<>())
                .build();
        
        SNSNotification sns = new SNSNotification();
        sns.setMessage(mapper.writeValueAsString(metaData));
        message.setBody(mapper.writeValueAsString(sns));

        // Act
        task.process(List.of(message));

        // Assert
        verify(exceptionEventHandler).handle(any(ExceptionEvent.class));
        verifyNoInteractions(scheduleAggregatorService);
    }

    @Test
    void testProcess_withMissingRootWorkflowId_shouldHandleError() throws Exception {
        // Arrange
        Message message = new Message();
        message.setMessageId("id-no-root");
        
        MetaData metaData = MetaData.builder()
                .rootWorkflowId(null)
                .projections(Map.of("scac", "MAEU"))
                .build();
        
        SNSNotification sns = new SNSNotification();
        sns.setMessage(mapper.writeValueAsString(metaData));
        message.setBody(mapper.writeValueAsString(sns));

        // Act
        task.process(List.of(message));

        // Assert
        verify(exceptionEventHandler).handle(any(ExceptionEvent.class));
        verifyNoInteractions(scheduleAggregatorService);
    }

    @Test
    void testProcess_withEmptyRootWorkflowId_shouldHandleError() throws Exception {
        // Arrange
        Message message = new Message();
        message.setMessageId("id-empty-root");
        
        MetaData metaData = MetaData.builder()
                .rootWorkflowId("")
                .projections(Map.of("scac", "MAEU"))
                .build();
        
        SNSNotification sns = new SNSNotification();
        sns.setMessage(mapper.writeValueAsString(metaData));
        message.setBody(mapper.writeValueAsString(sns));

        // Act
        task.process(List.of(message));

        // Assert
        verify(exceptionEventHandler).handle(any(ExceptionEvent.class));
        verifyNoInteractions(scheduleAggregatorService);
    }

    // ========== Exception Handling Tests ==========

    @Test
    void testProcess_whenScheduleAggregatorThrowsException_shouldHandleAndLogError() throws Exception {
        // Arrange
        Message message = createValidMessage("MAEU", "root-1");
        
        Event mockEvent = mock(Event.class);
        when(mockEvent.getRunId()).thenReturn("run-123");
        when(eventLogger.logStartRunEvent(any(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(mockEvent);
        when(messageRegisterService.blockMessage(anyString(), anyInt())).thenReturn(true);
        
        RuntimeException expectedException = new RuntimeException("Processing failed");
        doThrow(expectedException).when(scheduleAggregatorService)
                .processSchedules(anyString(), anyString(), any(MetaData.class));

        // Act
        task.process(List.of(message));

        // Assert
        verify(exceptionEventHandler).handle(exceptionEventCaptor.capture());
        verify(eventLogger).logCloseRunEvent(any(MetaData.class), any(Event.class), anyString(), 
                anyString(), anyString(), eq(false), anyMap());
    }

    @Test
    void testProcess_whenExceptionHandlerThrowsException_shouldNotCrash() throws Exception {
        // Arrange
        Message message = createValidMessage("MAEU", "root-1");
        
        Event mockEvent = mock(Event.class);
        when(mockEvent.getRunId()).thenReturn("run-123");
        when(eventLogger.logStartRunEvent(any(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(mockEvent);
        when(messageRegisterService.blockMessage(anyString(), anyInt())).thenReturn(true);
        
        doThrow(new RuntimeException("Processing failed")).when(scheduleAggregatorService)
                .processSchedules(anyString(), anyString(), any(MetaData.class));
        doThrow(new RuntimeException("Handler failed")).when(exceptionEventHandler)
                .handle(any(ExceptionEvent.class));

        // Act
        assertDoesNotThrow(() -> task.process(List.of(message)));

        // Assert - should attempt both exception handler and close event
        verify(exceptionEventHandler).handle(any(ExceptionEvent.class));
        verify(eventLogger).logCloseRunEvent(any(MetaData.class), any(Event.class), anyString(), 
                anyString(), anyString(), eq(false), anyMap());
    }

    // ========== Event Logging Tests ==========

    @Test
    void testProcess_shouldPublishStartRunEvent() throws Exception {
        // Arrange
        Message message = createValidMessage("MAEU", "root-1");
        
        Event mockEvent = mock(Event.class);
        when(mockEvent.getRunId()).thenReturn("run-123");
        when(messageRegisterService.blockMessage(anyString(), anyInt())).thenReturn(true);
        when(eventLogger.logStartRunEvent(any(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(mockEvent);

        // Act
        task.process(List.of(message));

        // Assert
        verify(eventLogger).logStartRunEvent(
                any(MetaData.class), 
                anyString(), 
                anyString(), 
                eq("test-queue-url"), 
                eq("test-component")
        );
    }

    @Test
    void testProcess_shouldPublishCloseRunEventOnSuccess() throws Exception {
        // Arrange
        Message message = createValidMessage("MAEU", "root-1");
        
        Event mockEvent = mock(Event.class);
        when(mockEvent.getRunId()).thenReturn("run-123");
        when(eventLogger.logStartRunEvent(any(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(mockEvent);
        when(messageRegisterService.blockMessage(anyString(), anyInt())).thenReturn(true);

        // Act
        task.process(List.of(message));

        // Assert
        verify(eventLogger).logCloseRunEvent(
                any(MetaData.class), 
                eq(mockEvent), 
                eq("run-123"), 
                anyString(), 
                eq("test-component"), 
                eq(true), 
                anyMap()
        );
    }

    @Test
    void testProcess_shouldPublishCloseRunEventOnFailure() throws Exception {
        // Arrange
        Message message = createValidMessage("MAEU", "root-1");
        
        Event mockEvent = mock(Event.class);
        when(mockEvent.getRunId()).thenReturn("run-123");
        when(eventLogger.logStartRunEvent(any(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(mockEvent);
        when(messageRegisterService.blockMessage(anyString(), anyInt())).thenReturn(true);
        
        doThrow(new RuntimeException("Test exception")).when(scheduleAggregatorService)
                .processSchedules(anyString(), anyString(), any(MetaData.class));

        // Act
        task.process(List.of(message));

        // Assert
        verify(eventLogger).logCloseRunEvent(
                any(MetaData.class), 
                eq(mockEvent), 
                eq("run-123"), 
                anyString(), 
                eq("test-component"), 
                eq(false), 
                anyMap()
        );
    }

    @Test
    void testProcess_whenMessageBlocked_shouldNotPublishEvents() throws Exception {
        // Arrange
        Message message = createValidMessage("MAEU", "root-1");
        when(messageRegisterService.blockMessage(anyString(), anyInt())).thenReturn(false);

        // Act
        task.process(List.of(message));

        // Assert
        verify(eventLogger, never()).logStartRunEvent(any(), anyString(), anyString(), anyString(), anyString());
        verify(eventLogger, never()).logCloseRunEvent(any(), any(), anyString(), anyString(), anyString(), anyBoolean(), anyMap());
    }

    // ========== Message Blocking Tests ==========

    @Test
    void testProcess_shouldBlockMessageWithCorrectKey() throws Exception {
        // Arrange
        Message message = createValidMessage("MAEU", "root-1");
        when(messageRegisterService.blockMessage(anyString(), anyInt())).thenReturn(true);

        // Act
        task.process(List.of(message));

        // Assert
        verify(messageRegisterService).blockMessage("AGGREGATOR-MAEU", 3600);
    }

    @Test
    void testProcess_shouldBlockMessageFor60Minutes() throws Exception {
        // Arrange
        Message message = createValidMessage("MAEU", "root-1");
        when(messageRegisterService.blockMessage(anyString(), anyInt())).thenReturn(true);

        // Act
        task.process(List.of(message));

        // Assert
        verify(messageRegisterService).blockMessage(anyString(), eq(3600)); // 60 minutes = 3600 seconds
    }

    @Test
    void testProcess_withDifferentScacs_shouldBlockWithDifferentKeys() throws Exception {
        // Arrange
        Message message1 = createValidMessage("MAEU", "root-1");
        Message message2 = createValidMessage("MSCU", "root-2");
        when(messageRegisterService.blockMessage(anyString(), anyInt())).thenReturn(true);

        // Act
        task.process(List.of(message1, message2));

        // Assert
        verify(messageRegisterService).blockMessage("AGGREGATOR-MAEU", 3600);
        verify(messageRegisterService).blockMessage("AGGREGATOR-MSCU", 3600);
    }

    // ========== Helper Methods ==========

    private Message createValidMessage(String scac, String rootWorkflowId) throws Exception {
        Message message = new Message();
        message.setMessageId(UUID.randomUUID().toString());
        
        Map<String, String> projections = new HashMap<>();
        projections.put("scac", scac);
        
        MetaData metaData = MetaData.builder()
                .rootWorkflowId(rootWorkflowId)
                .workflowId("workflow-" + UUID.randomUUID().toString())
                .projections(projections)
                .build();
        
        SNSNotification sns = new SNSNotification();
        sns.setMessage(mapper.writeValueAsString(metaData));
        message.setBody(mapper.writeValueAsString(sns));
        
        return message;
    }
}
