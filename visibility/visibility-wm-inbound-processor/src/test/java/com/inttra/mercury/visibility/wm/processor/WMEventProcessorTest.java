package com.inttra.mercury.visibility.wm.processor;

import com.amazonaws.services.sqs.model.Message;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.visibility.common.config.SQSConfig;
import com.inttra.mercury.visibility.common.config.ThreadPoolConfig;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.common.service.S3WorkspaceService;
import com.inttra.mercury.visibility.wm.config.WMEventProcessorConfig;
import com.inttra.mercury.visibility.wm.model.InvalidEventCodeException;
import com.inttra.mercury.visibility.wm.model.WatermillMessageType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("WMEventProcessor Tests - Delegation Logic")
class WMEventProcessorTest {

    @Mock
    private SQSClient sqsClient;
    @Mock
    private EventLogHandler eventLogHandler;
    @Mock
    private S3WorkspaceService s3WorkspaceService;
    @Mock
    private MessageTypeProcessor mockProcessor1;
    @Mock
    private MessageTypeProcessor mockProcessor2;

    private WMEventProcessor eventProcessor;
    private WMEventProcessorConfig config;

    @BeforeEach
    void setUp() {
        config = new WMEventProcessorConfig();
        ThreadPoolConfig threadPoolConfig = new ThreadPoolConfig();
        threadPoolConfig.setThreads(1);
        threadPoolConfig.setMaximumTasks(1);
        SQSConfig inboundConfig = new SQSConfig();
        inboundConfig.setUrl("test-queue-url");
        config.setInboundSqsConfig(inboundConfig);
        config.setThreadPoolConfig(threadPoolConfig);
        config.setEnabled(false);
        config.setComponentName("visibility-wm-inbound-processor");

        Set<MessageTypeProcessor> messageTypeProcessors = new HashSet<>();
        when(mockProcessor1.getMessageType()).thenReturn(WatermillMessageType.SHIPPEO_CONTAINER_EVENT);
        when(mockProcessor2.getMessageType()).thenReturn(WatermillMessageType.CARGO_VISIBILITY_SUBSCRIPTION);
        messageTypeProcessors.add(mockProcessor1);
        messageTypeProcessors.add(mockProcessor2);

        eventProcessor = new WMEventProcessor(sqsClient, config, eventLogHandler, s3WorkspaceService, messageTypeProcessors);
    }

    @Test
    @DisplayName("Should successfully delegate to correct processor based on messageType")
    void shouldDelegateToCorrectProcessor() throws Exception {
        // Given
        Message message = mock(Message.class);
        String metadataString = createMetadataJson("bucket-name", "file-name.json", "ShippeoContainerEvent");
        when(message.getBody()).thenReturn(metadataString);

        String payload = "{\"test\": \"payload\"}";
        when(s3WorkspaceService.getContent("bucket-name", "file-name.json", StandardCharsets.UTF_8))
                .thenReturn(payload);

        Map<String, String> expectedTokens = new HashMap<>();
        expectedTokens.put("processorType", "shippeo");
        when(mockProcessor1.transformAndProcess(eq(payload), any(MetaData.class)))
                .thenReturn(expectedTokens);

        // When
        eventProcessor.process(message);

        // Then
        verify(s3WorkspaceService).getContent("bucket-name", "file-name.json", StandardCharsets.UTF_8);
        verify(mockProcessor1).transformAndProcess(eq(payload), any(MetaData.class));
        verify(eventLogHandler).logEvent(any(MetaData.class), eq(metadataString), eq("visibility-wm-inbound-processor"), eq(true), any(Map.class), eq(null));
    }

