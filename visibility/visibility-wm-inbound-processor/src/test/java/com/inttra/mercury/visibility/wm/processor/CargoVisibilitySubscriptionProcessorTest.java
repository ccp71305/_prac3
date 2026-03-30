package com.inttra.mercury.visibility.wm.processor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.cargo.visibility.model.CargoVisibilitySubscription;
import com.inttra.mercury.cargo.visibility.model.SubscriptionState;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.wm.dao.CargoVisibilitySubscriptionDao;
import com.inttra.mercury.visibility.wm.model.CargoVisibilityReference;
import com.inttra.mercury.visibility.wm.model.CargoVisibilitySubscriptionResponse;
import com.inttra.mercury.visibility.wm.model.WatermillMessageType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("CargoVisibilitySubscriptionProcessor Tests")
class CargoVisibilitySubscriptionProcessorTest {

    @Mock
    private CargoVisibilitySubscriptionDao subscriptionDao;

    private ObjectMapper objectMapper;

    private CargoVisibilitySubscriptionProcessor processor;

    private MetaData metaData;

    @Captor
    private ArgumentCaptor<CargoVisibilitySubscription> subscriptionCaptor;

    @BeforeEach
    void setUp() {
    objectMapper = new ObjectMapper();
    processor = new CargoVisibilitySubscriptionProcessor(objectMapper, subscriptionDao);
    metaData =  MetaData.parseJson("{}");
    }

    @Test
    @DisplayName("Should return correct message type")
    void shouldReturnCorrectMessageType() {
    // When
    WatermillMessageType messageType = processor.getMessageType();

    // Then
    assertThat(messageType).isEqualTo(WatermillMessageType.CARGO_VISIBILITY_SUBSCRIPTION);
    }

    @Test
    @DisplayName("Should process acknowledged subscription response successfully")
    void shouldProcessAcknowledgedSubscriptionSuccessfully() throws Exception {
        // Given
        String clientReference = "client-ref-123";
        String subscriptionReference = "sub-ref-456";
        String bookingNumber = "BOOK123456";

        CargoVisibilityReference reference = CargoVisibilityReference.builder()
                .referenceType("REFERENCE_TYPE_CARRIER_BOOKING_NUMBER")
                .referenceValue(bookingNumber)
                .build();

        CargoVisibilitySubscriptionResponse response = CargoVisibilitySubscriptionResponse.builder()
                .type("MESSAGE_TYPE_SUBSCRIPTION_RESPONSE_ACKNOWLEDGED")
                .clientReference(clientReference)
                .subscriptionReference(subscriptionReference)
                .carrierName("MAERSK")
                .carrierScac("MAEU")
                .references(Collections.singletonList(reference))
                .responseReason(new ArrayList<>())
                .build();

        String payload = objectMapper.writeValueAsString(response);

        CargoVisibilitySubscription existingSubscription = CargoVisibilitySubscription.builder()
                .hashKey(clientReference)
                .subscriptionReference("old-ref")
                .state(SubscriptionState.CANCELLED)
                .bookingNumber(bookingNumber)
                .build();

        when(subscriptionDao.findById(clientReference)).thenReturn(Optional.of(existingSubscription));

        // When
        Map<String, String> tokens = processor.transformAndProcess(payload, metaData);

        // Then
        verify(subscriptionDao).findById(clientReference);
        verify(subscriptionDao).save(subscriptionCaptor.capture());

        CargoVisibilitySubscription savedSubscription = subscriptionCaptor.getValue();
        assertThat(savedSubscription.getState()).isEqualTo(SubscriptionState.APPROVED);
        assertThat(savedSubscription.getModifiedOn()).isNotNull();
        assertThat(savedSubscription.getModifiedOn()).isCloseTo(new Date(), 1000L);

        assertThat(tokens)
                .containsEntry("messageType", WatermillMessageType.CARGO_VISIBILITY_SUBSCRIPTION.getDescription())
                .containsEntry("clientReference", clientReference)
                .containsEntry("subscriptionReference", subscriptionReference)
                .containsEntry(ProcessingConstants.CARRIER_BK_REF, bookingNumber);
    }

