package com.inttra.mercury.visibility.wm.processor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.inttra.mercury.cargo.visibility.model.CargoVisibilitySubscription;
import com.inttra.mercury.cargo.visibility.model.TransportLeg;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.visibility.common.model.containerEvent.Channel;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.model.containerEvent.EmptyIndicatorCode;
import com.inttra.mercury.visibility.common.model.containerEvent.LocationIdentifierType;
import com.inttra.mercury.visibility.common.model.containerEvent.ReferenceType;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.inbound.processor.validator.ContainerEventValidator;
import com.inttra.mercury.visibility.wm.dao.CargoVisibilitySubscriptionDao;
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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
@ExtendWith(MockitoExtension.class)
@DisplayName("CargoVisibilityEventProcessor Tests")
class CargoVisibilityEventProcessorTest {
    private static final String SUBSCRIPTION_PRIMARY_KEY = "subscription-primary-key-123";
    private static final String CARRIER_SCAC = "MAEU";
    private static final String EVENT_TYPE_CODE = "ARRI";
    private static final String EQUIPMENT_REFERENCE = "CONT1234567";
    private static final String BOOKING_REFERENCE = "BOOK123456";
    private static final String CONTAINER_EVENT_ID = "event-hash-001";
    private static final String RECIPIENT_COMPANY_ID = "inttra-company-id-001";
    @Mock
    private ContainerEventValidator containerEventValidator;
    @Mock
    private ContainerEventDao containerEventDao;
    @Mock
    private CargoVisibilitySubscriptionDao subscriptionDao;
    @Mock
    private MetaData metaData;
    private ObjectMapper objectMapper;
    private CargoVisibilityEventProcessor processor;
    @Captor
    private ArgumentCaptor<ContainerEventSubmission> submissionCaptor;
    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        processor = new CargoVisibilityEventProcessor(
                objectMapper,
                containerEventValidator,
                containerEventDao,
                subscriptionDao
        );
    }
    @Test
    @DisplayName("Should return correct message type")
    void shouldReturnCorrectMessageType() {
        assertThat(processor.getMessageType()).isEqualTo(WatermillMessageType.CARGO_VISIBILITY_EVENT);
    }
    @Test
    @DisplayName("Should successfully process with subscription found and populate recipients")
    void shouldSuccessfullyProcessWithSubscriptionAndPopulateRecipients() throws Exception {
        // Given
        String payload = createCargoVisibilityEventPayload(SUBSCRIPTION_PRIMARY_KEY);
        Set<String> requestedRecipients = new HashSet<>();
        requestedRecipients.add(RECIPIENT_COMPANY_ID);
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .hashKey(SUBSCRIPTION_PRIMARY_KEY)
                .requestedRecipients(requestedRecipients)
                .build();
        when(subscriptionDao.findBySubscriptionReference(SUBSCRIPTION_PRIMARY_KEY)).thenReturn(Optional.of(subscription));
        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey(CONTAINER_EVENT_ID);
        validatedEvent.setContainerEventSubmission(new ContainerEventSubmission());
        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);
        // When
        Map<String, String> tokens = processor.transformAndProcess(payload, metaData);
        // Then
        verify(subscriptionDao).findBySubscriptionReference(SUBSCRIPTION_PRIMARY_KEY);
        verify(containerEventValidator).validate(submissionCaptor.capture());
        ContainerEventSubmission capturedSubmission = submissionCaptor.getValue();
        assertThat(capturedSubmission.getRecipients()).containsExactly(RECIPIENT_COMPANY_ID);
        assertThat(tokens).containsEntry("containerEventId", CONTAINER_EVENT_ID);
    }
    @Test
    @DisplayName("Should process without recipients when subscription not found")
    void shouldProcessWithoutRecipientsWhenSubscriptionNotFound() throws Exception {
        // Given
        String payload = createCargoVisibilityEventPayload(SUBSCRIPTION_PRIMARY_KEY);
        when(subscriptionDao.findBySubscriptionReference(SUBSCRIPTION_PRIMARY_KEY)).thenReturn(Optional.empty());
        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey(CONTAINER_EVENT_ID);
        validatedEvent.setContainerEventSubmission(new ContainerEventSubmission());
        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);
        // When
        Map<String, String> tokens = processor.transformAndProcess(payload, metaData);
        // Then
        verify(subscriptionDao).findBySubscriptionReference(SUBSCRIPTION_PRIMARY_KEY);
        verify(containerEventValidator).validate(submissionCaptor.capture());
        ContainerEventSubmission capturedSubmission = submissionCaptor.getValue();
        assertThat(capturedSubmission.getRecipients()).isNullOrEmpty();
        assertThat(tokens).containsEntry("containerEventId", CONTAINER_EVENT_ID);
    }
    @Test
    @DisplayName("Should process without recipients when subscription has null requestedRecipients")
    void shouldProcessWithoutRecipientsWhenSubscriptionHasNullRequestedRecipients() throws Exception {
        // Given
        String payload = createCargoVisibilityEventPayload(SUBSCRIPTION_PRIMARY_KEY);
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .hashKey(SUBSCRIPTION_PRIMARY_KEY)
                .requestedRecipients(null)
                .build();
        when(subscriptionDao.findBySubscriptionReference(SUBSCRIPTION_PRIMARY_KEY)).thenReturn(Optional.of(subscription));
        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey(CONTAINER_EVENT_ID);
        validatedEvent.setContainerEventSubmission(new ContainerEventSubmission());
        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);
        // When
        Map<String, String> tokens = processor.transformAndProcess(payload, metaData);
        // Then
        verify(containerEventValidator).validate(submissionCaptor.capture());
        assertThat(submissionCaptor.getValue().getRecipients()).isNullOrEmpty();
        assertThat(tokens).containsEntry("containerEventId", CONTAINER_EVENT_ID);
    }
    @Test
    @DisplayName("Should process without recipients when subscription has empty requestedRecipients")
    void shouldProcessWithoutRecipientsWhenSubscriptionHasEmptyRequestedRecipients() throws Exception {
        // Given
        String payload = createCargoVisibilityEventPayload(SUBSCRIPTION_PRIMARY_KEY);
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .hashKey(SUBSCRIPTION_PRIMARY_KEY)
                .requestedRecipients(Collections.emptySet())
                .build();
        when(subscriptionDao.findBySubscriptionReference(SUBSCRIPTION_PRIMARY_KEY)).thenReturn(Optional.of(subscription));
        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey(CONTAINER_EVENT_ID);
        validatedEvent.setContainerEventSubmission(new ContainerEventSubmission());
        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);
        // When
        Map<String, String> tokens = processor.transformAndProcess(payload, metaData);
        // Then
        verify(containerEventValidator).validate(submissionCaptor.capture());
        assertThat(submissionCaptor.getValue().getRecipients()).isNullOrEmpty();
        assertThat(tokens).containsEntry("containerEventId", CONTAINER_EVENT_ID);
    }
    @Test
    @DisplayName("Should skip subscription lookup when sourceMetaData is null")
    void shouldSkipSubscriptionLookupWhenSourceMetaDataIsNull() throws Exception {
        // Given
        String payload = createCargoVisibilityEventPayloadWithoutSourceMetaData();
        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey(CONTAINER_EVENT_ID);
        validatedEvent.setContainerEventSubmission(new ContainerEventSubmission());
        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);
        // When
        Map<String, String> tokens = processor.transformAndProcess(payload, metaData);
        // Then
        verify(subscriptionDao, never()).findBySubscriptionReference(anyString());
        assertThat(tokens).containsEntry("containerEventId", CONTAINER_EVENT_ID);
    }
    @Test
    @DisplayName("Should skip subscription lookup when primaryKey in sourceMetaData is null")
    void shouldSkipSubscriptionLookupWhenPrimaryKeyIsNull() throws Exception {
        // Given
        String payload = createCargoVisibilityEventPayloadWithNullPrimaryKey();
        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey(CONTAINER_EVENT_ID);
        validatedEvent.setContainerEventSubmission(new ContainerEventSubmission());
        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);
        // When
        Map<String, String> tokens = processor.transformAndProcess(payload, metaData);
        // Then
        verify(subscriptionDao, never()).findBySubscriptionReference(anyString());
        assertThat(tokens).containsEntry("containerEventId", CONTAINER_EVENT_ID);
    }
    @Test
    @DisplayName("Should throw exception for invalid JSON payload")
    void shouldThrowExceptionForInvalidJsonPayload() {
        // Given
        String invalidPayload = "{invalid-json}";
        // When / Then
        assertThatThrownBy(() -> processor.transformAndProcess(invalidPayload, metaData))
                .isInstanceOf(Exception.class);
        verify(subscriptionDao, never()).findBySubscriptionReference(anyString());
        verify(containerEventValidator, never()).validate(any());
    }
    @Test
    @DisplayName("Should map carrier SCAC and event type code to submission")
    void shouldMapCarrierScacAndEventTypeCodeToSubmission() throws Exception {
        // Given
        String payload = createCargoVisibilityEventPayload(SUBSCRIPTION_PRIMARY_KEY);
        when(subscriptionDao.findBySubscriptionReference(anyString())).thenReturn(Optional.empty());
        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey(CONTAINER_EVENT_ID);
        validatedEvent.setContainerEventSubmission(new ContainerEventSubmission());
        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);
        // When
        processor.transformAndProcess(payload, metaData);
        // Then
        verify(containerEventValidator).validate(submissionCaptor.capture());
        ContainerEventSubmission submission = submissionCaptor.getValue();
        assertThat(submission.getCarrierScac()).isEqualTo(CARRIER_SCAC);
        assertThat(submission.getEventTypeCode()).isEqualTo(EVENT_TYPE_CODE);
    }
    @Test
    @DisplayName("Should map event location to submission")
    void shouldMapEventLocationToSubmission() throws Exception {
        // Given
        String payload = createCargoVisibilityEventPayload(SUBSCRIPTION_PRIMARY_KEY);
        when(subscriptionDao.findBySubscriptionReference(anyString())).thenReturn(Optional.empty());
        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey(CONTAINER_EVENT_ID);
        validatedEvent.setContainerEventSubmission(new ContainerEventSubmission());
        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);
        // When
        processor.transformAndProcess(payload, metaData);
        // Then
        verify(containerEventValidator).validate(submissionCaptor.capture());
        ContainerEventSubmission submission = submissionCaptor.getValue();
        assertThat(submission.getEventLocation()).isNotNull();
        assertThat(submission.getEventLocation().getIdentifierType()).isEqualTo(LocationIdentifierType.UNLOC);
        assertThat(submission.getEventLocation().getIdentifierValue()).isEqualTo("USNYC");
        assertThat(submission.getEventLocation().getName()).isEqualTo("New York");
    }
    @Test
    @DisplayName("Should map equipment details to submission")
    void shouldMapEquipmentDetailsToSubmission() throws Exception {
        // Given
        String payload = createCargoVisibilityEventPayload(SUBSCRIPTION_PRIMARY_KEY);
        when(subscriptionDao.findBySubscriptionReference(anyString())).thenReturn(Optional.empty());
        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey(CONTAINER_EVENT_ID);
        validatedEvent.setContainerEventSubmission(new ContainerEventSubmission());
        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);
        // When
        processor.transformAndProcess(payload, metaData);
        // Then
        verify(containerEventValidator).validate(submissionCaptor.capture());
        ContainerEventSubmission submission = submissionCaptor.getValue();
        assertThat(submission.getEquipmentDetails()).isNotNull();
        assertThat(submission.getEquipmentDetails().getEquipmentReference()).isEqualTo(EQUIPMENT_REFERENCE);
        assertThat(submission.getEquipmentDetails().getEquipmentSizeTypeCode()).isEqualTo("45G1");
        assertThat(submission.getEquipmentDetails().getEmptyIndicatorCode()).isEqualTo(EmptyIndicatorCode.Laden);
    }
    @Test
    @DisplayName("Should map references to submission with correct enum conversion")
    void shouldMapReferencesToSubmissionWithEnumConversion() throws Exception {
        // Given
        String payload = createCargoVisibilityEventPayload(SUBSCRIPTION_PRIMARY_KEY);
        when(subscriptionDao.findBySubscriptionReference(anyString())).thenReturn(Optional.empty());
        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey(CONTAINER_EVENT_ID);
        validatedEvent.setContainerEventSubmission(new ContainerEventSubmission());
        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);
        // When
        processor.transformAndProcess(payload, metaData);
        // Then
        verify(containerEventValidator).validate(submissionCaptor.capture());
        ContainerEventSubmission submission = submissionCaptor.getValue();
        assertThat(submission.getReferences()).isNotNull().hasSize(1);
        assertThat(submission.getReferences().iterator().next().getReferenceType())
                .isEqualTo(ReferenceType.CarrierBookingReference);
        assertThat(submission.getReferences().iterator().next().getReferenceValue())
                .isEqualTo(BOOKING_REFERENCE);
    }
    @Test
    @DisplayName("Should map event date time from localEventDateTime to submission")
    void shouldMapEventDateTimeFromLocalEventDateTime() throws Exception {
        // Given
        String payload = createCargoVisibilityEventPayload(SUBSCRIPTION_PRIMARY_KEY);
        when(subscriptionDao.findBySubscriptionReference(anyString())).thenReturn(Optional.empty());
        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey(CONTAINER_EVENT_ID);
        validatedEvent.setContainerEventSubmission(new ContainerEventSubmission());
        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);
        // When
        processor.transformAndProcess(payload, metaData);
        // Then
        verify(containerEventValidator).validate(submissionCaptor.capture());
        ContainerEventSubmission submission = submissionCaptor.getValue();
        assertThat(submission.getEventDateTime()).isNotNull();
        assertThat(submission.getEventDateTime().getDateValue()).isEqualTo("20240115103000");
    }
    @Test
    @DisplayName("Should not populate event date time when only eventDateTime is present without localEventDateTime")
    void shouldNotPopulateEventDateTimeWhenOnlyEventDateTimePresent() throws Exception {
        // Given - payload has eventDateTime but NO localEventDateTime
        String payload = "{"
                + "\"carrierScac\":\"" + CARRIER_SCAC + "\","
                + "\"eventTypeCode\":\"" + EVENT_TYPE_CODE + "\","
                + "\"eventDateTime\":\"2024-01-15T10:30:00Z\","
                + "\"eventLocation\":{\"identifierType\":\"LOCATION_IDENTIFIER_TYPE_UNLOC\","
                +   "\"identifierValue\":\"USNYC\",\"name\":\"New York\"},"
                + "\"equipmentDetails\":{\"equipmentReference\":\"" + EQUIPMENT_REFERENCE + "\","
                +   "\"equipmentSizeTypeCode\":\"45G1\","
                +   "\"emptyIndicatorCode\":\"EMPTY_INDICATOR_CODE_LADEN\","
                +   "\"sealNumbers\":[]},"
                + "\"references\":[{\"referenceType\":\"REFERENCE_TYPE_CARRIER_BOOKING_NUMBER\","
                +   "\"referenceValue\":\"" + BOOKING_REFERENCE + "\"}],"
                + "\"provider\":{\"type\":\"PROVIDER_TYPE_CARRIER\",\"name\":\"MAERSK\"},"
                + "\"sourceMetaData\":{\"primaryKey\":\"" + SUBSCRIPTION_PRIMARY_KEY + "\"}"
                + "}";
        when(subscriptionDao.findBySubscriptionReference(anyString())).thenReturn(Optional.empty());
        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey(CONTAINER_EVENT_ID);
        validatedEvent.setContainerEventSubmission(new ContainerEventSubmission());
        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);
        // When
        processor.transformAndProcess(payload, metaData);
        // Then - eventDateTime (ZonedDateTime) should NOT populate submission since mapEventDateTime reads localEventDateTime
        verify(containerEventValidator).validate(submissionCaptor.capture());
        ContainerEventSubmission submission = submissionCaptor.getValue();
        assertThat(submission.getEventDateTime()).isNull();
    }
    @Test
    @DisplayName("Should not populate event date time when localEventDateTime is null")
    void shouldNotPopulateEventDateTimeWhenLocalEventDateTimeIsNull() throws Exception {
        // Given - payload has neither eventDateTime nor localEventDateTime
        String payload = "{"
                + "\"carrierScac\":\"" + CARRIER_SCAC + "\","
                + "\"eventTypeCode\":\"" + EVENT_TYPE_CODE + "\","
                + "\"eventLocation\":{\"identifierType\":\"LOCATION_IDENTIFIER_TYPE_UNLOC\","
                +   "\"identifierValue\":\"USNYC\",\"name\":\"New York\"},"
                + "\"equipmentDetails\":{\"equipmentReference\":\"" + EQUIPMENT_REFERENCE + "\","
                +   "\"equipmentSizeTypeCode\":\"45G1\","
                +   "\"emptyIndicatorCode\":\"EMPTY_INDICATOR_CODE_LADEN\","
                +   "\"sealNumbers\":[]},"
                + "\"references\":[{\"referenceType\":\"REFERENCE_TYPE_CARRIER_BOOKING_NUMBER\","
                +   "\"referenceValue\":\"" + BOOKING_REFERENCE + "\"}],"
                + "\"provider\":{\"type\":\"PROVIDER_TYPE_CARRIER\",\"name\":\"MAERSK\"},"
                + "\"sourceMetaData\":{\"primaryKey\":\"" + SUBSCRIPTION_PRIMARY_KEY + "\"}"
                + "}";
        when(subscriptionDao.findBySubscriptionReference(anyString())).thenReturn(Optional.empty());
        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey(CONTAINER_EVENT_ID);
        validatedEvent.setContainerEventSubmission(new ContainerEventSubmission());
        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);
        // When
        processor.transformAndProcess(payload, metaData);
        // Then
        verify(containerEventValidator).validate(submissionCaptor.capture());
        ContainerEventSubmission submission = submissionCaptor.getValue();
        assertThat(submission.getEventDateTime()).isNull();
    }
    @Test
    @DisplayName("Should set metadata on containerEvent before saving")
    void shouldSetMetadataOnContainerEventBeforeSaving() throws Exception {
        // Given
        String payload = createCargoVisibilityEventPayload(SUBSCRIPTION_PRIMARY_KEY);
        when(subscriptionDao.findBySubscriptionReference(anyString())).thenReturn(Optional.empty());
        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey(CONTAINER_EVENT_ID);
        validatedEvent.setContainerEventSubmission(new ContainerEventSubmission());
        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);
        // When
        processor.transformAndProcess(payload, metaData);
        // Then
        ArgumentCaptor<ContainerEvent> containerEventCaptor = ArgumentCaptor.forClass(ContainerEvent.class);
        verify(containerEventDao).save(containerEventCaptor.capture());
        assertThat(containerEventCaptor.getValue().getMetaData()).isEqualTo(metaData);
    }
    @Test
    @DisplayName("Should populate multiple recipients from subscription requestedRecipients")
    void shouldPopulateMultipleRecipientsFromSubscription() throws Exception {
        // Given
        String payload = createCargoVisibilityEventPayload(SUBSCRIPTION_PRIMARY_KEY);
        Set<String> requestedRecipients = new HashSet<>();
        requestedRecipients.add("company-001");
        requestedRecipients.add("company-002");
        requestedRecipients.add("company-003");
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .hashKey(SUBSCRIPTION_PRIMARY_KEY)
                .requestedRecipients(requestedRecipients)
                .build();
        when(subscriptionDao.findBySubscriptionReference(SUBSCRIPTION_PRIMARY_KEY)).thenReturn(Optional.of(subscription));
        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey(CONTAINER_EVENT_ID);
        validatedEvent.setContainerEventSubmission(new ContainerEventSubmission());
        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);
        // When
        processor.transformAndProcess(payload, metaData);
        // Then
        verify(containerEventValidator).validate(submissionCaptor.capture());
        assertThat(submissionCaptor.getValue().getRecipients())
                .containsExactlyInAnyOrder("company-001", "company-002", "company-003");
    }
    // --- Real-world CargoVisibility payload with numeric transmissionDateTime and array localEventDateTime ---
    private static final String REAL_WORLD_CW_PAYLOAD = "{"
            + "\"transmissionDateTime\": 1775629309.489993932,"
            + "\"version\": \"1\","
            + "\"provider\": {"
            + "    \"type\": \"PROVIDER_TYPE_LOGISTIC_VISIBILITY_VENDOR\","
            + "    \"idType\": \"\","
            + "    \"id\": \"\","
            + "    \"name\": \"CargoVisibility\""
            + "},"
            + "\"carrierScac\": \"CMDU\","
            + "\"eventTypeCode\": \"LOC\","
            + "\"eventTypeDescription\": \"\","
            + "\"estimatedIndicator\": false,"
            + "\"references\": ["
            + "    {\"referenceType\": \"REFERENCE_TYPE_CARRIER_BOOKING_NUMBER\", \"referenceValue\": \"LPL1504249\"},"
            + "    {\"referenceType\": \"REFERENCE_TYPE_BILL_OF_LADING_NUMBER\", \"referenceValue\": \"LPL1504249\"}"
            + "],"
            + "\"recipients\": [],"
            + "\"transportationDetails\": {"
            + "    \"vesselDetails\": {"
            + "        \"vesselName\": \"COSCO SHIPPING SEINE\","
            + "        \"imoNumber\": \"9731949\","
            + "        \"mmsiNumber\": \"477057100\","
            + "        \"vesselOperator\": \"\","
            + "        \"vesselCountryFlag\": \"\","
            + "        \"lastKnownCoordinates\": {\"latitude\": 27.5050633333333, \"longitude\": -47.3687483333333}"
            + "    },"
            + "    \"voyageNumber\": \"0WCNKN1MA\","
            + "    \"transportationLocations\": []"
            + "},"
            + "\"comments\": [],"
            + "\"optionalProperties\": [],"
            + "\"transactionCategoryType\": \"TRANSACTION_CATEGORY_TYPE_PREMIUM\","
            + "\"sourceMetaData\": {"
            + "    \"topic\": \"CARGOWISE-CARGOWISEEVENT\","
            + "    \"offset\": \"3262\","
            + "    \"primaryKey\": \"0012063f-9c6a-4adc-bf88-dd1f74b19f72\","
            + "    \"version\": \"1\","
            + "    \"originalMessage\": \"\","
            + "    \"errorDetail\": []"
            + "},"
            + "\"localEventDateTime\": [2026, 4, 8, 13, 5, 59],"
            + "\"primaryKey\": \"CWEventPk-0012063f-9c6a-4adc-bf88-dd1f74b19f72--APISubRef-AF3298C0-C93B-4EAD-A397-AE59D7A8E46C\""
            + "}";

    @Test
    @DisplayName("Should FAIL to deserialize real-world payload when ObjectMapper lacks JavaTimeModule")
    void shouldFailToDeserializeWithoutJavaTimeModule() {
        // Given - plain ObjectMapper WITHOUT JavaTimeModule (simulates Guice JIT binding / pre-fix behavior)
        ObjectMapper plainObjectMapper = new ObjectMapper();
        CargoVisibilityEventProcessor plainProcessor = new CargoVisibilityEventProcessor(
                plainObjectMapper,
                containerEventValidator,
                containerEventDao,
                subscriptionDao
        );

        // When / Then - should fail because ZonedDateTime and LocalDateTime cannot be deserialized
        assertThatThrownBy(() -> plainProcessor.transformAndProcess(REAL_WORLD_CW_PAYLOAD, metaData))
                .isInstanceOf(Exception.class)
                .hasMessageContaining("Java 8 date/time type");
    }

    @Test
    @DisplayName("Should successfully deserialize real-world payload when ObjectMapper has JavaTimeModule (provideObjectMapper fix)")
    void shouldDeserializeRealWorldPayloadWithJavaTimeModule() throws Exception {
        // Given - ObjectMapper WITH JavaTimeModule (simulates provideObjectMapper() in injector)
        // This is exactly what the @Provides @Singleton provideObjectMapper() method produces
        ObjectMapper configuredObjectMapper = new ObjectMapper();
        configuredObjectMapper.registerModule(new JavaTimeModule());
        CargoVisibilityEventProcessor configuredProcessor = new CargoVisibilityEventProcessor(
                configuredObjectMapper,
                containerEventValidator,
                containerEventDao,
                subscriptionDao
        );

        String subscriptionKey = "0012063f-9c6a-4adc-bf88-dd1f74b19f72";
        Set<String> requestedRecipients = new HashSet<>();
        requestedRecipients.add(RECIPIENT_COMPANY_ID);
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .hashKey(subscriptionKey)
                .requestedRecipients(requestedRecipients)
                .build();
        when(subscriptionDao.findBySubscriptionReference(subscriptionKey)).thenReturn(Optional.of(subscription));

        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey(CONTAINER_EVENT_ID);
        validatedEvent.setContainerEventSubmission(new ContainerEventSubmission());
        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);

        // When
        Map<String, String> tokens = configuredProcessor.transformAndProcess(REAL_WORLD_CW_PAYLOAD, metaData);

        // Then - verify deserialization succeeded and fields were mapped correctly
        verify(containerEventValidator).validate(submissionCaptor.capture());
        ContainerEventSubmission capturedSubmission = submissionCaptor.getValue();

        assertThat(capturedSubmission.getCarrierScac()).isEqualTo("CMDU");
        assertThat(capturedSubmission.getEventTypeCode()).isEqualTo("LOC");
        assertThat(capturedSubmission.getPremiumEvent()).isTrue();
        assertThat(capturedSubmission.getProvider()).isEqualTo("CargoVisibility");
        assertThat(capturedSubmission.getChannel()).isEqualTo(Channel.WATERMILL);

        // Verify localEventDateTime was deserialized from array [2026,4,8,13,5,59] and mapped
        assertThat(capturedSubmission.getEventDateTime()).isNotNull();
        assertThat(capturedSubmission.getEventDateTime().getDateValue()).isEqualTo("20260408130559");

        // Verify references mapped correctly
        assertThat(capturedSubmission.getReferences()).hasSize(2);

        // Verify recipients populated from subscription
        assertThat(capturedSubmission.getRecipients()).containsExactly(RECIPIENT_COMPANY_ID);

        assertThat(tokens).containsEntry("containerEventId", CONTAINER_EVENT_ID);
    }

    // --- Payload helpers ---
    private String createCargoVisibilityEventPayload(String subscriptionPrimaryKey) {
        return "{"
                + "\"carrierScac\":\"" + CARRIER_SCAC + "\","
                + "\"eventTypeCode\":\"" + EVENT_TYPE_CODE + "\","
                + "\"eventDateTime\":\"2024-01-15T10:30:00Z\","
                + "\"localEventDateTime\":\"2024-01-15T10:30:00\","
                + "\"eventLocation\":{\"identifierType\":\"LOCATION_IDENTIFIER_TYPE_UNLOC\","
                +   "\"identifierValue\":\"USNYC\",\"name\":\"New York\"},"
                + "\"equipmentDetails\":{\"equipmentReference\":\"" + EQUIPMENT_REFERENCE + "\","
                +   "\"equipmentSizeTypeCode\":\"45G1\","
                +   "\"emptyIndicatorCode\":\"EMPTY_INDICATOR_CODE_LADEN\","
                +   "\"sealNumbers\":[]},"
                + "\"references\":[{\"referenceType\":\"REFERENCE_TYPE_CARRIER_BOOKING_NUMBER\","
                +   "\"referenceValue\":\"" + BOOKING_REFERENCE + "\"}],"
                + "\"provider\":{\"type\":\"PROVIDER_TYPE_CARRIER\",\"name\":\"MAERSK\"},"
                + "\"sourceMetaData\":{\"primaryKey\":\"" + subscriptionPrimaryKey + "\"}"
                + "}";
    }
    private String createCargoVisibilityEventPayloadWithoutSourceMetaData() {
        return "{"
                + "\"carrierScac\":\"" + CARRIER_SCAC + "\","
                + "\"eventTypeCode\":\"" + EVENT_TYPE_CODE + "\","
                + "\"eventDateTime\":\"2024-01-15T10:30:00Z\","
                + "\"localEventDateTime\":\"2024-01-15T10:30:00\","
                + "\"eventLocation\":{\"identifierType\":\"LOCATION_IDENTIFIER_TYPE_UNLOC\","
                +   "\"identifierValue\":\"USNYC\",\"name\":\"New York\"},"
                + "\"equipmentDetails\":{\"equipmentReference\":\"" + EQUIPMENT_REFERENCE + "\","
                +   "\"equipmentSizeTypeCode\":\"45G1\","
                +   "\"emptyIndicatorCode\":\"EMPTY_INDICATOR_CODE_LADEN\","
                +   "\"sealNumbers\":[]},"
                + "\"provider\":{\"type\":\"PROVIDER_TYPE_LOGISTIC_VISIBILITY_VENDOR\","
                + "               \"name\":\"CargoWise\"}"
                + "}";
    }
    private String createCargoVisibilityEventPayloadWithNullPrimaryKey() {
        return "{"
                + "\"carrierScac\":\"" + CARRIER_SCAC + "\","
                + "\"eventTypeCode\":\"" + EVENT_TYPE_CODE + "\","
                + "\"eventDateTime\":\"2024-01-15T10:30:00Z\","
                + "\"localEventDateTime\":\"2024-01-15T10:30:00\","
                + "\"eventLocation\":{\"identifierType\":\"LOCATION_IDENTIFIER_TYPE_UNLOC\","
                +   "\"identifierValue\":\"USNYC\",\"name\":\"New York\"},"
                + "\"equipmentDetails\":{\"equipmentReference\":\"" + EQUIPMENT_REFERENCE + "\","
                +   "\"equipmentSizeTypeCode\":\"45G1\","
                +   "\"emptyIndicatorCode\":\"EMPTY_INDICATOR_CODE_LADEN\","
                +   "\"sealNumbers\":[]},"
                + "\"sourceMetaData\":{},"
                + "\"provider\":{\"type\":\"PROVIDER_TYPE_LOGISTIC_VISIBILITY_VENDOR\"," +
                "               \"name\":\"CargoWise\"}"
                + "}";
    }
    private String createPayloadWithoutEventLocation(String subscriptionPrimaryKey) {
        return "{"
                + "\"carrierScac\":\"" + CARRIER_SCAC + "\","
                + "\"eventTypeCode\":\"" + EVENT_TYPE_CODE + "\","
                + "\"eventDateTime\":\"2024-01-15T10:30:00Z\","
                + "\"localEventDateTime\":\"2024-01-15T10:30:00\","
                + "\"equipmentDetails\":{\"equipmentReference\":\"" + EQUIPMENT_REFERENCE + "\","
                +   "\"equipmentSizeTypeCode\":\"45G1\","
                +   "\"emptyIndicatorCode\":\"EMPTY_INDICATOR_CODE_LADEN\","
                +   "\"sealNumbers\":[]},"
                + "\"references\":[{\"referenceType\":\"REFERENCE_TYPE_CARRIER_BOOKING_NUMBER\","
                +   "\"referenceValue\":\"" + BOOKING_REFERENCE + "\"}],"
                + "\"provider\":{\"type\":\"PROVIDER_TYPE_CARRIER\",\"name\":\"MAERSK\"},"
                + "\"sourceMetaData\":{\"primaryKey\":\"" + subscriptionPrimaryKey + "\"}"
                + "}";
    }
    private String createPayloadWithBlankEventLocationIdentifierValue(String subscriptionPrimaryKey) {
        return "{"
                + "\"carrierScac\":\"" + CARRIER_SCAC + "\","
                + "\"eventTypeCode\":\"" + EVENT_TYPE_CODE + "\","
                + "\"eventDateTime\":\"2024-01-15T10:30:00Z\","
                + "\"localEventDateTime\":\"2024-01-15T10:30:00\","
                + "\"eventLocation\":{\"identifierType\":\"LOCATION_IDENTIFIER_TYPE_UNLOC\","
                +   "\"identifierValue\":\"\",\"name\":\"New York\"},"
                + "\"equipmentDetails\":{\"equipmentReference\":\"" + EQUIPMENT_REFERENCE + "\","
                +   "\"equipmentSizeTypeCode\":\"45G1\","
                +   "\"emptyIndicatorCode\":\"EMPTY_INDICATOR_CODE_LADEN\","
                +   "\"sealNumbers\":[]},"
                + "\"references\":[{\"referenceType\":\"REFERENCE_TYPE_CARRIER_BOOKING_NUMBER\","
                +   "\"referenceValue\":\"" + BOOKING_REFERENCE + "\"}],"
                + "\"provider\":{\"type\":\"PROVIDER_TYPE_CARRIER\",\"name\":\"MAERSK\"},"
                + "\"sourceMetaData\":{\"primaryKey\":\"" + subscriptionPrimaryKey + "\"}"
                + "}";
    }
    // --- supplementEventLocation tests ---
    @Test
    @DisplayName("Should NOT supplement eventLocation when UNLOC identifierValue is already present")
    void shouldNotSupplementEventLocationWhenUnlocAlreadyPresent() throws Exception {
        // Given - payload already has eventLocation with identifierValue "USNYC"
        String payload = createCargoVisibilityEventPayload(SUBSCRIPTION_PRIMARY_KEY);
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .hashKey(SUBSCRIPTION_PRIMARY_KEY)
                .transportLegs(List.of(TransportLeg.builder()
                        .endLocation(com.inttra.mercury.cargo.visibility.model.Location.builder()
                                .identifierType(com.inttra.mercury.cargo.visibility.model.LocationIdentifierType.UNLOC)
                                .identifierValue("DEHAM")
                                .city("Hamburg")
                                .build())
                        .build()))
                .build();
        when(subscriptionDao.findBySubscriptionReference(SUBSCRIPTION_PRIMARY_KEY)).thenReturn(Optional.of(subscription));
        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey(CONTAINER_EVENT_ID);
        validatedEvent.setContainerEventSubmission(new ContainerEventSubmission());
        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);
        // When
        processor.transformAndProcess(payload, metaData);
        // Then - original USNYC should remain, not supplemented with DEHAM
        verify(containerEventValidator).validate(submissionCaptor.capture());
        ContainerEventSubmission submission = submissionCaptor.getValue();
        assertThat(submission.getEventLocation().getIdentifierValue()).isEqualTo("USNYC");
        assertThat(submission.getEventLocation().getName()).isEqualTo("New York");
    }
    @Test
    @DisplayName("Should supplement eventLocation from last transport leg when eventLocation is null")
    void shouldSupplementEventLocationFromLastTransportLegWhenEventLocationIsNull() throws Exception {
        // Given - payload has no eventLocation
        String payload = createPayloadWithoutEventLocation(SUBSCRIPTION_PRIMARY_KEY);
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .hashKey(SUBSCRIPTION_PRIMARY_KEY)
                .transportLegs(List.of(
                        TransportLeg.builder()
                                .sequenceNumber("1")
                                .endLocation(com.inttra.mercury.cargo.visibility.model.Location.builder()
                                        .identifierType(com.inttra.mercury.cargo.visibility.model.LocationIdentifierType.UNLOC)
                                        .identifierValue("GBLON")
                                        .city("London")
                                        .build())
                                .build(),
                        TransportLeg.builder()
                                .sequenceNumber("2")
                                .endLocation(com.inttra.mercury.cargo.visibility.model.Location.builder()
                                        .identifierType(com.inttra.mercury.cargo.visibility.model.LocationIdentifierType.UNLOC)
                                        .identifierValue("DEHAM")
                                        .city("Hamburg")
                                        .build())
                                .build()))
                .build();
        when(subscriptionDao.findBySubscriptionReference(SUBSCRIPTION_PRIMARY_KEY)).thenReturn(Optional.of(subscription));
        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey(CONTAINER_EVENT_ID);
        validatedEvent.setContainerEventSubmission(new ContainerEventSubmission());
        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);
        // When
        processor.transformAndProcess(payload, metaData);
        // Then - should use last transport leg (DEHAM)
        verify(containerEventValidator).validate(submissionCaptor.capture());
        ContainerEventSubmission submission = submissionCaptor.getValue();
        assertThat(submission.getEventLocation()).isNotNull();
        assertThat(submission.getEventLocation().getIdentifierType()).isEqualTo(LocationIdentifierType.UNLOC);
        assertThat(submission.getEventLocation().getIdentifierValue()).isEqualTo("DEHAM");
        assertThat(submission.getEventLocation().getName()).isEqualTo("Hamburg");
    }
    @Test
    @DisplayName("Should supplement eventLocation when identifierValue is blank")
    void shouldSupplementEventLocationWhenIdentifierValueIsBlank() throws Exception {
        // Given - payload has eventLocation with blank identifierValue
        String payload = createPayloadWithBlankEventLocationIdentifierValue(SUBSCRIPTION_PRIMARY_KEY);
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .hashKey(SUBSCRIPTION_PRIMARY_KEY)
                .transportLegs(List.of(TransportLeg.builder()
                        .endLocation(com.inttra.mercury.cargo.visibility.model.Location.builder()
                                .identifierType(com.inttra.mercury.cargo.visibility.model.LocationIdentifierType.UNLOC)
                                .identifierValue("SGSIN")
                                .city("Singapore")
                                .build())
                        .build()))
                .build();
        when(subscriptionDao.findBySubscriptionReference(SUBSCRIPTION_PRIMARY_KEY)).thenReturn(Optional.of(subscription));
        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey(CONTAINER_EVENT_ID);
        validatedEvent.setContainerEventSubmission(new ContainerEventSubmission());
        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);
        // When
        processor.transformAndProcess(payload, metaData);
        // Then
        verify(containerEventValidator).validate(submissionCaptor.capture());
        ContainerEventSubmission submission = submissionCaptor.getValue();
        assertThat(submission.getEventLocation().getIdentifierValue()).isEqualTo("SGSIN");
        assertThat(submission.getEventLocation().getName()).isEqualTo("Singapore");
    }
    @Test
    @DisplayName("Should not supplement eventLocation when subscription is empty")
    void shouldNotSupplementEventLocationWhenSubscriptionIsEmpty() throws Exception {
        // Given - no eventLocation and no subscription
        String payload = createPayloadWithoutEventLocation(SUBSCRIPTION_PRIMARY_KEY);
        when(subscriptionDao.findBySubscriptionReference(SUBSCRIPTION_PRIMARY_KEY)).thenReturn(Optional.empty());
        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey(CONTAINER_EVENT_ID);
        validatedEvent.setContainerEventSubmission(new ContainerEventSubmission());
        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);
        // When
        processor.transformAndProcess(payload, metaData);
        // Then
        verify(containerEventValidator).validate(submissionCaptor.capture());
        assertThat(submissionCaptor.getValue().getEventLocation()).isNull();
    }
    @Test
    @DisplayName("Should not supplement eventLocation when subscription has null transportLegs")
    void shouldNotSupplementEventLocationWhenTransportLegsAreNull() throws Exception {
        // Given
        String payload = createPayloadWithoutEventLocation(SUBSCRIPTION_PRIMARY_KEY);
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .hashKey(SUBSCRIPTION_PRIMARY_KEY)
                .transportLegs(null)
                .build();
        when(subscriptionDao.findBySubscriptionReference(SUBSCRIPTION_PRIMARY_KEY)).thenReturn(Optional.of(subscription));
        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey(CONTAINER_EVENT_ID);
        validatedEvent.setContainerEventSubmission(new ContainerEventSubmission());
        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);
        // When
        processor.transformAndProcess(payload, metaData);
        // Then
        verify(containerEventValidator).validate(submissionCaptor.capture());
        assertThat(submissionCaptor.getValue().getEventLocation()).isNull();
    }
    @Test
    @DisplayName("Should not supplement eventLocation when subscription has empty transportLegs")
    void shouldNotSupplementEventLocationWhenTransportLegsAreEmpty() throws Exception {
        // Given
        String payload = createPayloadWithoutEventLocation(SUBSCRIPTION_PRIMARY_KEY);
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .hashKey(SUBSCRIPTION_PRIMARY_KEY)
                .transportLegs(Collections.emptyList())
                .build();
        when(subscriptionDao.findBySubscriptionReference(SUBSCRIPTION_PRIMARY_KEY)).thenReturn(Optional.of(subscription));
        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey(CONTAINER_EVENT_ID);
        validatedEvent.setContainerEventSubmission(new ContainerEventSubmission());
        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);
        // When
        processor.transformAndProcess(payload, metaData);
        // Then
        verify(containerEventValidator).validate(submissionCaptor.capture());
        assertThat(submissionCaptor.getValue().getEventLocation()).isNull();
    }
    @Test
    @DisplayName("Should not supplement eventLocation when last transport leg has null endLocation")
    void shouldNotSupplementEventLocationWhenLastLegHasNullEndLocation() throws Exception {
        // Given
        String payload = createPayloadWithoutEventLocation(SUBSCRIPTION_PRIMARY_KEY);
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .hashKey(SUBSCRIPTION_PRIMARY_KEY)
                .transportLegs(List.of(TransportLeg.builder()
                        .sequenceNumber("1")
                        .endLocation(null)
                        .build()))
                .build();
        when(subscriptionDao.findBySubscriptionReference(SUBSCRIPTION_PRIMARY_KEY)).thenReturn(Optional.of(subscription));
        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey(CONTAINER_EVENT_ID);
        validatedEvent.setContainerEventSubmission(new ContainerEventSubmission());
        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);
        // When
        processor.transformAndProcess(payload, metaData);
        // Then
        verify(containerEventValidator).validate(submissionCaptor.capture());
        assertThat(submissionCaptor.getValue().getEventLocation()).isNull();
    }
    @Test
    @DisplayName("Should not supplement eventLocation when last transport leg endLocation has blank identifierValue")
    void shouldNotSupplementEventLocationWhenEndLocationHasBlankIdentifierValue() throws Exception {
        // Given
        String payload = createPayloadWithoutEventLocation(SUBSCRIPTION_PRIMARY_KEY);
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .hashKey(SUBSCRIPTION_PRIMARY_KEY)
                .transportLegs(List.of(TransportLeg.builder()
                        .endLocation(com.inttra.mercury.cargo.visibility.model.Location.builder()
                                .identifierType(com.inttra.mercury.cargo.visibility.model.LocationIdentifierType.UNLOC)
                                .identifierValue("")
                                .city("Unknown")
                                .build())
                        .build()))
                .build();
        when(subscriptionDao.findBySubscriptionReference(SUBSCRIPTION_PRIMARY_KEY)).thenReturn(Optional.of(subscription));
        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey(CONTAINER_EVENT_ID);
        validatedEvent.setContainerEventSubmission(new ContainerEventSubmission());
        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);
        // When
        processor.transformAndProcess(payload, metaData);
        // Then
        verify(containerEventValidator).validate(submissionCaptor.capture());
        assertThat(submissionCaptor.getValue().getEventLocation()).isNull();
    }
    @Test
    @DisplayName("Should map PartnerAlias identifier type to Alias when supplementing eventLocation")
    void shouldMapPartnerAliasIdentifierTypeToAlias() throws Exception {
        // Given
        String payload = createPayloadWithoutEventLocation(SUBSCRIPTION_PRIMARY_KEY);
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .hashKey(SUBSCRIPTION_PRIMARY_KEY)
                .transportLegs(List.of(TransportLeg.builder()
                        .endLocation(com.inttra.mercury.cargo.visibility.model.Location.builder()
                                .identifierType(com.inttra.mercury.cargo.visibility.model.LocationIdentifierType.PartnerAlias)
                                .identifierValue("CUSTOM_PORT")
                                .city("Custom Port City")
                                .build())
                        .build()))
                .build();
        when(subscriptionDao.findBySubscriptionReference(SUBSCRIPTION_PRIMARY_KEY)).thenReturn(Optional.of(subscription));
        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey(CONTAINER_EVENT_ID);
        validatedEvent.setContainerEventSubmission(new ContainerEventSubmission());
        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);
        // When
        processor.transformAndProcess(payload, metaData);
        // Then
        verify(containerEventValidator).validate(submissionCaptor.capture());
        ContainerEventSubmission submission = submissionCaptor.getValue();
        assertThat(submission.getEventLocation().getIdentifierType())
                .isEqualTo(LocationIdentifierType.Alias);
        assertThat(submission.getEventLocation().getIdentifierValue()).isEqualTo("CUSTOM_PORT");
    }
    @Test
    @DisplayName("Should supplement eventLocation with null identifierType when endLocation has null identifierType")
    void shouldSupplementWithNullIdentifierTypeWhenEndLocationHasNullType() throws Exception {
        // Given
        String payload = createPayloadWithoutEventLocation(SUBSCRIPTION_PRIMARY_KEY);
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .hashKey(SUBSCRIPTION_PRIMARY_KEY)
                .transportLegs(List.of(TransportLeg.builder()
                        .endLocation(com.inttra.mercury.cargo.visibility.model.Location.builder()
                                .identifierType(null)
                                .identifierValue("USNYC")
                                .city("New York")
                                .build())
                        .build()))
                .build();
        when(subscriptionDao.findBySubscriptionReference(SUBSCRIPTION_PRIMARY_KEY)).thenReturn(Optional.of(subscription));
        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey(CONTAINER_EVENT_ID);
        validatedEvent.setContainerEventSubmission(new ContainerEventSubmission());
        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);
        // When
        processor.transformAndProcess(payload, metaData);
        // Then
        verify(containerEventValidator).validate(submissionCaptor.capture());
        ContainerEventSubmission submission = submissionCaptor.getValue();
        assertThat(submission.getEventLocation()).isNotNull();
        assertThat(submission.getEventLocation().getIdentifierType()).isNull();
        assertThat(submission.getEventLocation().getIdentifierValue()).isEqualTo("USNYC");
    }
    @Test
    @DisplayName("Should use single transport leg endLocation when only one leg exists")
    void shouldUseSingleTransportLegEndLocation() throws Exception {
        // Given
        String payload = createPayloadWithoutEventLocation(SUBSCRIPTION_PRIMARY_KEY);
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .hashKey(SUBSCRIPTION_PRIMARY_KEY)
                .transportLegs(List.of(TransportLeg.builder()
                        .sequenceNumber("1")
                        .endLocation(com.inttra.mercury.cargo.visibility.model.Location.builder()
                                .identifierType(com.inttra.mercury.cargo.visibility.model.LocationIdentifierType.UNLOC)
                                .identifierValue("CNSHA")
                                .city("Shanghai")
                                .build())
                        .build()))
                .build();
        when(subscriptionDao.findBySubscriptionReference(SUBSCRIPTION_PRIMARY_KEY)).thenReturn(Optional.of(subscription));
        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey(CONTAINER_EVENT_ID);
        validatedEvent.setContainerEventSubmission(new ContainerEventSubmission());
        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);
        // When
        processor.transformAndProcess(payload, metaData);
        // Then
        verify(containerEventValidator).validate(submissionCaptor.capture());
        ContainerEventSubmission submission = submissionCaptor.getValue();
        assertThat(submission.getEventLocation().getIdentifierType()).isEqualTo(LocationIdentifierType.UNLOC);
        assertThat(submission.getEventLocation().getIdentifierValue()).isEqualTo("CNSHA");
        assertThat(submission.getEventLocation().getName()).isEqualTo("Shanghai");
    }
    // --- supplementEventLocation destinationUNLOC fallback tests ---
    @Test
    @DisplayName("Should fall back to destinationUNLOC when transportLegs are null")
    void shouldFallBackToDestinationUnlocWhenTransportLegsAreNull() throws Exception {
        // Given
        String payload = createPayloadWithoutEventLocation(SUBSCRIPTION_PRIMARY_KEY);
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .hashKey(SUBSCRIPTION_PRIMARY_KEY)
                .transportLegs(null)
                .destinationUNLOC("CNSHA")
                .build();
        when(subscriptionDao.findBySubscriptionReference(SUBSCRIPTION_PRIMARY_KEY)).thenReturn(Optional.of(subscription));
        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey(CONTAINER_EVENT_ID);
        validatedEvent.setContainerEventSubmission(new ContainerEventSubmission());
        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);
        // When
        processor.transformAndProcess(payload, metaData);
        // Then
        verify(containerEventValidator).validate(submissionCaptor.capture());
        ContainerEventSubmission submission = submissionCaptor.getValue();
        assertThat(submission.getEventLocation()).isNotNull();
        assertThat(submission.getEventLocation().getIdentifierType()).isEqualTo(LocationIdentifierType.UNLOC);
        assertThat(submission.getEventLocation().getIdentifierValue()).isEqualTo("CNSHA");
    }
    @Test
    @DisplayName("Should fall back to destinationUNLOC when transportLegs are empty")
    void shouldFallBackToDestinationUnlocWhenTransportLegsAreEmpty() throws Exception {
        // Given
        String payload = createPayloadWithoutEventLocation(SUBSCRIPTION_PRIMARY_KEY);
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .hashKey(SUBSCRIPTION_PRIMARY_KEY)
                .transportLegs(Collections.emptyList())
                .destinationUNLOC("DEHAM")
                .build();
        when(subscriptionDao.findBySubscriptionReference(SUBSCRIPTION_PRIMARY_KEY)).thenReturn(Optional.of(subscription));
        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey(CONTAINER_EVENT_ID);
        validatedEvent.setContainerEventSubmission(new ContainerEventSubmission());
        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);
        // When
        processor.transformAndProcess(payload, metaData);
        // Then
        verify(containerEventValidator).validate(submissionCaptor.capture());
        ContainerEventSubmission submission = submissionCaptor.getValue();
        assertThat(submission.getEventLocation()).isNotNull();
        assertThat(submission.getEventLocation().getIdentifierType()).isEqualTo(LocationIdentifierType.UNLOC);
        assertThat(submission.getEventLocation().getIdentifierValue()).isEqualTo("DEHAM");
    }
    @Test
    @DisplayName("Should fall back to destinationUNLOC when last transport leg has null endLocation")
    void shouldFallBackToDestinationUnlocWhenEndLocationIsNull() throws Exception {
        // Given
        String payload = createPayloadWithoutEventLocation(SUBSCRIPTION_PRIMARY_KEY);
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .hashKey(SUBSCRIPTION_PRIMARY_KEY)
                .transportLegs(List.of(TransportLeg.builder()
                        .sequenceNumber("1")
                        .endLocation(null)
                        .build()))
                .destinationUNLOC("GBLON")
                .build();
        when(subscriptionDao.findBySubscriptionReference(SUBSCRIPTION_PRIMARY_KEY)).thenReturn(Optional.of(subscription));
        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey(CONTAINER_EVENT_ID);
        validatedEvent.setContainerEventSubmission(new ContainerEventSubmission());
        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);
        // When
        processor.transformAndProcess(payload, metaData);
        // Then
        verify(containerEventValidator).validate(submissionCaptor.capture());
        ContainerEventSubmission submission = submissionCaptor.getValue();
        assertThat(submission.getEventLocation()).isNotNull();
        assertThat(submission.getEventLocation().getIdentifierType()).isEqualTo(LocationIdentifierType.UNLOC);
        assertThat(submission.getEventLocation().getIdentifierValue()).isEqualTo("GBLON");
    }
    @Test
    @DisplayName("Should fall back to destinationUNLOC when last transport leg endLocation has blank identifierValue")
    void shouldFallBackToDestinationUnlocWhenEndLocationHasBlankIdentifier() throws Exception {
        // Given
        String payload = createPayloadWithoutEventLocation(SUBSCRIPTION_PRIMARY_KEY);
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .hashKey(SUBSCRIPTION_PRIMARY_KEY)
                .transportLegs(List.of(TransportLeg.builder()
                        .endLocation(com.inttra.mercury.cargo.visibility.model.Location.builder()
                                .identifierType(com.inttra.mercury.cargo.visibility.model.LocationIdentifierType.UNLOC)
                                .identifierValue("")
                                .city("Unknown")
                                .build())
                        .build()))
                .destinationUNLOC("JPTYO")
                .build();
        when(subscriptionDao.findBySubscriptionReference(SUBSCRIPTION_PRIMARY_KEY)).thenReturn(Optional.of(subscription));
        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey(CONTAINER_EVENT_ID);
        validatedEvent.setContainerEventSubmission(new ContainerEventSubmission());
        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);
        // When
        processor.transformAndProcess(payload, metaData);
        // Then
        verify(containerEventValidator).validate(submissionCaptor.capture());
        ContainerEventSubmission submission = submissionCaptor.getValue();
        assertThat(submission.getEventLocation()).isNotNull();
        assertThat(submission.getEventLocation().getIdentifierType()).isEqualTo(LocationIdentifierType.UNLOC);
        assertThat(submission.getEventLocation().getIdentifierValue()).isEqualTo("JPTYO");
    }
    @Test
    @DisplayName("Should not supplement eventLocation when both transportLegs and destinationUNLOC are absent")
    void shouldNotSupplementWhenBothTransportLegsAndDestinationUnlocAreAbsent() throws Exception {
        // Given
        String payload = createPayloadWithoutEventLocation(SUBSCRIPTION_PRIMARY_KEY);
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .hashKey(SUBSCRIPTION_PRIMARY_KEY)
                .transportLegs(null)
                .destinationUNLOC(null)
                .build();
        when(subscriptionDao.findBySubscriptionReference(SUBSCRIPTION_PRIMARY_KEY)).thenReturn(Optional.of(subscription));
        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey(CONTAINER_EVENT_ID);
        validatedEvent.setContainerEventSubmission(new ContainerEventSubmission());
        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);
        // When
        processor.transformAndProcess(payload, metaData);
        // Then
        verify(containerEventValidator).validate(submissionCaptor.capture());
        assertThat(submissionCaptor.getValue().getEventLocation()).isNull();
    }
    @Test
    @DisplayName("Should not supplement eventLocation when transportLegs fail and destinationUNLOC is blank")
    void shouldNotSupplementWhenTransportLegsFailAndDestinationUnlocIsBlank() throws Exception {
        // Given
        String payload = createPayloadWithoutEventLocation(SUBSCRIPTION_PRIMARY_KEY);
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .hashKey(SUBSCRIPTION_PRIMARY_KEY)
                .transportLegs(Collections.emptyList())
                .destinationUNLOC("  ")
                .build();
        when(subscriptionDao.findBySubscriptionReference(SUBSCRIPTION_PRIMARY_KEY)).thenReturn(Optional.of(subscription));
        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey(CONTAINER_EVENT_ID);
        validatedEvent.setContainerEventSubmission(new ContainerEventSubmission());
        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);
        // When
        processor.transformAndProcess(payload, metaData);
        // Then
        verify(containerEventValidator).validate(submissionCaptor.capture());
        assertThat(submissionCaptor.getValue().getEventLocation()).isNull();
    }
    @Test
    @DisplayName("Should prefer transport leg endLocation over destinationUNLOC when both present")
    void shouldPreferTransportLegOverDestinationUnloc() throws Exception {
        // Given
        String payload = createPayloadWithoutEventLocation(SUBSCRIPTION_PRIMARY_KEY);
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .hashKey(SUBSCRIPTION_PRIMARY_KEY)
                .transportLegs(List.of(TransportLeg.builder()
                        .endLocation(com.inttra.mercury.cargo.visibility.model.Location.builder()
                                .identifierType(com.inttra.mercury.cargo.visibility.model.LocationIdentifierType.UNLOC)
                                .identifierValue("DEHAM")
                                .city("Hamburg")
                                .build())
                        .build()))
                .destinationUNLOC("CNSHA")
                .build();
        when(subscriptionDao.findBySubscriptionReference(SUBSCRIPTION_PRIMARY_KEY)).thenReturn(Optional.of(subscription));
        ContainerEvent validatedEvent = new ContainerEvent();
        validatedEvent.setHashKey(CONTAINER_EVENT_ID);
        validatedEvent.setContainerEventSubmission(new ContainerEventSubmission());
        when(containerEventValidator.validate(any(ContainerEventSubmission.class))).thenReturn(validatedEvent);
        when(containerEventDao.save(any(ContainerEvent.class))).thenReturn(validatedEvent);
        // When
        processor.transformAndProcess(payload, metaData);
        // Then - transport leg DEHAM takes priority over destinationUNLOC CNSHA
        verify(containerEventValidator).validate(submissionCaptor.capture());
        ContainerEventSubmission submission = submissionCaptor.getValue();
        assertThat(submission.getEventLocation().getIdentifierValue()).isEqualTo("DEHAM");
        assertThat(submission.getEventLocation().getName()).isEqualTo("Hamburg");
    }
}
