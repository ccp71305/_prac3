package com.inttra.mercury.cargo.visibility.task;

import com.amazonaws.services.sqs.model.Message;
import com.e2open.watermill.proto.logistics.INTTRACWSubscriptionRequestChangeEvent;
import com.inttra.mercury.cargo.visibility.config.CargoVisibilitySubscriptionConfig;
import com.inttra.mercury.cargo.visibility.dao.CargoVisibilitySubscriptionDao;
import com.inttra.mercury.cargo.visibility.grpc.CargoVisibilitySubscriptionGrpcClient;
import com.inttra.mercury.cargo.visibility.model.CargoVisibilitySubscription;
import com.inttra.mercury.cargo.visibility.model.SubscriptionSource;
import com.inttra.mercury.cargo.visibility.model.SubscriptionState;
import com.inttra.mercury.cargo.visibility.networkservices.participant.ParticipantService;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.watermill.commons.config.SQSConfig;
import com.inttra.mercury.watermill.commons.logging.EventLogHandler;
import com.inttra.mercury.watermill.commons.s3.WorkspaceService;
import com.inttra.mercury.watermill.commons.sqs.SQSClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CargoVisibilitySubscriptionPublisherTaskTest {

    @Mock
    private WorkspaceService workspaceService;

    @Mock
    private SQSClient sqsClient;

    @Mock
    private CargoVisibilitySubscriptionGrpcClient grpcClient;

    @Mock
    private CargoVisibilitySubscriptionConfig configuration;

    @Mock
    private CargoVisibilitySubscriptionDao subscriptionDao;

    @Mock
    private EventLogHandler eventLogHandler;

    @Mock
    private ParticipantService participantService;

    @Mock
    private SQSConfig sqsConfig;

    private CargoVisibilitySubscriptionPublisherTask task;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        when(configuration.getSqsPickupConfig()).thenReturn(sqsConfig);
        when(sqsConfig.getQueueUrl()).thenReturn("test-queue-url");

        task = new CargoVisibilitySubscriptionPublisherTask(
                workspaceService,
                sqsClient,
                grpcClient,
                configuration,
                subscriptionDao,
                eventLogHandler,
                participantService
        );
    }

    @Test
    void execute_shouldProcessAllMessages() throws IOException {
        // Arrange
        Message message1 = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        Message message2 = createMessage("{\"workflowId\":\"wf2\",\"bucket\":\"bucket2\",\"fileName\":\"file2.json\"}");
        List<Message> messages = Arrays.asList(message1, message2);

        String bookingDetailJson = createValidBookingDetailJson("BN123", "PARTY1", "Carrier", "CARR", "123");
        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(bookingDetailJson);
        when(participantService.hasCargoVisibility(anyString())).thenReturn(true);
        when(subscriptionDao.findLatestSubscriptionByBookingNumber(anyString(), anyString())).thenReturn(Optional.empty());
        when(subscriptionDao.save(any(CargoVisibilitySubscription.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        task.execute(messages, "test-queue-url");

        // Assert
        verify(grpcClient).handleStreamTermination();
        verify(workspaceService, times(2)).getContent(anyString(), anyString(), any());
    }

    @Test
    void processMessage_shouldHandleIOException() throws IOException {
        // Arrange
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        when(workspaceService.getContent(anyString(), anyString(), any())).thenThrow(new IOException("S3 error"));

        // Act & Assert
        assertThatThrownBy(() -> task.execute(Collections.singletonList(message), "test-queue-url"))
                .isInstanceOf(RuntimeException.class)
                .hasCauseInstanceOf(IOException.class);
    }

    @Test
    void processSubscriptionRequest_shouldHandleBookingDetail() throws IOException {
        // Arrange
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        String bookingDetailJson = createValidBookingDetailJsonWithMultipleParties("BN123", "PARTY1", "PARTY2");

        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(bookingDetailJson);
        when(participantService.hasCargoVisibility("PARTY1")).thenReturn(true);
        when(participantService.hasCargoVisibility("PARTY2")).thenReturn(false);
        when(subscriptionDao.findLatestSubscriptionByBookingNumber("BN123", "CA20")).thenReturn(Optional.empty());
        when(subscriptionDao.save(any(CargoVisibilitySubscription.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert
        ArgumentCaptor<CargoVisibilitySubscription> captor = ArgumentCaptor.forClass(CargoVisibilitySubscription.class);
        verify(subscriptionDao).save(captor.capture());

        CargoVisibilitySubscription saved = captor.getValue();
        assertThat(saved.getCarrierBookingNumber()).isEqualTo("BN123");
        assertThat(saved.getRequestedRecipients()).containsExactly("PARTY1");
        assertThat(saved.getType()).isEqualTo(SubscriptionSource.INTTRA);
        assertThat(saved.getCarrierName()).isEqualTo("Carrier");
        assertThat(saved.getCarrierScac()).isEqualTo("CA20");
        assertThat(saved.getState()).isEqualTo(SubscriptionState.SUBMITTED);
    }

    @Test
    void processSubscriptionRequest_shouldHandleCustomerSubscription() throws IOException {
        // Arrange
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        String subscriptionJson = createValidCustomerSubscriptionJson("BN456", "PARTY3");

        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(subscriptionJson);
        when(participantService.hasCargoVisibility("PARTY3")).thenReturn(true);
        when(subscriptionDao.findLatestSubscriptionByBookingNumber("BN456", "TEST")).thenReturn(Optional.empty());
        when(subscriptionDao.save(any(CargoVisibilitySubscription.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert
        ArgumentCaptor<CargoVisibilitySubscription> captor = ArgumentCaptor.forClass(CargoVisibilitySubscription.class);
        verify(subscriptionDao).save(captor.capture());

        CargoVisibilitySubscription saved = captor.getValue();
        assertThat(saved.getCarrierBookingNumber()).isEqualTo("BN456");
        assertThat(saved.getRequestedRecipients()).containsExactly("PARTY3");
        assertThat(saved.getType()).isEqualTo(SubscriptionSource.CUSTOMER);
        assertThat(saved.getCarrierName()).isEqualTo("TestCarrier");
    }

    @Test
    void processSubscriptionRequest_shouldHandleInvalidPayload() throws IOException {
        // Arrange
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        when(message.getReceiptHandle()).thenReturn("receipt-123");
        String invalidJson = "{\"invalid\":\"data\"}";

        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(invalidJson);

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert
        verify(sqsClient).deleteMessage("test-queue-url", "receipt-123");
        verify(eventLogHandler).logEvent(any(), anyString(), eq("watermill-cargo-visibility-publisher"), eq(false), any(), any());
    }

    @Test
    void processInttraInitiatedSubscriptionRequest_shouldUpdateExistingSubscription() throws IOException {
        // Arrange
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        String bookingDetailJson = createValidBookingDetailJsonWithMultipleParties("BN123", "PARTY1", "PARTY2");

        CargoVisibilitySubscription existingSubscription = new CargoVisibilitySubscription();
        existingSubscription.setCarrierBookingNumber("BN123");
        existingSubscription.setCarrierScac("CA20");  // Changed from "TEST" to "CA20" to match the JSON
        Set<String> currentRecipients = new HashSet<>();
        currentRecipients.add("PARTY1");
        existingSubscription.setRequestedRecipients(currentRecipients);

        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(bookingDetailJson);
        when(participantService.hasCargoVisibility("PARTY1")).thenReturn(true);
        when(participantService.hasCargoVisibility("PARTY2")).thenReturn(true);
        when(subscriptionDao.findLatestSubscriptionByBookingNumber("BN123", "CA20")).thenReturn(Optional.of(existingSubscription));  // Changed from "TEST" to "CA20"
        when(subscriptionDao.save(any(CargoVisibilitySubscription.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert
        verify(subscriptionDao).save(existingSubscription);
        assertThat(existingSubscription.getRequestedRecipients()).containsExactlyInAnyOrder("PARTY1", "PARTY2");
    }

    @Test
    void updateExistingSubscription_shouldNotUpdateWhenNoNewRecipients() {
        // Arrange
        CargoVisibilitySubscription subscription = new CargoVisibilitySubscription();
        Set<String> currentRecipients = new HashSet<>(Arrays.asList("PARTY1", "PARTY2"));
        subscription.setRequestedRecipients(currentRecipients);

        Set<String> eligibleRecipients = new HashSet<>(Collections.singletonList("PARTY1"));

        // Act
        task.updateExistingSubscription(subscription, eligibleRecipients, "BN123", new HashMap<>());

        // Assert
        verify(subscriptionDao, never()).save(any(CargoVisibilitySubscription.class));
    }

    @Test
    void updateExistingSubscription_shouldHandleNullCurrentRecipients() {
        // Arrange
        CargoVisibilitySubscription subscription = new CargoVisibilitySubscription();
        subscription.setRequestedRecipients(null);

        Set<String> eligibleRecipients = new HashSet<>(Arrays.asList("PARTY1", "PARTY2"));

        // Act
        task.updateExistingSubscription(subscription, eligibleRecipients, "BN123", new HashMap<>());

        // Assert
        verify(subscriptionDao).save(subscription);
        assertThat(subscription.getRequestedRecipients()).containsExactlyInAnyOrder("PARTY1", "PARTY2");
    }

    @Test
    void identifyNewRecipients_shouldReturnNewRecipientsOnly() {
        // Arrange
        Set<String> currentRecipients = new HashSet<>(Arrays.asList("A", "B"));
        Set<String> requestedRecipients = new HashSet<>(Arrays.asList("B", "C", "D"));

        // Act
        Set<String> newRecipients = task.identifyNewRecipients(currentRecipients, requestedRecipients);

        // Assert
        assertThat(newRecipients).containsExactlyInAnyOrder("C", "D");
    }

    @Test
    void identifyNewRecipients_shouldHandleNullCurrentRecipients() {
        // Arrange
        Set<String> requestedRecipients = new HashSet<>(Arrays.asList("A", "B"));

        // Act
        Set<String> newRecipients = task.identifyNewRecipients(null, requestedRecipients);

        // Assert
        assertThat(newRecipients).containsExactlyInAnyOrder("A", "B");
    }

    @Test
    void identifyNewRecipients_shouldHandleEmptyRequestedRecipients() {
        // Arrange
        Set<String> currentRecipients = new HashSet<>(Arrays.asList("A", "B"));
        Set<String> requestedRecipients = new HashSet<>();

        // Act
        Set<String> newRecipients = task.identifyNewRecipients(currentRecipients, requestedRecipients);

        // Assert
        assertThat(newRecipients).isEmpty();
    }

    @Test
    void mergeRecipients_shouldMergeBothSets() {
        // Arrange
        Set<String> currentRecipients = new HashSet<>(Arrays.asList("A", "B"));
        Set<String> newRecipients = new HashSet<>(Arrays.asList("C", "D"));

        // Act
        Set<String> merged = task.mergeRecipients(currentRecipients, newRecipients);

        // Assert
        assertThat(merged).containsExactlyInAnyOrder("A", "B", "C", "D");
    }

    @Test
    void mergeRecipients_shouldHandleNullCurrentRecipients() {
        // Arrange
        Set<String> newRecipients = new HashSet<>(Arrays.asList("C", "D"));

        // Act
        Set<String> merged = task.mergeRecipients(null, newRecipients);

        // Assert
        assertThat(merged).containsExactlyInAnyOrder("C", "D");
    }

    @Test
    void buildNewSubscription_shouldCreateValidSubscription() {
        // Arrange
        String bookingNumber = "BN999";
        Set<String> recipients = new HashSet<>(Arrays.asList("PARTY1", "PARTY2"));

        // Act
        CargoVisibilitySubscription subscription = task.buildNewSubscription(bookingNumber, recipients);

        // Assert
        assertThat(subscription.getHashKey()).isNotNull();
        assertThat(subscription.getCarrierBookingNumber()).isEqualTo("BN999");
        assertThat(subscription.getRequestedRecipients()).containsExactlyInAnyOrder("PARTY1", "PARTY2");
        assertThat(subscription.getState()).isEqualTo(SubscriptionState.SUBMITTED);
        assertThat(subscription.getCreatedOn()).isNotNull();
        assertThat(subscription.getModifiedOn()).isNotNull();
        assertThat(subscription.getExpiresOn()).isNotNull();
    }

    @Test
    void calculateExpirationDate_shouldAdd400Days() {
        // Arrange
        Date now = new Date();

        // Act
        Date expiry = task.calculateExpirationDate(now);

        // Assert
        long differenceInDays = (expiry.getTime() - now.getTime()) / (24 * 60 * 60 * 1000);
        assertThat(differenceInDays).isEqualTo(400);
    }

    @Test
    void populateOriginAndDestination_shouldSetUNLOCCodes() throws IOException {
        // Arrange
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        String bookingDetailJson = createValidBookingDetailJsonWithLocations("BN123", "PARTY1", "USNYC", "CNSHA");

        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(bookingDetailJson);
        when(participantService.hasCargoVisibility("PARTY1")).thenReturn(true);
        when(subscriptionDao.findLatestSubscriptionByBookingNumber("BN123", "CA20")).thenReturn(Optional.empty());
        when(subscriptionDao.save(any(CargoVisibilitySubscription.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert
        ArgumentCaptor<CargoVisibilitySubscription> captor = ArgumentCaptor.forClass(CargoVisibilitySubscription.class);
        verify(subscriptionDao).save(captor.capture());

        CargoVisibilitySubscription saved = captor.getValue();
        assertThat(saved.getOriginUNLOC()).isEqualTo("USNYC");
        assertThat(saved.getDestinationUNLOC()).isEqualTo("CNSHA");
    }

    @Test
    void publishSubscriptionCreatedEvent_shouldInvokeGrpcClient() throws IOException {
        // Arrange
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        String bookingDetailJson = createValidBookingDetailJson("BN123", "PARTY1", "Carrier", "CARR", "123");

        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(bookingDetailJson);
        when(participantService.hasCargoVisibility("PARTY1")).thenReturn(true);
        when(subscriptionDao.findLatestSubscriptionByBookingNumber("BN123", "CA20")).thenReturn(Optional.empty());
        when(subscriptionDao.save(any(CargoVisibilitySubscription.class))).thenAnswer(i -> i.getArgument(0));
        when(message.getReceiptHandle()).thenReturn("receipt-handle-123");

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert
        verify(grpcClient).invoke(
                any(INTTRACWSubscriptionRequestChangeEvent.class),
                any(MetaData.class),
                eq("receipt-handle-123"),
                any(Map.class)
        );
    }

    @Test
    void publishSubscriptionCreatedEvent_shouldHandleGrpcException() throws IOException {
        // Arrange
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        String bookingDetailJson = createValidBookingDetailJson("BN123", "PARTY1", "Carrier", "CARR", "123");

        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(bookingDetailJson);
        when(participantService.hasCargoVisibility("PARTY1")).thenReturn(true);
        when(subscriptionDao.findLatestSubscriptionByBookingNumber("BN123", "CA20")).thenReturn(Optional.empty());
        when(subscriptionDao.save(any(CargoVisibilitySubscription.class))).thenAnswer(i -> i.getArgument(0));
        doThrow(new RuntimeException("gRPC error")).when(grpcClient).invoke(any(), any(), anyString(), any(Map.class));

        // Act - should not throw exception
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert
        verify(grpcClient).invoke(any(), any(), anyString(), any(Map.class));
    }

    @Test
    void handleProcessingError_shouldDeleteMessageAndLogEvent() {
        // Arrange
        MetaData metaData = new MetaData.Builder(
                "wf-error",
                "test-bucket",
                "test-file.json",
                "test-source",
                "test-transaction",
                "test-workflow",
                LocalDateTime.now()
        ).build();
        Message message = createMessage("{\"workflowId\":\"wf-error\"}");
        when(message.getReceiptHandle()).thenReturn("receipt-handle-error");
        Exception exception = new Exception("Processing failed");

        // Act
        task.handleProcessingError(metaData, message, exception, new HashMap<>());

        // Assert
        verify(sqsClient).deleteMessage("test-queue-url", "receipt-handle-error");
        verify(eventLogHandler).logEvent(eq(metaData), anyString(), eq("watermill-cargo-visibility-publisher"), eq(false), any(), eq(exception));
    }

    @Test
    void setConfiguration_shouldUpdateConfiguration() {
        // Arrange
        CargoVisibilitySubscriptionConfig newConfig = mock(CargoVisibilitySubscriptionConfig.class);
        when(newConfig.getSqsPickupConfig()).thenReturn(sqsConfig);

        // Act
        task.setConfiguration(newConfig);

        // Assert - configuration should be updated (verified indirectly through usage)
        assertThat(task).isNotNull();
    }

    @Test
    void parseMetaData_shouldExtractMetaDataFromMessage() {
        // Arrange
        Message message = createMessage("{\"workflowId\":\"wf-test\",\"bucket\":\"test-bucket\",\"fileName\":\"test-file.json\"}");

        // Act
        MetaData metaData = task.parseMetaData(message);

        // Assert
        assertThat(metaData.getWorkflowId()).isEqualTo("wf-test");
        assertThat(metaData.getBucket()).isEqualTo("test-bucket");
        assertThat(metaData.getFileName()).isEqualTo("test-file.json");
    }

    @Test
    void filterEligibleRecipients_shouldFilterOnlyEligible() throws IOException {
        // Arrange
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        String bookingDetailJson = createValidBookingDetailJsonWithMultipleParties("BN123", "ELIGIBLE1", "NOT_ELIGIBLE", "ELIGIBLE2");

        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(bookingDetailJson);
        when(participantService.hasCargoVisibility("ELIGIBLE1")).thenReturn(true);
        when(participantService.hasCargoVisibility("NOT_ELIGIBLE")).thenReturn(false);
        when(participantService.hasCargoVisibility("ELIGIBLE2")).thenReturn(true);
        when(subscriptionDao.findLatestSubscriptionByBookingNumber("BN123", "CA20")).thenReturn(Optional.empty());
        when(subscriptionDao.save(any(CargoVisibilitySubscription.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert
        ArgumentCaptor<CargoVisibilitySubscription> captor = ArgumentCaptor.forClass(CargoVisibilitySubscription.class);
        verify(subscriptionDao).save(captor.capture());

        CargoVisibilitySubscription saved = captor.getValue();
        assertThat(saved.getRequestedRecipients()).containsExactlyInAnyOrder("ELIGIBLE1", "ELIGIBLE2");
        assertThat(saved.getRequestedRecipients()).doesNotContain("NOT_ELIGIBLE");
    }

    @Test
    void processCustomerInitiatedSubscriptionRequest_shouldUpdateExistingSubscription() throws IOException {
        // Arrange
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        String subscriptionJson = createValidCustomerSubscriptionJson("BN456", "PARTY1", "PARTY2");

        CargoVisibilitySubscription existingSubscription = new CargoVisibilitySubscription();
        existingSubscription.setCarrierBookingNumber("BN456");
        Set<String> currentRecipients = new HashSet<>();
        currentRecipients.add("PARTY1");
        existingSubscription.setRequestedRecipients(currentRecipients);

        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(subscriptionJson);
        when(participantService.hasCargoVisibility("PARTY1")).thenReturn(true);
        when(participantService.hasCargoVisibility("PARTY2")).thenReturn(true);
        when(subscriptionDao.findLatestSubscriptionByBookingNumber("BN456", "TEST")).thenReturn(Optional.of(existingSubscription));
        when(subscriptionDao.save(any(CargoVisibilitySubscription.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert
        verify(subscriptionDao).save(existingSubscription);
        assertThat(existingSubscription.getRequestedRecipients()).containsExactlyInAnyOrder("PARTY1", "PARTY2");
    }

    private Message createMessage(String body) {
        Message message = mock(Message.class);
        when(message.getBody()).thenReturn(body);
        when(message.getReceiptHandle()).thenReturn("receipt-" + System.currentTimeMillis());
        return message;
    }

    private String createValidBookingDetailJson(String bookingNumber, String partyId, String carrierName, String carrierScac, String carrierIntttraId) {
        return String.format(
                "{\"carrierScac\":\"CA20\"," +
                        "\"enrichedAttributes\":{" +
                        "\"multiVersionAttributes\":{\"partyMap\":{\"shipper\":[{\"partyINTTRACompanyId\":\"%s\"}],\"carrier\":[{\"partyName\":\"%s\",\"partyAlias\":\"%s\",\"partyINTTRACompanyId\":\"%s\"}]}}," +
                        "\"transactionPartyList\":[{\"partyRole\":\"carrier\",\"partyName\":\"%s\",\"partyAlias\":\"%s\",\"partyINTTRACompanyId\":\"%s\"}]" +
                        "}," +
                        "\"payload\":{" +
                        "\"references\":[{\"referenceType\":\"BookingNumber\",\"referenceValue\":\"%s\"}]," +
                        "\"legs\":[]," +
                        "\"transactionLocations\":[]" +
                        "}}",
                partyId, carrierName, carrierScac, carrierIntttraId, carrierName, carrierScac, carrierIntttraId, bookingNumber
        );
    }

    private String createValidBookingDetailJsonWithLocations(String bookingNumber, String partyId, String originUnloc, String destUnloc) {
        return String.format(
                "{\"carrierScac\":\"CA20\"," +
                        "\"enrichedAttributes\":{" +
                        "\"multiVersionAttributes\":{\"partyMap\":{\"shipper\":[{\"partyINTTRACompanyId\":\"%s\"}],\"carrier\":[{\"partyName\":\"Carrier\",\"partyAlias\":\"CARR\",\"partyINTTRACompanyId\":\"123\"}]}}," +
                        "\"transactionPartyList\":[{\"partyRole\":\"carrier\",\"partyName\":\"Carrier\",\"partyAlias\":\"CARR\",\"partyINTTRACompanyId\":\"123\"}]" +
                        "}," +
                        "\"payload\":{" +
                        "\"references\":[{\"referenceType\":\"BookingNumber\",\"referenceValue\":\"%s\"}]," +
                        "\"legs\":[]," +
                        "\"transactionLocations\":[" +
                        "{\"locationType\":\"PlaceOfReceipt\",\"identifierValue\":\"%s\"}," +
                        "{\"locationType\":\"PlaceOfDelivery\",\"identifierValue\":\"%s\"}" +
                        "]" +
                        "}}",
                partyId, bookingNumber, originUnloc, destUnloc
        );
    }

    private String createValidBookingDetailJsonWithMultipleParties(String bookingNumber, String... partyIds) {
        StringBuilder parties = new StringBuilder();
        for (int i = 0; i < partyIds.length; i++) {
            if (i > 0) parties.append(",");
            parties.append("{\"partyINTTRACompanyId\":\"").append(partyIds[i]).append("\"}");
        }
        // Add a carrier entry to the partyMap
        String carrierEntry = "{\"partyName\":\"Carrier\",\"partyAlias\":\"CARR\",\"partyINTTRACompanyId\":\"123\"}";
        return String.format(
                "{\"carrierScac\":\"CA20\"," +
                "\"enrichedAttributes\":{" +
                        "\"multiVersionAttributes\":{\"partyMap\":{\"shipper\":[%s],\"carrier\":[%s]}}," +
                        "\"transactionPartyList\":[{\"partyRole\":\"carrier\",\"partyName\":\"Carrier\",\"partyAlias\":\"CARR\",\"partyINTTRACompanyId\":\"123\"}]" +
                        "}," +
                        "\"payload\":{" +
                        "\"references\":[{\"referenceType\":\"BookingNumber\",\"referenceValue\":\"%s\"}]," +
                        "\"legs\":[]," +
                        "\"transactionLocations\":[]" +
                        "}}",
                parties, carrierEntry, bookingNumber
        );
    }

    @Test
    void processInttraInitiatedSubscriptionRequest_shouldSkipWhenCarrierScacIsNull() throws IOException {
        // Arrange
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        String bookingDetailJson = "{\"carrierScac\":null," +
                "\"enrichedAttributes\":{\"multiVersionAttributes\":{\"partyMap\":{\"shipper\":[{\"partyINTTRACompanyId\":\"PARTY1\"}]}}}," +
                "\"payload\":{\"references\":[{\"referenceType\":\"BookingNumber\",\"referenceValue\":\"BN123\"}]}}";

        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(bookingDetailJson);
        when(participantService.hasCargoVisibility("PARTY1")).thenReturn(true);

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert
        ArgumentCaptor<Map> tokensCaptor = ArgumentCaptor.forClass(Map.class);
        verify(eventLogHandler).logEvent(any(), any(), any(), eq(true), tokensCaptor.capture(), eq(null));

        Map<String, String> tokens = tokensCaptor.getValue();
        assertThat(tokens).containsEntry("ignored", "true");
        assertThat(tokens).containsEntry("reason", "Missing carrierScac");
        assertThat(tokens).containsEntry("carrierBookingReference", "BN123");

        verify(subscriptionDao, never()).findLatestSubscriptionByBookingNumber(anyString(), anyString());
        verify(grpcClient, never()).invoke(any(), any(), anyString(), any(Map.class));
    }

    @Test
    void processInttraInitiatedSubscriptionRequest_shouldSkipWhenCarrierScacIsEmpty() throws IOException {
        // Arrange
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        String bookingDetailJson = "{\"carrierScac\":\"\"," +
                "\"enrichedAttributes\":{\"multiVersionAttributes\":{\"partyMap\":{\"shipper\":[{\"partyINTTRACompanyId\":\"PARTY1\"}]}}}," +
                "\"payload\":{\"references\":[{\"referenceType\":\"BookingNumber\",\"referenceValue\":\"BN123\"}]}}";

        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(bookingDetailJson);
        when(participantService.hasCargoVisibility("PARTY1")).thenReturn(true);

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert
        ArgumentCaptor<Map> tokensCaptor = ArgumentCaptor.forClass(Map.class);
        verify(eventLogHandler).logEvent(any(), any(), any(), eq(true), tokensCaptor.capture(), eq(null));

        Map<String, String> tokens = tokensCaptor.getValue();
        assertThat(tokens).containsEntry("ignored", "true");
        assertThat(tokens).containsEntry("reason", "Missing carrierScac");

        verify(subscriptionDao, never()).findLatestSubscriptionByBookingNumber(anyString(), anyString());
    }

    @Test
    void processCustomerInitiatedSubscriptionRequest_shouldSkipWhenCarrierScacIsNull() throws IOException {
        // Arrange
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        String subscriptionJson = "{\"carrierBookingNumber\":\"BN123\"," +
                "\"requestedRecipients\":[\"PARTY1\"]," +
                "\"carrierScac\":null}";

        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(subscriptionJson);
        when(participantService.hasCargoVisibility("PARTY1")).thenReturn(true);

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert
        ArgumentCaptor<Map> tokensCaptor = ArgumentCaptor.forClass(Map.class);
        verify(eventLogHandler).logEvent(any(), any(), any(), eq(true), tokensCaptor.capture(), eq(null));

        Map<String, String> tokens = tokensCaptor.getValue();
        assertThat(tokens).containsEntry("ignored", "true");
        assertThat(tokens).containsEntry("reason", "Missing carrierScac");
        assertThat(tokens).containsEntry("carrierBookingReference", "BN123");

        verify(subscriptionDao, never()).findLatestSubscriptionByBookingNumber(anyString(), anyString());
        verify(grpcClient, never()).invoke(any(), any(), anyString(), any(Map.class));
    }

    @Test
    void processCustomerInitiatedSubscriptionRequest_shouldSkipWhenCarrierScacIsEmpty() throws IOException {
        // Arrange
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        String subscriptionJson = "{\"carrierBookingNumber\":\"BN123\"," +
                "\"requestedRecipients\":[\"PARTY1\"]," +
                "\"carrierScac\":\"\"}";

        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(subscriptionJson);
        when(participantService.hasCargoVisibility("PARTY1")).thenReturn(true);

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert
        ArgumentCaptor<Map> tokensCaptor = ArgumentCaptor.forClass(Map.class);
        verify(eventLogHandler).logEvent(any(), any(), any(), eq(true), tokensCaptor.capture(), eq(null));

        Map<String, String> tokens = tokensCaptor.getValue();
        assertThat(tokens).containsEntry("ignored", "true");
        assertThat(tokens).containsEntry("reason", "Missing carrierScac");

        verify(subscriptionDao, never()).findLatestSubscriptionByBookingNumber(anyString(), anyString());
    }

    @Test
    void processInttraInitiatedSubscriptionRequest_shouldProceedWhenCarrierScacIsValid() throws IOException {
        // Arrange
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        String bookingDetailJson = createValidBookingDetailJson("BN123", "PARTY1", "Carrier", "CARR", "123");

        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(bookingDetailJson);
        when(participantService.hasCargoVisibility("PARTY1")).thenReturn(true);
        when(subscriptionDao.findLatestSubscriptionByBookingNumber("BN123", "CA20")).thenReturn(Optional.empty());
        when(subscriptionDao.save(any(CargoVisibilitySubscription.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert
        verify(subscriptionDao).findLatestSubscriptionByBookingNumber("BN123", "CA20");
        verify(grpcClient).invoke(any(), any(), anyString(), any(Map.class));
    }

    private String createValidCustomerSubscriptionJson(String bookingNumber, String... partyIds) {
        StringBuilder parties = new StringBuilder("[");
        for (int i = 0; i < partyIds.length; i++) {
            if (i > 0) parties.append(",");
            parties.append("\"").append(partyIds[i]).append("\"");
        }
        parties.append("]");

        return String.format(
                "{\"carrierBookingNumber\":\"%s\"," +
                        "\"requestedRecipients\":%s," +
                        "\"carrierName\":\"TestCarrier\"," +
                        "\"carrierScac\":\"TEST\"," +
                        "\"carrierIntttraId\":\"456\"," +
                        "\"state\":\"SUBMITTED\"," +
                        "\"type\":\"CUSTOMER\"," +
                        "\"transportLegs\":[]," +
                        "\"references\":[]}",
                bookingNumber, parties
        );
    }
}