    @Test
    @DisplayName("Should process rejected subscription response successfully")
    void shouldProcessRejectedSubscriptionSuccessfully() throws Exception {
        // Given
        String clientReference = "client-ref-789";
        String subscriptionReference = "sub-ref-999";

        CargoVisibilitySubscriptionResponse response = CargoVisibilitySubscriptionResponse.builder()
                .type("MESSAGE_TYPE_SUBSCRIPTION_RESPONSE_REJECTED")
                .clientReference(clientReference)
                .subscriptionReference(subscriptionReference)
                .references(new ArrayList<>())
                .responseReason(new ArrayList<>())
                .build();

        String payload = objectMapper.writeValueAsString(response);

        CargoVisibilitySubscription existingSubscription = CargoVisibilitySubscription.builder()
                .hashKey(clientReference)
                .state(SubscriptionState.CANCELLED)
                .build();

        when(subscriptionDao.findById(clientReference)).thenReturn(Optional.of(existingSubscription));

        // When
        Map<String, String> tokens = processor.transformAndProcess(payload, metaData);

        // Then
        verify(subscriptionDao).save(subscriptionCaptor.capture());

        CargoVisibilitySubscription savedSubscription = subscriptionCaptor.getValue();
        assertThat(savedSubscription.getState()).isEqualTo(SubscriptionState.REJECTED);
        assertThat(savedSubscription.getModifiedOn()).isNotNull();

        assertThat(tokens)
                .containsEntry("messageType", WatermillMessageType.CARGO_VISIBILITY_SUBSCRIPTION.getDescription())
                .containsEntry("clientReference", clientReference)
                .containsEntry("subscriptionReference", subscriptionReference)
                .doesNotContainKey(ProcessingConstants.CARRIER_BK_REF);
    }

    @Test
    @DisplayName("Should process response with rejection reasons and set state to REJECTED")
    void shouldProcessResponseWithRejectionReasons() throws Exception {
        // Given
        String clientReference = "client-ref-reject";
        List<String> rejectionReasons = Arrays.asList("Invalid booking number", "Carrier not supported");

        CargoVisibilitySubscriptionResponse response = CargoVisibilitySubscriptionResponse.builder()
                .type("MESSAGE_TYPE_SUBSCRIPTION_RESPONSE_ACKNOWLEDGED")
                .clientReference(clientReference)
                .subscriptionReference("sub-ref-reject")
                .responseReason(rejectionReasons)
                .references(new ArrayList<>())
                .build();

        String payload = objectMapper.writeValueAsString(response);

        CargoVisibilitySubscription existingSubscription = CargoVisibilitySubscription.builder()
                .hashKey(clientReference)
                .state(SubscriptionState.CANCELLED)
                .build();

        when(subscriptionDao.findById(clientReference)).thenReturn(Optional.of(existingSubscription));

        // When
        Map<String, String> tokens = processor.transformAndProcess(payload, metaData);

        // Then
        verify(subscriptionDao).save(subscriptionCaptor.capture());

        CargoVisibilitySubscription savedSubscription = subscriptionCaptor.getValue();
        assertThat(savedSubscription.getState()).isEqualTo(SubscriptionState.REJECTED);
        assertThat(savedSubscription.getResponseReason()).isEqualTo(rejectionReasons);
        assertThat(savedSubscription.getModifiedOn()).isNotNull();

        assertThat(tokens)
                .containsEntry("clientReference", clientReference);
    }

    @Test
    @DisplayName("Should handle case when subscription is not found")
    void shouldHandleSubscriptionNotFound() throws Exception {
        // Given
        String clientReference = "non-existent-ref";

        CargoVisibilitySubscriptionResponse response = CargoVisibilitySubscriptionResponse.builder()
                .type("MESSAGE_TYPE_SUBSCRIPTION_RESPONSE_ACKNOWLEDGED")
                .clientReference(clientReference)
                .subscriptionReference("sub-ref")
                .references(new ArrayList<>())
                .responseReason(new ArrayList<>())
                .build();

        String payload = objectMapper.writeValueAsString(response);

        when(subscriptionDao.findById(clientReference)).thenReturn(Optional.empty());

        // When
        Map<String, String> tokens = processor.transformAndProcess(payload, metaData);

        // Then
        verify(subscriptionDao).findById(clientReference);
        verify(subscriptionDao, never()).save(any(CargoVisibilitySubscription.class));

        assertThat(tokens)
                .containsEntry("clientReference", clientReference);
    }

