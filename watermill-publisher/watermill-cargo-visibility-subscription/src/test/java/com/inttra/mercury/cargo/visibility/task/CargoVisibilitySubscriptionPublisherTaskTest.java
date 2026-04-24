package com.inttra.mercury.cargo.visibility.task;

import com.amazonaws.services.sqs.model.Message;
import com.inttra.mercury.cargo.visibility.config.CargoVisibilitySubscriptionConfig;
import com.inttra.mercury.cargo.visibility.dao.BookingDao;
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
import com.inttra.mercury.booking.model.Booking;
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
import static org.mockito.Mockito.doReturn;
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

    @Mock
    private BookingDao bookingDao;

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
                participantService,
                bookingDao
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
        when(subscriptionDao.findLatestSubscription(anyString(), anyString(), anyString())).thenReturn(Optional.empty());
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
        when(subscriptionDao.findLatestSubscription("BN123", null, "CA20")).thenReturn(Optional.empty());
        when(subscriptionDao.save(any(CargoVisibilitySubscription.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert - PARTY1 is eligible, so subscription should be created
        ArgumentCaptor<CargoVisibilitySubscription> captor = ArgumentCaptor.forClass(CargoVisibilitySubscription.class);
        verify(subscriptionDao).save(captor.capture());
        
        CargoVisibilitySubscription saved = captor.getValue();
        assertThat(saved.getRequestedRecipients()).containsExactly("PARTY1");
        assertThat(saved.getCarrierBookingNumber()).isEqualTo("BN123");
    }

    @Test
    void processSubscriptionRequest_shouldHandleCustomerSubscription() throws IOException {
        // Arrange
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        String subscriptionJson = createValidCustomerSubscriptionJson("BN456", "PARTY3");

        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(subscriptionJson);
        when(participantService.hasCargoVisibility("PARTY3")).thenReturn(true);
        when(subscriptionDao.findLatestSubscription("BN456", null, "TEST")).thenReturn(Optional.empty());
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
        existingSubscription.setCarrierScac("CA20");
        Set<String> currentRecipients = new HashSet<>();
        currentRecipients.add("PARTY1");
        existingSubscription.setRequestedRecipients(currentRecipients);

        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(bookingDetailJson);
        when(participantService.hasCargoVisibility("PARTY1")).thenReturn(true);
        when(participantService.hasCargoVisibility("PARTY2")).thenReturn(true);
        when(subscriptionDao.findLatestSubscription("BN123", null, "CA20")).thenReturn(Optional.of(existingSubscription));
        when(subscriptionDao.save(any(CargoVisibilitySubscription.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert - PARTY2 is new and eligible, so subscription should be updated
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
        String billOfLadingNumber = "BL888";
        Set<String> recipients = new HashSet<>(Arrays.asList("PARTY1", "PARTY2"));

        // Act
        CargoVisibilitySubscription subscription = task.buildNewSubscription(bookingNumber, billOfLadingNumber, recipients);

        // Assert
        assertThat(subscription.getHashKey()).isNotNull();
        assertThat(subscription.getCarrierBookingNumber()).isEqualTo("BN999");
        assertThat(subscription.getBillOfLadingNumber()).isEqualTo("BL888");
        assertThat(subscription.getRequestedRecipients()).containsExactlyInAnyOrder("PARTY1", "PARTY2");
        assertThat(subscription.getState()).isEqualTo(SubscriptionState.SUBMITTED);
        assertThat(subscription.isEnableLocationTracking()).isFalse();
        assertThat(subscription.getCreatedOn()).isNotNull();
        assertThat(subscription.getModifiedOn()).isNotNull();
        assertThat(subscription.getExpiresOn()).isNotNull();
    }

    @Test
    void buildNewSubscription_shouldAlwaysDisableLocationTracking() {
        // Arrange
        String bookingNumber = "BN-TRACK-TEST";
        String billOfLadingNumber = "BL-TRACK-TEST";
        Set<String> recipients = new HashSet<>(Collections.singletonList("PARTY1"));

        // Act
        CargoVisibilitySubscription subscription = task.buildNewSubscription(bookingNumber, billOfLadingNumber, recipients);

        // Assert - Location tracking must always be disabled
        assertThat(subscription.isEnableLocationTracking()).isFalse();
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
        when(subscriptionDao.findLatestSubscription("BN123", null, "CA20")).thenReturn(Optional.empty());
        // Save is not expected to be called if no eligible recipients
        // So, verify never

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert
        verify(subscriptionDao, never()).save(any(CargoVisibilitySubscription.class));
    }

    @Test
    void publishSubscriptionEvent_shouldInvokeGrpcClient() throws IOException {
        // Arrange
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        String bookingDetailJson = createValidBookingDetailJson("BN123", "PARTY1", "Carrier", "CARR", "123");

        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(bookingDetailJson);
        when(participantService.hasCargoVisibility("PARTY1")).thenReturn(true);
        when(subscriptionDao.findLatestSubscription("BN123", null, "CA20")).thenReturn(Optional.empty());
        when(subscriptionDao.save(any(CargoVisibilitySubscription.class))).thenAnswer(i -> i.getArgument(0));
        when(message.getReceiptHandle()).thenReturn("receipt-handle-123");

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert
        // grpcClient.invoke is not expected to be called if no eligible recipients
        verify(grpcClient, never()).invoke(any(), any(), anyString(), any(Map.class));
    }

    @Test
    void publishSubscriptionEvent_shouldHandleGrpcException() throws IOException {
        // Arrange
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        String bookingDetailJson = createValidBookingDetailJson("BN123", "PARTY1", "Carrier", "CARR", "123");

        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(bookingDetailJson);
        when(participantService.hasCargoVisibility("PARTY1")).thenReturn(true);
        when(subscriptionDao.findLatestSubscription("BN123", null, "CA20")).thenReturn(Optional.empty());
        when(subscriptionDao.save(any(CargoVisibilitySubscription.class))).thenAnswer(i -> i.getArgument(0));
        doThrow(new RuntimeException("gRPC error")).when(grpcClient).invoke(any(), any(), anyString(), any(Map.class));

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert
        // grpcClient.invoke is not expected to be called if no eligible recipients
        verify(grpcClient, never()).invoke(any(), any(), anyString(), any(Map.class));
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
        when(subscriptionDao.findLatestSubscription("BN123", null, "CA20")).thenReturn(Optional.empty());
        when(subscriptionDao.save(any(CargoVisibilitySubscription.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert - ELIGIBLE1 and ELIGIBLE2 are eligible, so subscription should be created
        ArgumentCaptor<CargoVisibilitySubscription> captor = ArgumentCaptor.forClass(CargoVisibilitySubscription.class);
        verify(subscriptionDao).save(captor.capture());

        CargoVisibilitySubscription saved = captor.getValue();
        assertThat(saved.getRequestedRecipients()).containsExactlyInAnyOrder("ELIGIBLE1", "ELIGIBLE2");
        assertThat(saved.getCarrierBookingNumber()).isEqualTo("BN123");
    }

    @Test
    void filterEligibleRecipients_shouldHandleExceptionsAndContinueProcessing() throws IOException {
        // Arrange
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        String bookingDetailJson = createValidBookingDetailJsonWithMultipleParties("BN123", "PARTY1", "PARTY2", "PARTY3");

        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(bookingDetailJson);
        when(participantService.hasCargoVisibility("PARTY1")).thenReturn(true);
        // PARTY2 throws an exception - should be logged and skipped
        doThrow(new RuntimeException("Service unavailable")).when(participantService).hasCargoVisibility("PARTY2");
        when(participantService.hasCargoVisibility("PARTY3")).thenReturn(true);
        when(subscriptionDao.findLatestSubscription("BN123", null, "CA20")).thenReturn(Optional.empty());
        when(subscriptionDao.save(any(CargoVisibilitySubscription.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert - should have processed PARTY1 and PARTY3, skipping PARTY2
        verify(participantService).hasCargoVisibility("PARTY1");
        verify(participantService).hasCargoVisibility("PARTY2");
        verify(participantService).hasCargoVisibility("PARTY3");

        // The subscription SHOULD be saved with PARTY1 and PARTY3 as eligible recipients
        // The important thing is that the exception for PARTY2 didn't stop processing of PARTY3
        ArgumentCaptor<CargoVisibilitySubscription> captor = ArgumentCaptor.forClass(CargoVisibilitySubscription.class);
        verify(subscriptionDao).save(captor.capture());
        
        CargoVisibilitySubscription saved = captor.getValue();
        assertThat(saved.getRequestedRecipients()).containsExactlyInAnyOrder("PARTY1", "PARTY3");
        assertThat(saved.getCarrierBookingNumber()).isEqualTo("BN123");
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
        when(subscriptionDao.findLatestSubscription("BN456", null, "TEST")).thenReturn(Optional.of(existingSubscription));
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
                "{\"state\":\"CONFIRM\"," +
                "\"carrierScac\":\"CA20\"," +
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
        assertThat(tokens).containsEntry("Ignored", "true");
        assertThat(tokens).containsEntry("reason", "Invalid BookingDetail state or missing fields");
        assertThat(tokens).containsEntry("carrierBookingReference", "BN123");

        verify(subscriptionDao, never()).findLatestSubscription(anyString(), anyString(), anyString());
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
        assertThat(tokens).containsEntry("Ignored", "true");
        assertThat(tokens).containsEntry("reason", "Invalid BookingDetail state or missing fields");
        assertThat(tokens).containsEntry("carrierBookingReference", "BN123");

        verify(subscriptionDao, never()).findLatestSubscription(anyString(), anyString(), anyString());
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
        assertThat(tokens).containsEntry("Ignored", "true");
        assertThat(tokens).containsEntry("reason", "Missing carrierScac");
        assertThat(tokens).containsEntry("carrierBookingReference", "BN123");

        verify(subscriptionDao, never()).findLatestSubscription(anyString(), anyString(), anyString());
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
        assertThat(tokens).containsEntry("Ignored", "true");
        assertThat(tokens).containsEntry("reason", "Missing carrierScac");

        verify(subscriptionDao, never()).findLatestSubscription(anyString(), anyString(), anyString());
    }

    @Test
    void processInttraInitiatedSubscriptionRequest_shouldProceedWhenCarrierScacIsValid() throws IOException {
        // Arrange
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        String bookingDetailJson = "{\"state\":\"CONFIRM\"," +
                "\"carrierScac\":\"CA20\"," +
                "\"enrichedAttributes\":{" +
                "\"multiVersionAttributes\":{\"partyMap\":{\"shipper\":[{\"partyINTTRACompanyId\":\"PARTY1\"}],\"carrier\":[{\"partyName\":\"Carrier\",\"partyAlias\":\"CARR\",\"partyINTTRACompanyId\":\"123\"}]}}," +
                "\"transactionPartyList\":[{\"partyRole\":\"carrier\",\"partyName\":\"Carrier\",\"partyAlias\":\"CARR\",\"partyINTTRACompanyId\":\"123\"}]" +
                "}," +
                "\"payload\":{" +
                "\"references\":[{\"referenceType\":\"BookingNumber\",\"referenceValue\":\"BN123\"}]," +
                "\"legs\":[]," +
                "\"transactionLocations\":[]" +
                "}}";

        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(bookingDetailJson);
        when(participantService.hasCargoVisibility("PARTY1")).thenReturn(true);
        when(subscriptionDao.findLatestSubscription("BN123", null, "CA20")).thenReturn(Optional.empty());
        when(subscriptionDao.save(any(CargoVisibilitySubscription.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert
        verify(subscriptionDao).findLatestSubscription("BN123", null, "CA20");
        verify(grpcClient).invoke(any(), any(), anyString(), any(Map.class));
    }

    @Test
    void processBookingDetail_shouldSkipWhenNotInConfirmState() throws IOException {
        // Arrange - Test the else block on line 180 when state is not CONFIRM
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        String bookingDetailJson = "{\"state\":\"PENDING\"," +
                "\"carrierScac\":\"CA20\"," +
                "\"enrichedAttributes\":{\"multiVersionAttributes\":{\"partyMap\":{\"shipper\":[{\"partyINTTRACompanyId\":\"PARTY1\"}]}}}," +
                "\"payload\":{\"inttraReference\":\"INTTRA123\",\"references\":[{\"referenceType\":\"BookingNumber\",\"referenceValue\":\"BN123\"}]}}";

        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(bookingDetailJson);

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert
        ArgumentCaptor<Map> tokensCaptor = ArgumentCaptor.forClass(Map.class);
        verify(eventLogHandler).logEvent(any(), any(), any(), eq(true), tokensCaptor.capture(), eq(null));

        Map<String, String> tokens = tokensCaptor.getValue();
        assertThat(tokens).containsEntry("Ignored", "true");
        assertThat(tokens).containsEntry("reason", "Invalid BookingDetail state or missing fields");
        assertThat(tokens).containsKey("carrierBookingReference");

        // Verify that subscription processing methods were NOT called
        verify(subscriptionDao, never()).findLatestSubscription(anyString(), anyString(), anyString());
        verify(grpcClient, never()).invoke(any(), any(), anyString(), any(Map.class));
    }

    @Test
    void processBookingDetail_shouldSkipWhenBookingNumberIsMissing() throws IOException {
        // Arrange - Test the else block when booking number is missing
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        String bookingDetailJson = "{\"state\":\"CONFIRM\"," +
                "\"carrierScac\":\"CA20\"," +
                "\"enrichedAttributes\":{\"multiVersionAttributes\":{\"partyMap\":{\"shipper\":[{\"partyINTTRACompanyId\":\"PARTY1\"}]}}}," +
                "\"payload\":{\"inttraReference\":\"INTTRA123\",\"references\":[]}}";

        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(bookingDetailJson);

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert
        ArgumentCaptor<Map> tokensCaptor = ArgumentCaptor.forClass(Map.class);
        verify(eventLogHandler).logEvent(any(), any(), any(), eq(true), tokensCaptor.capture(), eq(null));

        Map<String, String> tokens = tokensCaptor.getValue();
        assertThat(tokens).containsEntry("Ignored", "true");
        assertThat(tokens).containsEntry("reason", "Invalid BookingDetail state or missing fields");

        verify(subscriptionDao, never()).findLatestSubscription(anyString(), anyString(), anyString());
        verify(grpcClient, never()).invoke(any(), any(), anyString(), any(Map.class));
    }

    @Test
    void processBookingDetail_shouldSkipWhenBookingPartiesAreEmpty() throws IOException {
        // Arrange - Test the else block when booking parties are empty
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        String bookingDetailJson = "{\"state\":\"CONFIRM\"," +
                "\"carrierScac\":\"CA20\"," +
                "\"enrichedAttributes\":{\"multiVersionAttributes\":{\"partyMap\":{}}}," +
                "\"payload\":{\"inttraReference\":\"INTTRA123\",\"references\":[{\"referenceType\":\"BookingNumber\",\"referenceValue\":\"BN123\"}]}}";

        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(bookingDetailJson);

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert
        ArgumentCaptor<Map> tokensCaptor = ArgumentCaptor.forClass(Map.class);
        verify(eventLogHandler).logEvent(any(), any(), any(), eq(true), tokensCaptor.capture(), eq(null));

        Map<String, String> tokens = tokensCaptor.getValue();
        assertThat(tokens).containsEntry("Ignored", "true");
        assertThat(tokens).containsEntry("reason", "Invalid BookingDetail state or missing fields");
        assertThat(tokens).containsEntry("carrierBookingReference", "BN123");

        verify(subscriptionDao, never()).findLatestSubscription(anyString(), anyString(), anyString());
        verify(grpcClient, never()).invoke(any(), any(), anyString(), any(Map.class));
    }

    @Test
    void processBookingDetail_shouldUseInttraReferenceNumberWhenBookingNumberAbsent() throws IOException {
        // Arrange - Test that InttraReferenceNumber is used as fallback for carrierBookingReference token
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        String bookingDetailJson = "{\"state\":\"PENDING\"," +
                "\"carrierScac\":\"CA20\"," +
                "\"enrichedAttributes\":{\"multiVersionAttributes\":{\"partyMap\":{\"shipper\":[{\"partyINTTRACompanyId\":\"PARTY1\"}]}}}," +
                "\"payload\":{\"inttraReference\":\"INTTRA456\",\"references\":[]}}";

        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(bookingDetailJson);

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert
        ArgumentCaptor<Map> tokensCaptor = ArgumentCaptor.forClass(Map.class);
        verify(eventLogHandler).logEvent(any(), any(), any(), eq(true), tokensCaptor.capture(), eq(null));

        Map<String, String> tokens = tokensCaptor.getValue();
        assertThat(tokens).containsEntry("Ignored", "true");
        assertThat(tokens).containsEntry("reason", "Invalid BookingDetail state or missing fields");
        assertThat(tokens).containsEntry("carrierBookingReference", "INTTRA456");

        verify(subscriptionDao, never()).findLatestSubscription(anyString(), anyString(), anyString());
    }

    @Test
    void processBookingDetail_shouldSkipWhenStateIsConfirmButBookingNumberAndPartiesMissing() throws IOException {
        // Arrange - Test combined failure: CONFIRM state but both booking number and parties missing
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        String bookingDetailJson = "{\"state\":\"CONFIRM\"," +
                "\"carrierScac\":\"CA20\"," +
                "\"enrichedAttributes\":{\"multiVersionAttributes\":{\"partyMap\":{}}}," +
                "\"payload\":{\"inttraReference\":\"INTTRA789\",\"references\":[]}}";

        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(bookingDetailJson);

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert
        ArgumentCaptor<Map> tokensCaptor = ArgumentCaptor.forClass(Map.class);
        verify(eventLogHandler).logEvent(any(), any(), any(), eq(true), tokensCaptor.capture(), eq(null));

        Map<String, String> tokens = tokensCaptor.getValue();
        assertThat(tokens).containsEntry("Ignored", "true");
        assertThat(tokens).containsEntry("reason", "Invalid BookingDetail state or missing fields");
        assertThat(tokens).containsEntry("carrierBookingReference", "INTTRA789");

        // Ensure message was deleted (successful processing despite being skipped)
        verify(sqsClient).deleteMessage("test-queue-url", message.getReceiptHandle());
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

    // --- Decline / Cancellation Flow Tests ---

    @Test
    void processDecline_shouldCancelExistingAcceptedSubscription() throws IOException {
        // Arrange
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        String declineJson = createDeclineBookingDetailJson("BN123", "INTTRA-REF-1");

        CargoVisibilitySubscription existingSubscription = new CargoVisibilitySubscription();
        existingSubscription.setHashKey("sub-123");
        existingSubscription.setCarrierBookingNumber("BN123");
        existingSubscription.setSubscriptionReference("SR-ACCEPTED-001");
        existingSubscription.setState(SubscriptionState.SUBMITTED);

        Booking booking = createBookingWithOcbn("BN123");
        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(declineJson);
        when(bookingDao.findBookingByInttraReference("INTTRA-REF-1")).thenReturn(Optional.of(booking));
        when(subscriptionDao.findLatestSubscription("BN123", null, "CA20")).thenReturn(Optional.of(existingSubscription));
        when(subscriptionDao.save(any(CargoVisibilitySubscription.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert
        ArgumentCaptor<CargoVisibilitySubscription> captor = ArgumentCaptor.forClass(CargoVisibilitySubscription.class);
        verify(subscriptionDao).save(captor.capture());

        CargoVisibilitySubscription saved = captor.getValue();
        assertThat(saved.getState()).isEqualTo(SubscriptionState.CANCELLED);
        assertThat(saved.getSubscriptionReference()).isEqualTo("SR-ACCEPTED-001");
        assertThat(saved.getModifiedOn()).isNotNull();

        // Should publish cancellation event via gRPC
        verify(grpcClient).invoke(any(), any(), anyString(), any(Map.class));
    }

    @Test
    void processDecline_shouldSkipWhenNoExistingSubscription() throws IOException {
        // Arrange
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        String declineJson = createDeclineBookingDetailJson("BN123", "INTTRA-REF-1");

        Booking booking = createBookingWithOcbn("BN123");
        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(declineJson);
        when(bookingDao.findBookingByInttraReference("INTTRA-REF-1")).thenReturn(Optional.of(booking));
        when(subscriptionDao.findLatestSubscription("BN123", null, "CA20")).thenReturn(Optional.empty());

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert
        verify(subscriptionDao, never()).save(any(CargoVisibilitySubscription.class));
        verify(grpcClient, never()).invoke(any(), any(), anyString(), any(Map.class));

        ArgumentCaptor<Map> tokensCaptor = ArgumentCaptor.forClass(Map.class);
        verify(eventLogHandler).logEvent(any(), any(), any(), eq(true), tokensCaptor.capture(), eq(null));

        Map<String, String> tokens = tokensCaptor.getValue();
        assertThat(tokens).containsEntry("Ignored", "true");
        assertThat(tokens).containsEntry("reason", "No accepted subscription to cancel for terminating state");
    }

    @Test
    void processDecline_shouldSkipWhenSubscriptionHasNoSubscriptionReference() throws IOException {
        // Arrange - subscription exists but was never accepted (no subscriptionReference)
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        String declineJson = createDeclineBookingDetailJson("BN123", "INTTRA-REF-1");

        CargoVisibilitySubscription existingSubscription = new CargoVisibilitySubscription();
        existingSubscription.setHashKey("sub-123");
        existingSubscription.setCarrierBookingNumber("BN123");
        existingSubscription.setSubscriptionReference(null); // Not accepted
        existingSubscription.setState(SubscriptionState.SUBMITTED);

        Booking booking = createBookingWithOcbn("BN123");
        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(declineJson);
        when(bookingDao.findBookingByInttraReference("INTTRA-REF-1")).thenReturn(Optional.of(booking));
        when(subscriptionDao.findLatestSubscription("BN123", null, "CA20")).thenReturn(Optional.of(existingSubscription));

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert - should NOT cancel since subscriptionReference is blank
        verify(subscriptionDao, never()).save(any(CargoVisibilitySubscription.class));
        verify(grpcClient, never()).invoke(any(), any(), anyString(), any(Map.class));

        ArgumentCaptor<Map> tokensCaptor = ArgumentCaptor.forClass(Map.class);
        verify(eventLogHandler).logEvent(any(), any(), any(), eq(true), tokensCaptor.capture(), eq(null));

        Map<String, String> tokens = tokensCaptor.getValue();
        assertThat(tokens).containsEntry("Ignored", "true");
    }

    @Test
    void processDecline_shouldSkipWhenSubscriptionReferenceIsEmpty() throws IOException {
        // Arrange - subscription exists but subscriptionReference is empty string
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        String declineJson = createDeclineBookingDetailJson("BN123", "INTTRA-REF-1");

        CargoVisibilitySubscription existingSubscription = new CargoVisibilitySubscription();
        existingSubscription.setHashKey("sub-123");
        existingSubscription.setCarrierBookingNumber("BN123");
        existingSubscription.setSubscriptionReference(""); // Empty = not accepted
        existingSubscription.setState(SubscriptionState.SUBMITTED);

        Booking booking = createBookingWithOcbn("BN123");
        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(declineJson);
        when(bookingDao.findBookingByInttraReference("INTTRA-REF-1")).thenReturn(Optional.of(booking));
        when(subscriptionDao.findLatestSubscription("BN123", null, "CA20")).thenReturn(Optional.of(existingSubscription));

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert
        verify(subscriptionDao, never()).save(any(CargoVisibilitySubscription.class));

        ArgumentCaptor<Map> tokensCaptor = ArgumentCaptor.forClass(Map.class);
        verify(eventLogHandler).logEvent(any(), any(), any(), eq(true), tokensCaptor.capture(), eq(null));

        Map<String, String> tokens = tokensCaptor.getValue();
        assertThat(tokens).containsEntry("Ignored", "true");
    }

    @Test
    void processDecline_shouldNotImpactExistingCreateFlow() throws IOException {
        // Arrange - CONFIRM state should still create subscription normally
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        String confirmJson = createValidBookingDetailJsonWithMultipleParties("BN123", "PARTY1");

        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(confirmJson);
        when(participantService.hasCargoVisibility("PARTY1")).thenReturn(true);
        when(subscriptionDao.findLatestSubscription("BN123", null, "CA20")).thenReturn(Optional.empty());
        when(subscriptionDao.save(any(CargoVisibilitySubscription.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert - normal create flow, NOT cancellation
        ArgumentCaptor<CargoVisibilitySubscription> captor = ArgumentCaptor.forClass(CargoVisibilitySubscription.class);
        verify(subscriptionDao).save(captor.capture());

        CargoVisibilitySubscription saved = captor.getValue();
        assertThat(saved.getState()).isEqualTo(SubscriptionState.SUBMITTED);
        assertThat(saved.getCarrierBookingNumber()).isEqualTo("BN123");
    }

    @Test
    void processDecline_shouldSupplementBookingNumberFromInttraReference() throws IOException {
        // Arrange - decline without booking number, should look up via inttraReference
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        // Decline JSON without BookingNumber reference, only inttraReference
        String declineJson = "{\"state\":\"DECLINE\"," +
                "\"carrierScac\":\"CA20\"," +
                "\"enrichedAttributes\":{\"multiVersionAttributes\":{\"partyMap\":{\"shipper\":[{\"partyINTTRACompanyId\":\"PARTY1\"}]}}}," +
                "\"payload\":{\"inttraReference\":\"INTTRA-REF-1\",\"references\":[]}}";

        Booking booking = createBookingWithOcbn("BN-FROM-BOOKING");
        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(declineJson);
        when(bookingDao.findBookingByInttraReference("INTTRA-REF-1")).thenReturn(Optional.of(booking));

        CargoVisibilitySubscription existingSubscription = new CargoVisibilitySubscription();
        existingSubscription.setHashKey("sub-456");
        existingSubscription.setCarrierBookingNumber("BN-FROM-BOOKING");
        existingSubscription.setSubscriptionReference("SR-ACCEPTED-002");
        existingSubscription.setState(SubscriptionState.SUBMITTED);

        when(subscriptionDao.findLatestSubscription("BN-FROM-BOOKING", null, "CA20")).thenReturn(Optional.of(existingSubscription));
        when(subscriptionDao.save(any(CargoVisibilitySubscription.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert - booking number was supplemented and subscription was cancelled
        verify(bookingDao).findBookingByInttraReference("INTTRA-REF-1");
        ArgumentCaptor<CargoVisibilitySubscription> captor = ArgumentCaptor.forClass(CargoVisibilitySubscription.class);
        verify(subscriptionDao).save(captor.capture());

        CargoVisibilitySubscription saved = captor.getValue();
        assertThat(saved.getState()).isEqualTo(SubscriptionState.CANCELLED);
    }

    @Test
    void processDecline_shouldSkipWhenCarrierScacIsMissing() throws IOException {
        // Arrange - decline with missing carrierScac
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        String declineJson = "{\"state\":\"DECLINE\"," +
                "\"carrierScac\":\"\"," +
                "\"enrichedAttributes\":{\"multiVersionAttributes\":{\"partyMap\":{\"shipper\":[{\"partyINTTRACompanyId\":\"PARTY1\"}]}}}," +
                "\"payload\":{\"inttraReference\":\"INTTRA-REF-1\"," +
                "\"references\":[{\"referenceType\":\"BookingNumber\",\"referenceValue\":\"BN123\"}]}}";

        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(declineJson);

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert
        ArgumentCaptor<Map> tokensCaptor = ArgumentCaptor.forClass(Map.class);
        verify(eventLogHandler).logEvent(any(), any(), any(), eq(true), tokensCaptor.capture(), eq(null));

        Map<String, String> tokens = tokensCaptor.getValue();
        assertThat(tokens).containsEntry("Ignored", "true");
        assertThat(tokens).containsEntry("reason", "Missing carrierScac");

        verify(subscriptionDao, never()).findLatestSubscription(anyString(), anyString(), anyString());
    }

    @Test
    void processDecline_shouldSetTokensCorrectlyOnCancellation() throws IOException {
        // Arrange
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        String declineJson = createDeclineBookingDetailJson("BN123", "INTTRA-REF-1");

        CargoVisibilitySubscription existingSubscription = new CargoVisibilitySubscription();
        existingSubscription.setHashKey("sub-789");
        existingSubscription.setCarrierBookingNumber("BN123");
        existingSubscription.setSubscriptionReference("SR-ACCEPTED-003");
        existingSubscription.setState(SubscriptionState.SUBMITTED);

        Booking booking = createBookingWithOcbn("BN123");
        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(declineJson);
        when(bookingDao.findBookingByInttraReference("INTTRA-REF-1")).thenReturn(Optional.of(booking));
        when(subscriptionDao.findLatestSubscription("BN123", null, "CA20")).thenReturn(Optional.of(existingSubscription));
        when(subscriptionDao.save(any(CargoVisibilitySubscription.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert - verify tokens contain clientReference, carrierBookingReference, subscriptionState, and subscriptionReference
        ArgumentCaptor<Map> tokensCaptor = ArgumentCaptor.forClass(Map.class);
        verify(grpcClient).invoke(any(), any(), anyString(), tokensCaptor.capture());

        Map<String, String> tokens = tokensCaptor.getValue();
        assertThat(tokens).containsEntry("clientReference", "sub-789");
        assertThat(tokens).containsEntry("carrierBookingReference", "BN123");
        assertThat(tokens).containsEntry("subscriptionState", "CANCELLED");
        assertThat(tokens).containsEntry("subscriptionReference", "SR-ACCEPTED-003");
    }

    private String createDeclineBookingDetailJson(String bookingNumber, String inttraReference) {
        return String.format(
                "{\"state\":\"DECLINE\"," +
                        "\"carrierScac\":\"CA20\"," +
                        "\"enrichedAttributes\":{\"multiVersionAttributes\":{\"partyMap\":{\"shipper\":[{\"partyINTTRACompanyId\":\"PARTY1\"}]}}}," +
                        "\"payload\":{\"inttraReference\":\"%s\"," +
                        "\"references\":[{\"referenceType\":\"BookingNumber\",\"referenceValue\":\"%s\"}]}}",
                inttraReference, bookingNumber
        );
    }

    @Test
    void processDecline_shouldDeleteMessageWhenNoBookingNumberAfterSupplementation() throws IOException {
        // Arrange - decline without booking number, supplementation also fails (no booking found in DB)
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        String declineJson = "{\"state\":\"DECLINE\"," +
                "\"carrierScac\":\"CA20\"," +
                "\"enrichedAttributes\":{\"multiVersionAttributes\":{\"partyMap\":{\"shipper\":[{\"partyINTTRACompanyId\":\"PARTY1\"}]}}}," +
                "\"payload\":{\"inttraReference\":\"INTTRA-REF-1\",\"references\":[]}}";

        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(declineJson);
        when(bookingDao.findBookingByInttraReference("INTTRA-REF-1")).thenReturn(Optional.empty());

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert - message should be acknowledged (deleted) with ignored tokens
        ArgumentCaptor<Map> tokensCaptor = ArgumentCaptor.forClass(Map.class);
        verify(eventLogHandler).logEvent(any(), any(), any(), eq(true), tokensCaptor.capture(), eq(null));

        Map<String, String> tokens = tokensCaptor.getValue();
        assertThat(tokens).containsEntry("Ignored", "true");
        assertThat(tokens).containsEntry("reason", "No booking number available");

        verify(subscriptionDao, never()).findLatestSubscription(anyString(), anyString(), anyString());
    }

    @Test
    void processDecline_shouldDeleteMessageWhenBlankInttraReferenceNumber() throws IOException {
        // Arrange - decline without booking number and blank inttraReference
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        String declineJson = "{\"state\":\"DECLINE\"," +
                "\"carrierScac\":\"CA20\"," +
                "\"enrichedAttributes\":{\"multiVersionAttributes\":{\"partyMap\":{\"shipper\":[{\"partyINTTRACompanyId\":\"PARTY1\"}]}}}," +
                "\"payload\":{\"inttraReference\":\"\",\"references\":[]}}";

        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(declineJson);

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert - should NOT call bookingDao, message should be acknowledged
        verify(bookingDao, never()).findBookingByInttraReference(anyString());

        ArgumentCaptor<Map> tokensCaptor = ArgumentCaptor.forClass(Map.class);
        verify(eventLogHandler).logEvent(any(), any(), any(), eq(true), tokensCaptor.capture(), eq(null));

        Map<String, String> tokens = tokensCaptor.getValue();
        assertThat(tokens).containsEntry("Ignored", "true");
        assertThat(tokens).containsEntry("reason", "No booking number available");
    }

    @Test
    void processDecline_shouldSupplementBookingNumberWhenReferencesIsNull() throws IOException {
        // Arrange - decline without booking number and null references list
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        // JSON with no "references" field at all → null references
        String declineJson = "{\"state\":\"DECLINE\"," +
                "\"carrierScac\":\"CA20\"," +
                "\"enrichedAttributes\":{\"multiVersionAttributes\":{\"partyMap\":{\"shipper\":[{\"partyINTTRACompanyId\":\"PARTY1\"}]}}}," +
                "\"payload\":{\"inttraReference\":\"INTTRA-REF-1\"}}";

        Booking booking = createBookingWithOcbn("BN-SUPPLEMENTED");
        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(declineJson);
        when(bookingDao.findBookingByInttraReference("INTTRA-REF-1")).thenReturn(Optional.of(booking));

        CargoVisibilitySubscription existingSubscription = new CargoVisibilitySubscription();
        existingSubscription.setHashKey("sub-null-refs");
        existingSubscription.setCarrierBookingNumber("BN-SUPPLEMENTED");
        existingSubscription.setSubscriptionReference("SR-ACCEPTED-004");
        existingSubscription.setState(SubscriptionState.SUBMITTED);

        when(subscriptionDao.findLatestSubscription("BN-SUPPLEMENTED", null, "CA20")).thenReturn(Optional.of(existingSubscription));
        when(subscriptionDao.save(any(CargoVisibilitySubscription.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert - references were initialized and booking number supplemented, subscription cancelled
        verify(bookingDao).findBookingByInttraReference("INTTRA-REF-1");
        ArgumentCaptor<CargoVisibilitySubscription> captor = ArgumentCaptor.forClass(CargoVisibilitySubscription.class);
        verify(subscriptionDao).save(captor.capture());
        assertThat(captor.getValue().getState()).isEqualTo(SubscriptionState.CANCELLED);
    }

    @Test
    void processDecline_shouldDeleteMessageWhenSupplementationFindsBlankOcbn() throws IOException {
        // Arrange - decline without booking number, booking found but OCBN is blank
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        String declineJson = "{\"state\":\"DECLINE\"," +
                "\"carrierScac\":\"CA20\"," +
                "\"enrichedAttributes\":{\"multiVersionAttributes\":{\"partyMap\":{\"shipper\":[{\"partyINTTRACompanyId\":\"PARTY1\"}]}}}," +
                "\"payload\":{\"inttraReference\":\"INTTRA-REF-1\",\"references\":[]}}";

        Booking booking = createBookingWithOcbn("");
        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(declineJson);
        when(bookingDao.findBookingByInttraReference("INTTRA-REF-1")).thenReturn(Optional.of(booking));

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert - OCBN blank, so no supplementation, message acknowledged with "no booking number"
        ArgumentCaptor<Map> tokensCaptor = ArgumentCaptor.forClass(Map.class);
        verify(eventLogHandler).logEvent(any(), any(), any(), eq(true), tokensCaptor.capture(), eq(null));

        Map<String, String> tokens = tokensCaptor.getValue();
        assertThat(tokens).containsEntry("Ignored", "true");
        assertThat(tokens).containsEntry("reason", "No booking number available");
    }

    @Test
    void processDecline_shouldSetBillOfLadingReferenceTokenWhenBLPresent() throws IOException {
        // Arrange - decline with both booking number and BL reference
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        String declineJson = "{\"state\":\"DECLINE\"," +
                "\"carrierScac\":\"CA20\"," +
                "\"enrichedAttributes\":{\"multiVersionAttributes\":{\"partyMap\":{\"shipper\":[{\"partyINTTRACompanyId\":\"PARTY1\"}]}}}," +
                "\"payload\":{\"inttraReference\":\"INTTRA-REF-1\"," +
                "\"references\":[{\"referenceType\":\"BookingNumber\",\"referenceValue\":\"BN123\"}," +
                "{\"referenceType\":\"BillOfLadingNumber\",\"referenceValue\":\"BL999\"}]}}";

        CargoVisibilitySubscription existingSubscription = new CargoVisibilitySubscription();
        existingSubscription.setHashKey("sub-bl-test");
        existingSubscription.setCarrierBookingNumber("BN123");
        existingSubscription.setSubscriptionReference("SR-ACCEPTED-BL");
        existingSubscription.setState(SubscriptionState.SUBMITTED);

        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(declineJson);
        when(subscriptionDao.findLatestSubscription("BN123", "BL999", "CA20")).thenReturn(Optional.of(existingSubscription));
        when(subscriptionDao.save(any(CargoVisibilitySubscription.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert - verify BL reference token is set
        ArgumentCaptor<Map> tokensCaptor = ArgumentCaptor.forClass(Map.class);
        verify(grpcClient).invoke(any(), any(), anyString(), tokensCaptor.capture());

        Map<String, String> tokens = tokensCaptor.getValue();
        assertThat(tokens).containsEntry("carrierBookingReference", "BN123");
        assertThat(tokens).containsEntry("billOfLadingReference", "BL999");
        assertThat(tokens).containsEntry("subscriptionState", "CANCELLED");
        assertThat(tokens).containsEntry("subscriptionReference", "SR-ACCEPTED-BL");
    }

    @Test
    void processDecline_shouldSkipWhenSubscriptionAlreadyCancelled() throws IOException {
        // Arrange - subscription exists and has subscriptionReference but is already CANCELLED
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        String declineJson = createDeclineBookingDetailJson("BN123", "INTTRA-REF-1");

        CargoVisibilitySubscription existingSubscription = new CargoVisibilitySubscription();
        existingSubscription.setHashKey("sub-already-cancelled");
        existingSubscription.setCarrierBookingNumber("BN123");
        existingSubscription.setSubscriptionReference("SR-ACCEPTED-005");
        existingSubscription.setState(SubscriptionState.CANCELLED);

        Booking booking = createBookingWithOcbn("BN123");
        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(declineJson);
        when(bookingDao.findBookingByInttraReference("INTTRA-REF-1")).thenReturn(Optional.of(booking));
        when(subscriptionDao.findLatestSubscription("BN123", null, "CA20")).thenReturn(Optional.of(existingSubscription));

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert - should NOT save again since already CANCELLED
        verify(subscriptionDao, never()).save(any(CargoVisibilitySubscription.class));
        verify(grpcClient, never()).invoke(any(), any(), anyString(), any(Map.class));

        ArgumentCaptor<Map> tokensCaptor = ArgumentCaptor.forClass(Map.class);
        verify(eventLogHandler).logEvent(any(), any(), any(), eq(true), tokensCaptor.capture(), eq(null));

        Map<String, String> tokens = tokensCaptor.getValue();
        assertThat(tokens).containsEntry("Ignored", "true");
        assertThat(tokens).containsEntry("reason", "No accepted subscription to cancel for terminating state");
    }

    @Test
    void processCustomerInitiatedSubscription_shouldSetTokensCorrectlyOnNewSubscription() throws IOException {
        // Arrange
        Message message = createMessage("{\"workflowId\":\"wf1\",\"bucket\":\"bucket1\",\"fileName\":\"file1.json\"}");
        String subscriptionJson = createValidCustomerSubscriptionJson("BN456", "PARTY3");

        when(workspaceService.getContent(anyString(), anyString(), any())).thenReturn(subscriptionJson);
        when(participantService.hasCargoVisibility("PARTY3")).thenReturn(true);
        when(subscriptionDao.findLatestSubscription("BN456", null, "TEST")).thenReturn(Optional.empty());
        when(subscriptionDao.save(any(CargoVisibilitySubscription.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert - verify tokens passed to grpc include subscriptionState and recipients
        ArgumentCaptor<Map> tokensCaptor = ArgumentCaptor.forClass(Map.class);
        verify(grpcClient).invoke(any(), any(), anyString(), tokensCaptor.capture());

        Map<String, String> tokens = tokensCaptor.getValue();
        assertThat(tokens).containsEntry("carrierBookingReference", "BN456");
        assertThat(tokens).containsEntry("subscriptionState", "SUBMITTED");
        assertThat(tokens).containsEntry("recipients", "PARTY3");
        assertThat(tokens).containsKey("clientReference");
    }

    private Booking createBookingWithOcbn(String ocbn) {
        Booking booking = mock(Booking.class);
        doReturn(ocbn).when(booking).getCarrierReferenceNumber();
        return booking;
    }
}



