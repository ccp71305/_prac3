package com.inttra.mercury.visibility.wm.processor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.model.containerEvent.Reference;
import com.inttra.mercury.visibility.common.model.containerEvent.ReferenceType;
import com.inttra.mercury.visibility.common.networkservices.participant.ParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.inbound.processor.validator.ContainerEventValidator;
import com.inttra.mercury.visibility.wm.config.PremiumEventProvider;
import com.inttra.mercury.visibility.wm.config.VisibilityWMEventApplicationConfig;
import com.inttra.mercury.visibility.wm.model.WatermillMessageType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ShippeoContainerEventProcessor Tests")
class ShippeoContainerEventProcessorTest {

    @Mock
    private ContainerEventValidator containerEventValidator;
    @Mock
    private ContainerEventDao containerEventDao;
    @Mock
    private ParticipantService participantService;
    @Mock
    private VisibilityWMEventApplicationConfig visibilityWMEventApplicationConfig;
    @Mock
    private MetaData metaData;

    private ObjectMapper objectMapper;
    private ShippeoContainerEventProcessor processor;

    @Captor
    private ArgumentCaptor<ContainerEvent> containerEventCaptor;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        processor = new ShippeoContainerEventProcessor(
                containerEventValidator,
                containerEventDao,
                objectMapper,
                participantService,
                visibilityWMEventApplicationConfig
        );
    }

    @Test
    @DisplayName("Should return correct message type")
    void shouldReturnCorrectMessageType() {
        // When
        WatermillMessageType messageType = processor.getMessageType();

        // Then
        assertThat(messageType).isEqualTo(WatermillMessageType.SHIPPEO_CONTAINER_EVENT);
    }

    @Test
    @DisplayName("Should successfully process Shippeo container event without recipient resolution")
    void shouldProcessContainerEventWithoutRecipientResolution() throws Exception {
        // Given
        String payload = createContainerEventPayload("MAERSK", Collections.emptySet());

        // Create submission with proper Reference object
        Reference bookingReference = Reference.builder()
                .referenceType(ReferenceType.CarrierBookingReference)
                .referenceValue("BOOK123456")
                .build();

        ContainerEventSubmission submission = new ContainerEventSubmission();
        submission.setProvider("MAERSK");
        submission.setReferences(Set.of(bookingReference));

        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey("event-hash-123");
        validatedEvent.setContainerEventSubmission(submission);

        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);

        // When
        Map<String, String> tokens = processor.transformAndProcess(payload, metaData);

        // Then
        verify(containerEventValidator).validate(any(ContainerEventSubmission.class));
        verify(containerEventDao).save(containerEventCaptor.capture());
        verify(participantService, never()).resolveInboundAliasByOwnerId(anyInt(), anyString());

        ContainerEvent savedEvent = containerEventCaptor.getValue();
        assertThat(savedEvent.getMetaData()).isEqualTo(metaData);

        assertThat(tokens)
                .containsEntry("containerEventId", "event-hash-123")
                .containsKeys(ProcessingConstants.CARRIER_BK_REF);
    }

    @Test
    @DisplayName("Should process Shippeo event with recipient resolution")
    void shouldProcessShippeoEventWithRecipientResolution() throws Exception {
        // Given
        Set<String> recipients = new HashSet<>();
        recipients.add("agency-123");
        String payload = createContainerEventPayload("SHIPPEO", recipients);

        PremiumEventProvider shippeoProvider = new PremiumEventProvider();
        shippeoProvider.setName("SHIPPEO");
        shippeoProvider.setOwnerNetworkParticipateId("802442");

        when(visibilityWMEventApplicationConfig.getPremiumEventProviders())
                .thenReturn(List.of(shippeoProvider));

        NetworkParticipant participant = NetworkParticipant.builder()
                .id(1)
                .inttraCompanyId("inttra-company-123")
                .scacCode("MAEU")
                .build();

        when(participantService.resolveInboundAliasByOwnerId(802442, "agency-123"))
                .thenReturn(Optional.of(participant));

        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey("event-hash-456");

        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);

        // When
        Map<String, String> tokens = processor.transformAndProcess(payload, metaData);

        // Then
        verify(participantService).resolveInboundAliasByOwnerId(802442, "agency-123");
        verify(containerEventValidator).validate(any(ContainerEventSubmission.class));
        verify(containerEventDao).save(any(ContainerEvent.class));

        assertThat(tokens).containsEntry("containerEventId", "event-hash-456");
    }

    @Test
    @DisplayName("Should handle Shippeo event when participant not found")
    void shouldHandleShippeoEventWhenParticipantNotFound() throws Exception {
        // Given
        Set<String> recipients = new HashSet<>();
        recipients.add("unknown-agency");
        String payload = createContainerEventPayload("SHIPPEO", recipients);

        PremiumEventProvider shippeoProvider = new PremiumEventProvider();
        shippeoProvider.setName("SHIPPEO");
        shippeoProvider.setOwnerNetworkParticipateId("802442");

        when(visibilityWMEventApplicationConfig.getPremiumEventProviders())
                .thenReturn(List.of(shippeoProvider));

        when(participantService.resolveInboundAliasByOwnerId(802442, "unknown-agency"))
                .thenReturn(Optional.empty());

        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey("event-hash-789");

        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);

        // When
        Map<String, String> tokens = processor.transformAndProcess(payload, metaData);

        // Then
        verify(participantService).resolveInboundAliasByOwnerId(802442, "unknown-agency");
        verify(containerEventValidator).validate(any(ContainerEventSubmission.class));
        assertThat(tokens).containsEntry("containerEventId", "event-hash-789");
    }

    @Test
    @DisplayName("Should handle Shippeo event when premium provider not configured")
    void shouldHandleShippeoEventWhenProviderNotConfigured() throws Exception {
        // Given
        Set<String> recipients = new HashSet<>();
        recipients.add("agency-123");
        String payload = createContainerEventPayload("SHIPPEO", recipients);

        when(visibilityWMEventApplicationConfig.getPremiumEventProviders())
                .thenReturn(Collections.emptyList());

        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey("event-hash-111");

        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);

        // When
        Map<String, String> tokens = processor.transformAndProcess(payload, metaData);

        // Then
        verify(participantService, never()).resolveInboundAliasByOwnerId(anyInt(), anyString());
        verify(containerEventValidator).validate(any(ContainerEventSubmission.class));
        assertThat(tokens).containsEntry("containerEventId", "event-hash-111");
    }

    @Test
    @DisplayName("Should handle Shippeo event with null recipients")
    void shouldHandleShippeoEventWithNullRecipients() throws Exception {
        // Given
        String payload = "{\"provider\":\"SHIPPEO\",\"recipients\":null,\"carrierBookingRef\":\"BK123\"}";

        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey("event-hash-222");

        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);

        // When
        Map<String, String> tokens = processor.transformAndProcess(payload, metaData);

        // Then
        verify(participantService, never()).resolveInboundAliasByOwnerId(anyInt(), anyString());
        assertThat(tokens).containsEntry("containerEventId", "event-hash-222");
    }

    @Test
    @DisplayName("Should handle Shippeo event with empty recipients")
    void shouldHandleShippeoEventWithEmptyRecipients() throws Exception {
        // Given
        String payload = createContainerEventPayload("SHIPPEO", Collections.emptySet());
        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey("event-hash-333");

        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);

        // When
        Map<String, String> tokens = processor.transformAndProcess(payload, metaData);

        // Then
        verify(participantService, never()).resolveInboundAliasByOwnerId(anyInt(), anyString());
        assertThat(tokens).containsEntry("containerEventId", "event-hash-333");
    }

    @Test
    @DisplayName("Should handle non-Shippeo provider")
    void shouldHandleNonShippeoProvider() throws Exception {
        // Given
        Set<String> recipients = new HashSet<>();
        recipients.add("some-recipient");
        String payload = createContainerEventPayload("OTHER_PROVIDER", recipients);

        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey("event-hash-444");

        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);

        // When
        Map<String, String> tokens = processor.transformAndProcess(payload, metaData);

        // Then
        verify(participantService, never()).resolveInboundAliasByOwnerId(anyInt(), anyString());
        assertThat(tokens).containsEntry("containerEventId", "event-hash-444");
    }

    @Test
    @DisplayName("Should handle validation exception")
    void shouldHandleValidationException() {
        // Given
        String payload = createContainerEventPayload("MAERSK", Collections.emptySet());
        Exception validationException = new RuntimeException("Validation failed");
        when(containerEventValidator.validate(any(ContainerEventSubmission.class)))
                .thenThrow(validationException);

        // When / Then
        assertThatThrownBy(() -> processor.transformAndProcess(payload, metaData))
                .isEqualTo(validationException);

        verify(containerEventDao, never()).save(any(ContainerEvent.class));
    }

    @Test
    @DisplayName("Should handle DAO save exception")
    void shouldHandleDaoSaveException() {
        // Given
        String payload = createContainerEventPayload("MAERSK", Collections.emptySet());

        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey("event-hash-555");

        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);

        Exception saveException = new RuntimeException("Database error");
        when(containerEventDao.save(any(ContainerEvent.class))).thenThrow(saveException);

        // When / Then
        assertThatThrownBy(() -> processor.transformAndProcess(payload, metaData))
                .isEqualTo(saveException);
    }

    @Test
    @DisplayName("Should handle invalid JSON payload")
    void shouldHandleInvalidJsonPayload() {
        // Given
        String invalidPayload = "{invalid json}";

        // When / Then
        assertThatThrownBy(() -> processor.transformAndProcess(invalidPayload, metaData))
                .isInstanceOf(Exception.class);

        verify(containerEventValidator, never()).validate(any());
        verify(containerEventDao, never()).save(any(ContainerEvent.class));
    }

    @Test
    @DisplayName("Should build correct tokens from container event")
    void shouldBuildCorrectTokensFromContainerEvent() throws Exception {
        // Given
        String payload = createContainerEventPayload("MAERSK", Collections.emptySet());

        // Create submission with proper Reference object
        Reference bookingReference = Reference.builder()
                .referenceType(ReferenceType.CarrierBookingReference)
                .referenceValue("BOOK123456")
                .build();

        ContainerEventSubmission submission = new ContainerEventSubmission();
        submission.setProvider("MAERSK");
        submission.setReferences(Set.of(bookingReference));

        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey("event-hash-666");
        validatedEvent.setContainerEventSubmission(submission);

        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);

        // When
        Map<String, String> tokens = processor.transformAndProcess(payload, metaData);

        // Then
        assertThat(tokens)
                .containsEntry("containerEventId", "event-hash-666")
                .containsEntry(ProcessingConstants.CARRIER_BK_REF, "BOOK123456");
    }

    @Test
    @DisplayName("Should set metadata on container event before saving")
    void shouldSetMetadataOnContainerEventBeforeSaving() throws Exception {
        // Given
        String payload = createContainerEventPayload("MAERSK", Collections.emptySet());
        when(metaData.getWorkflowId()).thenReturn("workflow-123");
       //metaData.setWorkflowId("workflow-123");

        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey("event-hash-777");

        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);

        // When
        processor.transformAndProcess(payload, metaData);

        // Then
        verify(containerEventDao).save(containerEventCaptor.capture());
        ContainerEvent savedEvent = containerEventCaptor.getValue();
        assertThat(savedEvent.getMetaData()).isEqualTo(metaData);
        assertThat(savedEvent.getMetaData().getWorkflowId()).isEqualTo("workflow-123");
    }

    @Test
    @DisplayName("Should handle Shippeo with different premium provider name")
    void shouldHandleShippeoWithDifferentProviderName() throws Exception {
        // Given
        Set<String> recipients = new HashSet<>();
        recipients.add("agency-999");
        String payload = createContainerEventPayload("SHIPPEO", recipients);

        PremiumEventProvider differentProvider = new PremiumEventProvider();
        differentProvider.setName("OTHER_PROVIDER");
        differentProvider.setOwnerNetworkParticipateId("999999");

        when(visibilityWMEventApplicationConfig.getPremiumEventProviders())
                .thenReturn(List.of(differentProvider));

        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey("event-hash-888");

        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);

        // When
        Map<String, String> tokens = processor.transformAndProcess(payload, metaData);

        // Then
        verify(participantService, never()).resolveInboundAliasByOwnerId(anyInt(), anyString());
        assertThat(tokens).containsEntry("containerEventId", "event-hash-888");
    }

    @Test
    @DisplayName("Should handle multiple recipients and use first one")
    void shouldHandleMultipleRecipientsAndUseFirstOne() throws Exception {
        // Given
        Set<String> recipients = new HashSet<>();
        recipients.add("agency-first");
        recipients.add("agency-second");
        String payload = createContainerEventPayloadWithMultipleRecipients(recipients);

        PremiumEventProvider shippeoProvider = new PremiumEventProvider();
        shippeoProvider.setName("SHIPPEO");
        shippeoProvider.setOwnerNetworkParticipateId("802442");

        when(visibilityWMEventApplicationConfig.getPremiumEventProviders())
                .thenReturn(List.of(shippeoProvider));

        NetworkParticipant participant = NetworkParticipant.builder()
                .id(1)
                .inttraCompanyId("resolved-company")
                .build();

        when(participantService.resolveInboundAliasByOwnerId(anyInt(), anyString()))
                .thenReturn(Optional.of(participant));

        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey("event-hash-999");

        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);

        // When
        Map<String, String> tokens = processor.transformAndProcess(payload, metaData);

        // Then
        verify(participantService).resolveInboundAliasByOwnerId(eq(802442), anyString());
        assertThat(tokens).containsEntry("containerEventId", "event-hash-999");
    }

    private String createContainerEventPayload(String provider, Set<String> recipients) {
        StringBuilder sb = new StringBuilder("{");
        sb.append("\"provider\":\"").append(provider).append("\",");
        sb.append("\"carrierBookingRef\":\"BOOK123456\",");
        sb.append("\"references\":[");
        sb.append("{\"referenceType\":\"CarrierBookingReference\",\"referenceValue\":\"BOOK123456\"}");
        sb.append("],");
        sb.append("\"recipients\":");
        if (recipients.isEmpty()) {
            sb.append("[]");
        } else {
            sb.append("[");
            recipients.forEach(r -> sb.append("\"").append(r).append("\","));
            sb.setLength(sb.length() - 1); // Remove last comma
            sb.append("]");
        }
        sb.append("}");
        return sb.toString();
    }

    private String createContainerEventPayloadWithMultipleRecipients(Set<String> recipients) {
        return createContainerEventPayload("SHIPPEO", recipients);
    }
}