    @Test
    @DisplayName("Should handle null client reference by falling back to subscriptionReference lookup")
    void shouldHandleNullClientReference() throws Exception {
        // Given
        CargoVisibilitySubscriptionResponse response = CargoVisibilitySubscriptionResponse.builder()
                .type("MESSAGE_TYPE_SUBSCRIPTION_RESPONSE_ACKNOWLEDGED")
                .clientReference(null)
                .subscriptionReference("sub-ref")
                .references(new ArrayList<>())
                .responseReason(new ArrayList<>())
                .build();

        String payload = objectMapper.writeValueAsString(response);

        when(subscriptionDao.findBySubscriptionReference("sub-ref")).thenReturn(Optional.empty());

        // When
        Map<String, String> tokens = processor.transformAndProcess(payload, metaData);

        // Then
        verify(subscriptionDao, never()).findById(anyString());
        verify(subscriptionDao).findBySubscriptionReference("sub-ref");
        verify(subscriptionDao, never()).save(any(CargoVisibilitySubscription.class));

        assertThat(tokens)
                .containsEntry("messageType", WatermillMessageType.CARGO_VISIBILITY_SUBSCRIPTION.getDescription())
                .containsEntry("subscriptionReference", "sub-ref")
                .containsKey("clientReference");
    }

    @Test
    @DisplayName("Should handle null response")
    void shouldHandleNullResponse() throws Exception {
        // Given
        String payload = "null";

        // When
        Map<String, String> tokens = processor.transformAndProcess(payload, metaData);

        // Then
        verify(subscriptionDao, never()).findById(anyString());
        verify(subscriptionDao, never()).save(any(CargoVisibilitySubscription.class));

        assertThat(tokens).isEmpty();
    }

    @Test
    @DisplayName("Should extract booking number from references with correct type")
    void shouldExtractBookingNumberFromReferences() throws Exception {
        // Given
        String clientReference = "client-ref-booking";
        String bookingNumber = "TESTBOOK789";

        CargoVisibilityReference wrongTypeReference = CargoVisibilityReference.builder()
                .referenceType("REFERENCE_TYPE_CONTAINER_NUMBER")
                .referenceValue("CONTAINER123")
                .build();

        CargoVisibilityReference correctReference = CargoVisibilityReference.builder()
                .referenceType("REFERENCE_TYPE_CARRIER_BOOKING_NUMBER")
                .referenceValue(bookingNumber)
                .build();

        CargoVisibilitySubscriptionResponse response = CargoVisibilitySubscriptionResponse.builder()
                .type("MESSAGE_TYPE_SUBSCRIPTION_RESPONSE_ACKNOWLEDGED")
                .clientReference(clientReference)
                .subscriptionReference("sub-ref")
                .references(Arrays.asList(wrongTypeReference, correctReference))
                .responseReason(new ArrayList<>())
                .build();

        String payload = objectMapper.writeValueAsString(response);

        CargoVisibilitySubscription existingSubscription = CargoVisibilitySubscription.builder()
                .hashKey(clientReference)
                .state(SubscriptionState.CANCELLED)
                .build();

        when(subscriptionDao.findById(clientReference)).thenReturn(Optional.of(existingSubscription));

        // When
        Map<String, String> tokens = processor.transformAndProcess(payload, metaData);

        // Then
        assertThat(tokens)
                .containsEntry(ProcessingConstants.CARRIER_BK_REF, bookingNumber);
    }