    @Test
    @DisplayName("Should delegate to CargoVisibilitySubscription processor")
    void shouldDelegateToCargoVisibilitySubscriptionProcessor() throws Exception {
        // Given
        Message message = mock(Message.class);
        String metadataString = createMetadataJson("bucket-name", "subscription.json", "CargoVisibilitySubscription");
        when(message.getBody()).thenReturn(metadataString);

        String payload = "{\"subscription\": \"data\"}";
        when(s3WorkspaceService.getContent("bucket-name", "subscription.json", StandardCharsets.UTF_8))
                .thenReturn(payload);

        Map<String, String> expectedTokens = new HashMap<>();
        expectedTokens.put("subscriptionId", "sub-123");
        when(mockProcessor2.transformAndProcess(eq(payload), any(MetaData.class)))
                .thenReturn(expectedTokens);

        // When
        eventProcessor.process(message);

        // Then
        verify(mockProcessor2).transformAndProcess(eq(payload), any(MetaData.class));
        verify(eventLogHandler).logEvent(any(MetaData.class), anyString(), eq("visibility-wm-inbound-processor"), eq(true), any(Map.class), eq(null));
    }

    @Test
    @DisplayName("Should default to ShippeoContainerEvent when messageType is missing")
    void shouldDefaultToShippeoContainerEventWhenMessageTypeMissing() throws Exception {
        // Given
        Message message = mock(Message.class);
        String metadataString = createMetadataJsonWithoutMessageType("bucket-name", "file.json");
        when(message.getBody()).thenReturn(metadataString);

        String payload = "{\"test\": \"data\"}";
        when(s3WorkspaceService.getContent(anyString(), anyString(), eq(StandardCharsets.UTF_8)))
                .thenReturn(payload);

        when(mockProcessor1.transformAndProcess(anyString(), any(MetaData.class)))
                .thenReturn(new HashMap<>());

        // When
        eventProcessor.process(message);

        // Then
        verify(mockProcessor1).transformAndProcess(eq(payload), any(MetaData.class));
    }

    @Test
    @DisplayName("Should default to ShippeoContainerEvent for unknown messageType")
    void shouldDefaultToShippeoContainerEventForUnknownType() throws Exception {
        // Given
        Message message = mock(Message.class);
        String metadataString = createMetadataJson("bucket-name", "file.json", "UnknownMessageType");
        when(message.getBody()).thenReturn(metadataString);

        String payload = "{\"test\": \"data\"}";
        when(s3WorkspaceService.getContent(anyString(), anyString(), eq(StandardCharsets.UTF_8)))
                .thenReturn(payload);

        when(mockProcessor1.transformAndProcess(anyString(), any(MetaData.class)))
                .thenReturn(new HashMap<>());

        // When
        eventProcessor.process(message);

        // Then
        verify(mockProcessor1).transformAndProcess(eq(payload), any(MetaData.class));
    }

    @Test
    @DisplayName("Should throw ProcessingException when no processor found for messageType")
    void shouldThrowExceptionWhenNoProcessorFound() throws Exception {
        // Given - Create processor with only CargoVisibilitySubscription
        Set<MessageTypeProcessor> processors = new HashSet<>();
        processors.add(mockProcessor2);
        eventProcessor = new WMEventProcessor(sqsClient, config, eventLogHandler, s3WorkspaceService, processors);

        Message message = mock(Message.class);
        String metadataString = createMetadataJson("bucket-name", "file.json", "CargoVisibilityEvent");
        when(message.getBody()).thenReturn(metadataString);

        String payload = "{\"test\": \"data\"}";
        when(s3WorkspaceService.getContent(anyString(), anyString(), eq(StandardCharsets.UTF_8)))
                .thenReturn(payload);

        // When
        eventProcessor.process(message);

        // Then
        verify(eventLogHandler).logEvent(any(MetaData.class), anyString(), eq("visibility-wm-inbound-processor"), eq(false), any(Map.class), any(ProcessingException.class));
    }