    @Test
    @DisplayName("Should handle reference with null value")
    void shouldHandleReferenceWithNullValue() throws Exception {
        // Given
        String clientReference = "client-ref-null-booking";

        CargoVisibilityReference referenceWithNullValue = CargoVisibilityReference.builder()
                .referenceType("REFERENCE_TYPE_CARRIER_BOOKING_NUMBER")
                .referenceValue(null)
                .build();

        CargoVisibilitySubscriptionResponse response = CargoVisibilitySubscriptionResponse.builder()
                .type("MESSAGE_TYPE_SUBSCRIPTION_RESPONSE_ACKNOWLEDGED")
                .clientReference(clientReference)
                .subscriptionReference("sub-ref")
                .references(Collections.singletonList(referenceWithNullValue))
                .responseReason(new ArrayList<>())
                .build();

        String payload = objectMapper.writeValueAsString(response);

        CargoVisibilitySubscription existingSubscription = CargoVisibilitySubscription.builder()
                .hashKey(clientReference)
                .state(SubscriptionState.CANCELLED)
                .build();

        when(subscriptionDao.findById(clientReference)).thenReturn(Optional.of(existingSubscription));

        // When
        Map<String, String> tokens = processor.transformAndProcess(payload, metaData);

        // Then
        assertThat(tokens)
                .doesNotContainKey(ProcessingConstants.CARRIER_BK_REF);
    }

    @Test
    @DisplayName("Should handle case insensitive message type for ACKNOWLEDGED")
    void shouldHandleCaseInsensitiveAcknowledged() throws Exception {
        // Given
        String clientReference = "client-ref-case";

        CargoVisibilitySubscriptionResponse response = CargoVisibilitySubscriptionResponse.builder()
                .type("message_type_subscription_response_acknowledged") // lowercase
                .clientReference(clientReference)
                .subscriptionReference("sub-ref")
                .references(new ArrayList<>())
                .responseReason(new ArrayList<>())
                .build();

        String payload = objectMapper.writeValueAsString(response);

        CargoVisibilitySubscription existingSubscription = CargoVisibilitySubscription.builder()
                .hashKey(clientReference)
                .state(SubscriptionState.CANCELLED)
                .build();

        when(subscriptionDao.findById(clientReference)).thenReturn(Optional.of(existingSubscription));

        // When
        Map<String, String> tokens = processor.transformAndProcess(payload, metaData);

        // Then
        verify(subscriptionDao).save(subscriptionCaptor.capture());
        assertThat(subscriptionCaptor.getValue().getState()).isEqualTo(SubscriptionState.APPROVED);
    }

    @Test
    @DisplayName("Should handle case insensitive message type for REJECTED")
    void shouldHandleCaseInsensitiveRejected() throws Exception {
        // Given
        String clientReference = "client-ref-case-reject";

        CargoVisibilitySubscriptionResponse response = CargoVisibilitySubscriptionResponse.builder()
                .type("message_type_subscription_response_REJECTED") // mixed case
                .clientReference(clientReference)
                .subscriptionReference("sub-ref")
                .references(new ArrayList<>())
                .responseReason(new ArrayList<>())
                .build();

        String payload = objectMapper.writeValueAsString(response);

        CargoVisibilitySubscription existingSubscription = CargoVisibilitySubscription.builder()
                .hashKey(clientReference)
                .state(SubscriptionState.CANCELLED)
                .build();

        when(subscriptionDao.findById(clientReference)).thenReturn(Optional.of(existingSubscription));

        // When
        Map<String, String> tokens = processor.transformAndProcess(payload, metaData);

        // Then
        verify(subscriptionDao).save(subscriptionCaptor.capture());
        assertThat(subscriptionCaptor.getValue().getState()).isEqualTo(SubscriptionState.REJECTED);
    }

    @Test
    @DisplayName("Should handle unknown message type")
    void shouldHandleUnknownMessageType() throws Exception {
        // Given
        String clientReference = "client-ref-unknown";

        CargoVisibilitySubscriptionResponse response = CargoVisibilitySubscriptionResponse.builder()
                .type("UNKNOWN_MESSAGE_TYPE")
                .clientReference(clientReference)
                .subscriptionReference("sub-ref")
                .references(new ArrayList<>())
                .responseReason(new ArrayList<>())
                .build();

        String payload = objectMapper.writeValueAsString(response);

        CargoVisibilitySubscription existingSubscription = CargoVisibilitySubscription.builder()
                .hashKey(clientReference)
                .state(SubscriptionState.CANCELLED)
                .build();

        when(subscriptionDao.findById(clientReference)).thenReturn(Optional.of(existingSubscription));

        // When
        Map<String, String> tokens = processor.transformAndProcess(payload, metaData);

        // Then
        verify(subscriptionDao).save(subscriptionCaptor.capture());
        // Should remain in PENDING state since type doesn't match ACKNOWLEDGED or REJECTED
        assertThat(subscriptionCaptor.getValue().getState()).isEqualTo(SubscriptionState.CANCELLED);
    }

    @Test
    @DisplayName("Should handle invalid JSON payload")
    void shouldHandleInvalidJsonPayload() {
        // Given
        String invalidPayload = "{invalid json}";

        // When / Then
        assertThatThrownBy(() -> processor.transformAndProcess(invalidPayload, metaData))
                .isInstanceOf(Exception.class);

        verify(subscriptionDao, never()).save(any(CargoVisibilitySubscription.class));
    }

    @Test
    @DisplayName("Should handle empty references list")
    void shouldHandleEmptyReferencesList() throws Exception {
        // Given
        String clientReference = "client-ref-empty-refs";

        CargoVisibilitySubscriptionResponse response = CargoVisibilitySubscriptionResponse.builder()
                .type("MESSAGE_TYPE_SUBSCRIPTION_RESPONSE_ACKNOWLEDGED")
                .clientReference(clientReference)
                .subscriptionReference("sub-ref")
                .references(new ArrayList<>())
                .responseReason(new ArrayList<>())
                .build();

        String payload = objectMapper.writeValueAsString(response);

        CargoVisibilitySubscription existingSubscription = CargoVisibilitySubscription.builder()
                .hashKey(clientReference)
                .state(SubscriptionState.CANCELLED)
                .build();

        when(subscriptionDao.findById(clientReference)).thenReturn(Optional.of(existingSubscription));

        // When
        Map<String, String> tokens = processor.transformAndProcess(payload, metaData);

        // Then
        assertThat(tokens)
                .doesNotContainKey(ProcessingConstants.CARRIER_BK_REF)
                .containsEntry("clientReference", clientReference);
    }

    @Test
    @DisplayName("Should handle case insensitive reference type")
    void shouldHandleCaseInsensitiveReferenceType() throws Exception {
        // Given
        String clientReference = "client-ref-case-ref-type";
        String bookingNumber = "CASEBOOK123";

        CargoVisibilityReference reference = CargoVisibilityReference.builder()
                .referenceType("reference_type_carrier_booking_number") // lowercase
                .referenceValue(bookingNumber)
                .build();

        CargoVisibilitySubscriptionResponse response = CargoVisibilitySubscriptionResponse.builder()
                .type("MESSAGE_TYPE_SUBSCRIPTION_RESPONSE_ACKNOWLEDGED")
                .clientReference(clientReference)
                .subscriptionReference("sub-ref")
                .references(Collections.singletonList(reference))
                .responseReason(new ArrayList<>())
                .build();

        String payload = objectMapper.writeValueAsString(response);

        CargoVisibilitySubscription existingSubscription = CargoVisibilitySubscription.builder()
                .hashKey(clientReference)
                .state(SubscriptionState.CANCELLED)
                .build();

        when(subscriptionDao.findById(clientReference)).thenReturn(Optional.of(existingSubscription));

        // When
        Map<String, String> tokens = processor.transformAndProcess(payload, metaData);

        // Then
        assertThat(tokens)
                .containsEntry(ProcessingConstants.CARRIER_BK_REF, bookingNumber);
    }

    @Test
    @DisplayName("Should update subscription reference from response")
    void shouldUpdateSubscriptionReferenceFromResponse() throws Exception {
        // Given
        String clientReference = "client-ref-update";
        String existingSubRef = "existing-sub-ref-123";
        String newSubRef = "new-sub-ref-456";

        CargoVisibilitySubscriptionResponse response = CargoVisibilitySubscriptionResponse.builder()
                .type("MESSAGE_TYPE_SUBSCRIPTION_RESPONSE_ACKNOWLEDGED")
                .clientReference(clientReference)
                .subscriptionReference(newSubRef)
                .references(new ArrayList<>())
                .responseReason(new ArrayList<>())
                .build();

        String payload = objectMapper.writeValueAsString(response);

        CargoVisibilitySubscription existingSubscription = CargoVisibilitySubscription.builder()
                .hashKey(clientReference)
                .subscriptionReference(existingSubRef)
                .state(SubscriptionState.CANCELLED)
                .build();

        when(subscriptionDao.findById(clientReference)).thenReturn(Optional.of(existingSubscription));

        // When
        Map<String, String> tokens = processor.transformAndProcess(payload, metaData);

        // Then
        verify(subscriptionDao).save(subscriptionCaptor.capture());
        assertThat(subscriptionCaptor.getValue().getSubscriptionReference()).isEqualTo(newSubRef);
    }