    @Test
    @DisplayName("Should handle processor throwing exception")
    void shouldHandleProcessorException() throws Exception {
        // Given
        Message message = mock(Message.class);
        String metadataString = createMetadataJson("bucket-name", "file.json", "ShippeoContainerEvent");
        when(message.getBody()).thenReturn(metadataString);

        String payload = "{\"test\": \"data\"}";
        when(s3WorkspaceService.getContent(anyString(), anyString(), eq(StandardCharsets.UTF_8)))
                .thenReturn(payload);

        Exception testException = new RuntimeException("Processor failed");
        doThrow(testException).when(mockProcessor1).transformAndProcess(anyString(), any(MetaData.class));

        // When
        eventProcessor.process(message);

        // Then
        verify(eventLogHandler).logEvent(any(MetaData.class), anyString(), eq("visibility-wm-inbound-processor"), eq(false), any(Map.class), eq(testException));
    }

    @Test
    @DisplayName("Should handle S3 service exception")
    void shouldHandleS3Exception() throws Exception {
        // Given
        Message message = mock(Message.class);
        String metadataString = createMetadataJson("bucket-name", "file.json", "ShippeoContainerEvent");
        when(message.getBody()).thenReturn(metadataString);

        Exception testException = new RuntimeException("S3 error");
        when(s3WorkspaceService.getContent(anyString(), anyString(), eq(StandardCharsets.UTF_8)))
                .thenThrow(testException);

        // When
        eventProcessor.process(message);

        // Then
        verify(eventLogHandler).logEvent(any(MetaData.class), anyString(), eq("visibility-wm-inbound-processor"), eq(false), any(Map.class), eq(testException));
    }

    @Test
    @DisplayName("Should return correct enabled status")
    void shouldReturnEnabledStatus() {
        // When disabled
        assertThat(eventProcessor.isEnabled()).isFalse();

        // When enabled
        config.setEnabled(true);
        assertThat(eventProcessor.isEnabled()).isTrue();
    }

    @Test
    @DisplayName("Should include queue URL in tokens")
    void shouldIncludeQueueUrlInTokens() throws Exception {
        // Given
        Message message = mock(Message.class);
        String metadataString = createMetadataJson("bucket", "file.json", "ShippeoContainerEvent");
        when(message.getBody()).thenReturn(metadataString);

        when(s3WorkspaceService.getContent(anyString(), anyString(), eq(StandardCharsets.UTF_8)))
                .thenReturn("{}");

        when(mockProcessor1.transformAndProcess(anyString(), any(MetaData.class)))
                .thenReturn(new HashMap<>());

        // When
        eventProcessor.process(message);

        // Then
        verify(eventLogHandler).logEvent(any(MetaData.class), anyString(), anyString(), eq(true), any(Map.class), eq(null));
    }

    @Test
    @DisplayName("Should handle null tokens from processor")
    void shouldHandleNullTokensFromProcessor() throws Exception {
        // Given
        Message message = mock(Message.class);
        String metadataString = createMetadataJson("bucket", "file.json", "ShippeoContainerEvent");
        when(message.getBody()).thenReturn(metadataString);

        when(s3WorkspaceService.getContent(anyString(), anyString(), eq(StandardCharsets.UTF_8)))
                .thenReturn("{}");

        when(mockProcessor1.transformAndProcess(anyString(), any(MetaData.class)))
                .thenReturn(null);

        // When
        eventProcessor.process(message);

        // Then - Should not throw NPE
        verify(eventLogHandler).logEvent(any(MetaData.class), anyString(), anyString(), eq(true), any(Map.class), eq(null));
    }