    @Test
    @DisplayName("Should normalize subscription reference to lowercase when saving")
    void shouldNormalizeSubscriptionReferenceToLowercaseWhenSaving() throws Exception {
        // Given
        String clientReference = "client-ref-case-norm";
        String mixedCaseSubRef = "SUB-Ref-MiXeD-789";

        CargoVisibilitySubscriptionResponse response = CargoVisibilitySubscriptionResponse.builder()
                .type("MESSAGE_TYPE_SUBSCRIPTION_RESPONSE_ACKNOWLEDGED")
                .clientReference(clientReference)
                .subscriptionReference(mixedCaseSubRef)
                .references(new ArrayList<>())
                .responseReason(new ArrayList<>())
                .build();

        String payload = objectMapper.writeValueAsString(response);

        CargoVisibilitySubscription existingSubscription = CargoVisibilitySubscription.builder()
                .hashKey(clientReference)
                .subscriptionReference("old-ref")
                .state(SubscriptionState.CANCELLED)
                .build();

        when(subscriptionDao.findById(clientReference)).thenReturn(Optional.of(existingSubscription));

        // When
        Map<String, String> tokens = processor.transformAndProcess(payload, metaData);

        // Then
        verify(subscriptionDao).save(subscriptionCaptor.capture());
        assertThat(subscriptionCaptor.getValue().getSubscriptionReference())
                .isEqualTo("sub-ref-mixed-789")
                .isEqualTo(mixedCaseSubRef.toLowerCase());
    }

    @Test
    @DisplayName("Should fall back to subscriptionReference lookup when clientReference is empty string")
    void shouldFallBackToSubscriptionReferenceWhenClientReferenceIsEmptyString() throws Exception {
        // Given
        String subscriptionReference = "sub-ref-fallback-empty";

        CargoVisibilitySubscriptionResponse response = CargoVisibilitySubscriptionResponse.builder()
                .type("MESSAGE_TYPE_SUBSCRIPTION_RESPONSE_ACKNOWLEDGED")
                .clientReference("")
                .subscriptionReference(subscriptionReference)
                .references(new ArrayList<>())
                .responseReason(new ArrayList<>())
                .build();

        String payload = objectMapper.writeValueAsString(response);

        when(subscriptionDao.findBySubscriptionReference(subscriptionReference)).thenReturn(Optional.empty());

        // When
        Map<String, String> tokens = processor.transformAndProcess(payload, metaData);

        // Then
        verify(subscriptionDao, never()).findById(anyString());
        verify(subscriptionDao).findBySubscriptionReference(subscriptionReference);
        verify(subscriptionDao, never()).save(any(CargoVisibilitySubscription.class));

        assertThat(tokens)
                .containsEntry("subscriptionReference", subscriptionReference)
                .containsEntry("clientReference", "");
    }

    @Test
    @DisplayName("Should fall back to subscriptionReference lookup when clientReference is whitespace only")
    void shouldFallBackToSubscriptionReferenceWhenClientReferenceIsWhitespace() throws Exception {
        // Given
        String subscriptionReference = "sub-ref-fallback-ws";

        CargoVisibilitySubscriptionResponse response = CargoVisibilitySubscriptionResponse.builder()
                .type("MESSAGE_TYPE_SUBSCRIPTION_RESPONSE_ACKNOWLEDGED")
                .clientReference("   ")
                .subscriptionReference(subscriptionReference)
                .references(new ArrayList<>())
                .responseReason(new ArrayList<>())
                .build();

        String payload = objectMapper.writeValueAsString(response);

        when(subscriptionDao.findBySubscriptionReference(subscriptionReference)).thenReturn(Optional.empty());

        // When
        Map<String, String> tokens = processor.transformAndProcess(payload, metaData);

        // Then
        verify(subscriptionDao, never()).findById(anyString());
        verify(subscriptionDao).findBySubscriptionReference(subscriptionReference);
        verify(subscriptionDao, never()).save(any(CargoVisibilitySubscription.class));

        assertThat(tokens)
                .containsEntry("subscriptionReference", subscriptionReference);
    }

    @Test
    @DisplayName("Should find and update subscription via subscriptionReference when clientReference is empty")
    void shouldFindAndUpdateSubscriptionViaSubscriptionReferenceWhenClientRefEmpty() throws Exception {
        // Given
        String subscriptionReference = "sub-ref-found";

        CargoVisibilitySubscriptionResponse response = CargoVisibilitySubscriptionResponse.builder()
                .type("MESSAGE_TYPE_SUBSCRIPTION_RESPONSE_ACKNOWLEDGED")
                .clientReference("")
                .subscriptionReference(subscriptionReference)
                .references(new ArrayList<>())
                .responseReason(new ArrayList<>())
                .build();

        String payload = objectMapper.writeValueAsString(response);

        CargoVisibilitySubscription existingSubscription = CargoVisibilitySubscription.builder()
                .hashKey("hash-key-found")
                .subscriptionReference("old-sub-ref")
                .state(SubscriptionState.CANCELLED)
                .build();

        when(subscriptionDao.findBySubscriptionReference(subscriptionReference))
                .thenReturn(Optional.of(existingSubscription));

        // When
        Map<String, String> tokens = processor.transformAndProcess(payload, metaData);

        // Then
        verify(subscriptionDao, never()).findById(anyString());
        verify(subscriptionDao).findBySubscriptionReference(subscriptionReference);
        verify(subscriptionDao).save(subscriptionCaptor.capture());

        CargoVisibilitySubscription savedSubscription = subscriptionCaptor.getValue();
        assertThat(savedSubscription.getState()).isEqualTo(SubscriptionState.APPROVED);
        assertThat(savedSubscription.getSubscriptionReference()).isEqualTo(subscriptionReference.toLowerCase());
        assertThat(savedSubscription.getModifiedOn()).isNotNull();

        assertThat(tokens)
                .containsEntry("subscriptionReference", subscriptionReference);
    }

    @Test
    @DisplayName("Should not perform any lookup when both clientReference and subscriptionReference are blank")
    void shouldNotPerformAnyLookupWhenBothRefsAreBlank() throws Exception {
        // Given
        CargoVisibilitySubscriptionResponse response = CargoVisibilitySubscriptionResponse.builder()
                .type("MESSAGE_TYPE_SUBSCRIPTION_RESPONSE_ACKNOWLEDGED")
                .clientReference("")
                .subscriptionReference("")
                .references(new ArrayList<>())
                .responseReason(new ArrayList<>())
                .build();

        String payload = objectMapper.writeValueAsString(response);

        // When
        Map<String, String> tokens = processor.transformAndProcess(payload, metaData);

        // Then
        verify(subscriptionDao, never()).findById(anyString());
        verify(subscriptionDao, never()).findBySubscriptionReference(anyString());
        verify(subscriptionDao, never()).save(any(CargoVisibilitySubscription.class));

        assertThat(tokens)
                .containsEntry("clientReference", "")
                .containsEntry("subscriptionReference", "");
    }

    @Test
    @DisplayName("Should not perform any lookup when both clientReference and subscriptionReference are null")
    void shouldNotPerformAnyLookupWhenBothRefsAreNull() throws Exception {
        // Given
        CargoVisibilitySubscriptionResponse response = CargoVisibilitySubscriptionResponse.builder()
                .type("MESSAGE_TYPE_SUBSCRIPTION_RESPONSE_ACKNOWLEDGED")
                .clientReference(null)
                .subscriptionReference(null)
                .references(new ArrayList<>())
                .responseReason(new ArrayList<>())
                .build();

        String payload = objectMapper.writeValueAsString(response);

        // When
        Map<String, String> tokens = processor.transformAndProcess(payload, metaData);

        // Then
        verify(subscriptionDao, never()).findById(anyString());
        verify(subscriptionDao, never()).findBySubscriptionReference(anyString());
        verify(subscriptionDao, never()).save(any(CargoVisibilitySubscription.class));
    }
}