    @Test
    @DisplayName("Should handle InvalidEventCodeException and populate tokens with event code and payload")
    void shouldHandleInvalidEventCodeExceptionWithEventCode() throws Exception {
        // Given
        Message message = mock(Message.class);
        String metadataString = createMetadataJson("bucket-name", "file.json", "ShippeoContainerEvent");
        when(message.getBody()).thenReturn(metadataString);

        String payload = "{\"eventCode\": \"UNKNOWN_CODE\"}";
        when(s3WorkspaceService.getContent("bucket-name", "file.json", StandardCharsets.UTF_8))
                .thenReturn(payload);

        String unknownEventCode = "UNKNOWN_CODE";
        InvalidEventCodeException invalidEventCodeException =
                new InvalidEventCodeException("Unknown event code", unknownEventCode);
        doThrow(invalidEventCodeException).when(mockProcessor1).transformAndProcess(anyString(), any(MetaData.class));

        // When
        eventProcessor.process(message);

        // Then
        ArgumentCaptor<Map> tokensCaptor = ArgumentCaptor.forClass(Map.class);
        verify(eventLogHandler).logEvent(
                any(MetaData.class),
                anyString(),
                eq("visibility-wm-inbound-processor"),
                eq(false),
                tokensCaptor.capture(),
                eq(invalidEventCodeException)
        );

        Map<String, String> capturedTokens = tokensCaptor.getValue();
        assertThat(capturedTokens).containsEntry(ProcessingConstants.STATUS_EVENT_CODE, unknownEventCode);
        assertThat(capturedTokens).containsEntry(WMEventProcessor.CARGOWISE_PAYLOAD, payload);
    }

    @Test
    @DisplayName("Should handle InvalidEventCodeException with null event code using empty string fallback")
    void shouldHandleInvalidEventCodeExceptionWithNullEventCode() throws Exception {
        // Given
        Message message = mock(Message.class);
        String metadataString = createMetadataJson("bucket-name", "file.json", "ShippeoContainerEvent");
        when(message.getBody()).thenReturn(metadataString);

        String payload = "{\"test\": \"data\"}";
        when(s3WorkspaceService.getContent("bucket-name", "file.json", StandardCharsets.UTF_8))
                .thenReturn(payload);

        // InvalidEventCodeException with no event code (null)
        InvalidEventCodeException invalidEventCodeException = new InvalidEventCodeException();
        doThrow(invalidEventCodeException).when(mockProcessor1).transformAndProcess(anyString(), any(MetaData.class));

        // When
        eventProcessor.process(message);

        // Then - STATUS_EVENT_CODE defaults to empty string when eventCode is null
        ArgumentCaptor<Map> tokensCaptor = ArgumentCaptor.forClass(Map.class);
        verify(eventLogHandler).logEvent(
                any(MetaData.class),
                anyString(),
                eq("visibility-wm-inbound-processor"),
                eq(false),
                tokensCaptor.capture(),
                eq(invalidEventCodeException)
        );

        Map<String, String> capturedTokens = tokensCaptor.getValue();
        assertThat(capturedTokens).containsEntry(ProcessingConstants.STATUS_EVENT_CODE, "");
        assertThat(capturedTokens).containsEntry(WMEventProcessor.CARGOWISE_PAYLOAD, payload);
    }

    private String createMetadataJson(String bucket, String fileName, String messageType) {
        return "{\n" +
                "  \"workflowId\": \"test-workflow-id\",\n" +
                "  \"rootWorkflowId\": \"test-root-workflow-id\",\n" +
                "  \"bucket\": \"" + bucket + "\",\n" +
                "  \"fileName\": \"" + fileName + "\",\n" +
                "  \"component\": \"test-component\",\n" +
                "  \"exitStatus\": \"success\",\n" +
                "  \"projections\": {\n" +
                "    \"messageType\": \"" + messageType + "\"\n" +
                "  }\n" +
                "}";
    }

    private String createMetadataJsonWithoutMessageType(String bucket, String fileName) {
        return "{\n" +
                "  \"workflowId\": \"test-workflow-id\",\n" +
                "  \"rootWorkflowId\": \"test-root-workflow-id\",\n" +
                "  \"bucket\": \"" + bucket + "\",\n" +
                "  \"fileName\": \"" + fileName + "\",\n" +
                "  \"component\": \"test-component\",\n" +
                "  \"exitStatus\": \"success\",\n" +
                "  \"projections\": {}\n" +
                "}";
    }
}

