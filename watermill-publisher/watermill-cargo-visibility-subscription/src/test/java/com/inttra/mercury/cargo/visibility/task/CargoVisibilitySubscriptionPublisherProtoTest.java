package com.inttra.mercury.cargo.visibility.task;

import com.amazonaws.services.sqs.model.Message;
import com.e2open.watermill.proto.logistics.CWReferenceType;
import com.e2open.watermill.proto.logistics.CWTransportMode;
import com.e2open.watermill.proto.logistics.CargowiseSubscription;
import com.e2open.watermill.proto.logistics.INTTRACWSubscriptionRequestChangeEvent;
import com.e2open.watermill.proto.logistics.MessageType;
import com.e2open.watermill.proto.logistics.SubscriptionMessage;
import com.e2open.watermill.proto.logistics.TransportType;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Integration test for CargoVisibilitySubscriptionPublisherTask that validates
 * the complete flow from receiving booking details to generating and publishing
 * proto messages to gRPC.
 */
class CargoVisibilitySubscriptionPublisherProtoTest {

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

    /**
     * Tests the complete flow from receiving booking_details.json to publishing
     * the proto message with proper field mappings.
     */
    @Test
    void testProcessBookingDetailsAndValidateProtoMessage() throws IOException {
        // Arrange - Load the actual booking_details.json file
        String bookingDetailsJson = loadBookingDetailsFromFile(Optional.empty());

        Message message = createMessage(
                "{\"workflowId\":\"test-workflow-123\"," +
                        "\"bucket\":\"test-bucket\"," +
                        "\"fileName\":\"booking_details.json\"}"
        );
        when(message.getReceiptHandle()).thenReturn("receipt-handle-test");

        // Mock the S3 content retrieval to return our booking details
        when(workspaceService.getContent("test-bucket", "booking_details.json", StandardCharsets.ISO_8859_1))
                .thenReturn(bookingDetailsJson);

        // Mock participant service - Booker party (802442) has cargo visibility
        when(participantService.hasCargoVisibility("802442")).thenReturn(true);
        when(participantService.hasCargoVisibility("802435")).thenReturn(false); // Carrier doesn't subscribe

        // Mock DAO - no existing subscription (wrapper method that tries booking number, then bill of lading)
        when(subscriptionDao.findLatestSubscription(eq("OCBN123456"), any(), eq("CA20")))
                .thenReturn(Optional.empty());

        // Mock save to return the subscription
        when(subscriptionDao.save(any(CargoVisibilitySubscription.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert - Capture the saved subscription
        ArgumentCaptor<CargoVisibilitySubscription> subscriptionCaptor =
                ArgumentCaptor.forClass(CargoVisibilitySubscription.class);
        verify(subscriptionDao).save(subscriptionCaptor.capture());

        CargoVisibilitySubscription savedSubscription = subscriptionCaptor.getValue();

        // Validate subscription attributes from booking_details.json
        assertThat(savedSubscription).isNotNull();
        assertThat(savedSubscription.getCarrierBookingNumber()).isEqualTo("OCBN123456");
        assertThat(savedSubscription.getCarrierName()).isEqualTo("TESTqaCARRIER EDIF");
        assertThat(savedSubscription.getCarrierScac()).isEqualTo("CA20");
        assertThat(savedSubscription.getCarrierIntttraId()).isEqualTo("802435");
        assertThat(savedSubscription.getRequestedRecipients()).containsExactly("802442");
        assertThat(savedSubscription.getType()).isEqualTo(SubscriptionSource.INTTRA);
        assertThat(savedSubscription.getState()).isEqualTo(SubscriptionState.SUBMITTED);
        assertThat(savedSubscription.getHashKey()).isNotNull();
        assertThat(savedSubscription.getCreatedOn()).isNotNull();
        assertThat(savedSubscription.getModifiedOn()).isNotNull();
        assertThat(savedSubscription.getExpiresOn()).isNotNull();

        // Validate transport legs
        assertThat(savedSubscription.getTransportLegs()).hasSize(1);
        assertThat(savedSubscription.getTransportLegs().get(0).getVesselName()).isEqualTo("Vessel");
        assertThat(savedSubscription.getTransportLegs().get(0).getConveyanceNumber()).isEqualTo("Voyage");
        assertThat(savedSubscription.getTransportLegs().get(0).getCarrierScac()).isEqualTo("ANRM");
        assertThat(savedSubscription.getTransportLegs().get(0).getStartLocation().getIdentifierValue())
                .isEqualTo("DK2NK");
        assertThat(savedSubscription.getTransportLegs().get(0).getEndLocation().getIdentifierValue())
                .isEqualTo("AUWFD");

        // Validate references
        assertThat(savedSubscription.getReferences()).hasSize(1);
        assertThat(savedSubscription.getReferences().get(0).getReferenceValue()).isEqualTo("OCBN123456");

        // Assert - Capture and validate the proto message published to gRPC
        ArgumentCaptor<INTTRACWSubscriptionRequestChangeEvent> protoCaptor =
                ArgumentCaptor.forClass(INTTRACWSubscriptionRequestChangeEvent.class);
        ArgumentCaptor<MetaData> metaDataCaptor = ArgumentCaptor.forClass(MetaData.class);
        ArgumentCaptor<Map> tokensCaptor = ArgumentCaptor.forClass(Map.class);

        verify(grpcClient).invoke(
                protoCaptor.capture(),
                metaDataCaptor.capture(),
                eq("receipt-handle-test"),
                tokensCaptor.capture()
        );

        // Validate the proto message structure
        INTTRACWSubscriptionRequestChangeEvent protoMessage = protoCaptor.getValue();
        assertThat(protoMessage).isNotNull();
        assertThat(protoMessage.getUpsertsCount()).isEqualTo(1);

        CargowiseSubscription cargowiseSubscription = protoMessage.getUpserts(0);
        assertThat(cargowiseSubscription).isNotNull();
        assertThat(cargowiseSubscription.getVersion()).isNotEmpty();
        assertThat(cargowiseSubscription.getPrimaryKey()).isNotEmpty();

        SubscriptionMessage subscriptionMessage = cargowiseSubscription.getSubscription();
        assertThat(subscriptionMessage).isNotNull();

        // Validate proto message fields mapped from booking_details.json
        assertThat(subscriptionMessage.getCarrierName()).isEqualTo("TESTqaCARRIER EDIF");
        assertThat(subscriptionMessage.getCarrierCode()).isEqualTo("CA20");
        assertThat(subscriptionMessage.getClientReference()).isEqualTo(savedSubscription.getHashKey());
        assertThat(subscriptionMessage.getTransportType()).isEqualTo(TransportType.TRANSPORT_TYPE_SEA);

        // Validate booking number reference
        assertThat(subscriptionMessage.getReferencesCount()).isEqualTo(1);
        assertThat(subscriptionMessage.getReferences(0).getReferenceType())
                .isEqualTo(CWReferenceType.CWREFERENCE_TYPE_CARRIER_BOOKING_NUMBER);
        assertThat(subscriptionMessage.getReferences(0).getReferenceValue()).isEqualTo("OCBN123456");

        // Validate transport legs in proto
        assertThat(subscriptionMessage.getTransportLegsCount()).isEqualTo(1);
        assertThat(subscriptionMessage.getTransportLegs(0).getVesselName()).isEqualTo("Vessel");
        assertThat(subscriptionMessage.getTransportLegs(0).getVoyageNumber()).isEqualTo("Voyage");
        assertThat(subscriptionMessage.getTransportLegs(0).getTransportMode())
                .isEqualTo(CWTransportMode.CWTRANSPORT_MODE_SEA);
        assertThat(subscriptionMessage.getTransportLegs(0).getOriginUnloc()).isEqualTo("DK2NK");
        assertThat(subscriptionMessage.getTransportLegs(0).getDestinationUnloc()).isEqualTo("AUWFD");

        // Validate dates in proto
        assertThat(subscriptionMessage.getTransportLegs(0).hasEstimatedDepartureDate()).isTrue();
        assertThat(subscriptionMessage.getTransportLegs(0).getEstimatedDepartureDate().getYear())
                .isEqualTo(2025);
        assertThat(subscriptionMessage.getTransportLegs(0).getEstimatedDepartureDate().getMonth())
                .isEqualTo(12);
        assertThat(subscriptionMessage.getTransportLegs(0).getEstimatedDepartureDate().getDay())
                .isEqualTo(23);

        assertThat(subscriptionMessage.getTransportLegs(0).hasEstimatedArrivalDate()).isTrue();
        assertThat(subscriptionMessage.getTransportLegs(0).getEstimatedArrivalDate().getYear())
                .isEqualTo(2025);
        assertThat(subscriptionMessage.getTransportLegs(0).getEstimatedArrivalDate().getMonth())
                .isEqualTo(12);
        assertThat(subscriptionMessage.getTransportLegs(0).getEstimatedArrivalDate().getDay())
                .isEqualTo(26);

        // Validate metadata passed to gRPC
        MetaData capturedMetaData = metaDataCaptor.getValue();
        assertThat(capturedMetaData.getWorkflowId()).isEqualTo("test-workflow-123");
        assertThat(capturedMetaData.getBucket()).isEqualTo("test-bucket");
        assertThat(capturedMetaData.getFileName()).isEqualTo("booking_details.json");
    }

    /**
     * Tests handling of booking details when subscription already exists -
     * should update recipients.
     */
    @Test
    void testProcessBookingDetailsWithExistingSubscription() throws IOException {
        // Arrange
        String bookingDetailsJson = loadBookingDetailsFromFile(Optional.empty());

        Message message = createMessage(
                "{\"workflowId\":\"test-workflow-456\"," +
                        "\"bucket\":\"test-bucket\"," +
                        "\"fileName\":\"booking_details.json\"}"
        );

        when(workspaceService.getContent("test-bucket", "booking_details.json", StandardCharsets.ISO_8859_1))
                .thenReturn(bookingDetailsJson);

        // Mock participant service
        when(participantService.hasCargoVisibility("802442")).thenReturn(true);

        // Mock DAO - existing subscription without this recipient
        CargoVisibilitySubscription existingSubscription = new CargoVisibilitySubscription();
        existingSubscription.setHashKey("existing-id-123");
        existingSubscription.setCarrierBookingNumber("OCBN123456");
        existingSubscription.setRequestedRecipients(Collections.emptySet());
        existingSubscription.setState(SubscriptionState.SUBMITTED);

        // Mock findLatestSubscription (wrapper method that tries booking number, then bill of lading)
        when(subscriptionDao.findLatestSubscription(eq("OCBN123456"), any(), eq("CA20")))
                .thenReturn(Optional.of(existingSubscription));
        when(subscriptionDao.save(any(CargoVisibilitySubscription.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert - subscription should be updated with new recipient
        ArgumentCaptor<CargoVisibilitySubscription> subscriptionCaptor =
                ArgumentCaptor.forClass(CargoVisibilitySubscription.class);
        verify(subscriptionDao).save(subscriptionCaptor.capture());

        CargoVisibilitySubscription updatedSubscription = subscriptionCaptor.getValue();
        assertThat(updatedSubscription.getHashKey()).isEqualTo("existing-id-123");
        assertThat(updatedSubscription.getRequestedRecipients()).containsExactly("802442");
        assertThat(updatedSubscription.getModifiedOn()).isNotNull();

        // Proto message should NOT be published for updates (only for new subscriptions)
        verify(grpcClient, org.mockito.Mockito.never())
                .invoke(any(INTTRACWSubscriptionRequestChangeEvent.class), any(MetaData.class), anyString(), any(Map.class));
    }

    /**
     * Tests that when all parties are ineligible, no subscription is created
     * and no proto message is published (to avoid DynamoDB empty set error).
     */
    @Test
    void testProcessBookingDetailsFiltersIneligibleParticipants() throws IOException {
        // Arrange
        String bookingDetailsJson = loadBookingDetailsFromFile(Optional.empty());

        Message message = createMessage(
                "{\"workflowId\":\"test-workflow-789\"," +
                        "\"bucket\":\"test-bucket\"," +
                        "\"fileName\":\"booking_details.json\"}"
        );

        when(workspaceService.getContent("test-bucket", "booking_details.json", StandardCharsets.ISO_8859_1))
                .thenReturn(bookingDetailsJson);

        // Mock participant service - Booker does NOT have cargo visibility
        when(participantService.hasCargoVisibility("802442")).thenReturn(false);


        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert - subscription should NOT be created when there are no eligible recipients
        verify(subscriptionDao, org.mockito.Mockito.never()).save(any(CargoVisibilitySubscription.class));

        // Proto message should NOT be published when there are no eligible recipients
        verify(grpcClient, org.mockito.Mockito.never()).invoke(
                any(INTTRACWSubscriptionRequestChangeEvent.class),
                any(MetaData.class),
                anyString(),
                any(Map.class)
        );
    }

    /**
     * Tests the proto message structure for all field mappings.
     */
    @Test
    void testProtoMessageStructureAndFieldMappings() throws IOException {
        // Arrange
        String bookingDetailsJson = loadBookingDetailsFromFile(Optional.empty());

        Message message = createMessage(
                "{\"workflowId\":\"proto-test\"," +
                        "\"bucket\":\"test-bucket\"," +
                        "\"fileName\":\"booking_details.json\"}"
        );
        when(message.getReceiptHandle()).thenReturn("receipt-proto-test");

        when(workspaceService.getContent("test-bucket", "booking_details.json", StandardCharsets.ISO_8859_1))
                .thenReturn(bookingDetailsJson);
        when(participantService.hasCargoVisibility("802442")).thenReturn(true);

        // Mock findLatestSubscription (wrapper method that tries booking number, then bill of lading)
        when(subscriptionDao.findLatestSubscription(eq("OCBN123456"), any(), eq("CA20")))
                .thenReturn(Optional.empty());
        when(subscriptionDao.save(any(CargoVisibilitySubscription.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert - Capture proto and validate structure
        ArgumentCaptor<INTTRACWSubscriptionRequestChangeEvent> protoCaptor =
                ArgumentCaptor.forClass(INTTRACWSubscriptionRequestChangeEvent.class);
        ArgumentCaptor<Map> tokensCaptor = ArgumentCaptor.forClass(Map.class);

        verify(grpcClient).invoke(
                protoCaptor.capture(),
                any(MetaData.class),
                eq("receipt-proto-test"),
                tokensCaptor.capture()
        );

        INTTRACWSubscriptionRequestChangeEvent proto = protoCaptor.getValue();

        // Validate proto structure and all fields
        assertThat(proto).isNotNull();
        assertThat(proto.getUpsertsCount()).isEqualTo(1);

        CargowiseSubscription cwSub = proto.getUpserts(0);
        SubscriptionMessage subMsg = cwSub.getSubscription();

        // Validate all proto message fields
        assertThat(subMsg.getMessageType()).isEqualTo(MessageType.MESSAGE_TYPE_SUBSCRIPTION_REQUESTED);
        assertThat(subMsg.getCarrierName()).isEqualTo("TESTqaCARRIER EDIF");
        assertThat(subMsg.getCarrierCode()).isEqualTo("CA20");
        assertThat(subMsg.getTransportType()).isEqualTo(TransportType.TRANSPORT_TYPE_SEA);
        assertThat(subMsg.getReferencesCount()).isEqualTo(1);
        assertThat(subMsg.getReferences(0).getReferenceType())
                .isEqualTo(CWReferenceType.CWREFERENCE_TYPE_CARRIER_BOOKING_NUMBER);
        assertThat(subMsg.getReferences(0).getReferenceValue()).isEqualTo("OCBN123456");
        assertThat(subMsg.getTransportLegsCount()).isEqualTo(1);
        assertThat(subMsg.getTransportLegs(0).getVesselName()).isEqualTo("Vessel");
        assertThat(subMsg.getTransportLegs(0).getVoyageNumber()).isEqualTo("Voyage");
        assertThat(subMsg.getTransportLegs(0).getOriginUnloc()).isEqualTo("DK2NK");
        assertThat(subMsg.getTransportLegs(0).getDestinationUnloc()).isEqualTo("AUWFD");
        assertThat(subMsg.getTransportLegs(0).getTransportMode())
                .isEqualTo(CWTransportMode.CWTRANSPORT_MODE_SEA);
    }

    /**
     * Helper method to load booking_details.json from test resources.
     */
    private String loadBookingDetailsFromFile(Optional<String> path) throws IOException {
        String filePath = path.orElse("src/test/resources/booking_details.json");
        return Files.readString(Paths.get(filePath));
    }

    /**
     * Helper method to create a mock SQS message.
     */
    private Message createMessage(String body) {
        Message message = mock(Message.class);
        when(message.getBody()).thenReturn(body);
        when(message.getReceiptHandle()).thenReturn("receipt-" + System.currentTimeMillis());
        return message;
    }

    @Test
    void testCustomerInitiatedSubscriptionRequest() throws IOException {

            // Arrange - Load the actual customer_request.json file
            String bookingDetailsJson = loadBookingDetailsFromFile(Optional.of("src/test/resources/customer_request.json"));

            Message message = createMessage(
                    "{\"workflowId\":\"test-workflow-customer\"," +
                            "\"bucket\":\"test-bucket\"," +
                            "\"fileName\":\"customer_request.json\"}"
            );
            when(message.getReceiptHandle()).thenReturn("receipt-handle-customer-test");

            // Mock the S3 content retrieval to return our customer request
            when(workspaceService.getContent("test-bucket", "customer_request.json", StandardCharsets.ISO_8859_1))
                    .thenReturn(bookingDetailsJson);

            // Mock participant service - Requested party (802442) has cargo visibility
            when(participantService.hasCargoVisibility("802442")).thenReturn(true);

            // Mock DAO - no existing subscription (searching by bill of lading since carrierBookingNumber is null)
            when(subscriptionDao.findLatestSubscription(null, "SC2dha01BL789-CW1", "CA20"))
                    .thenReturn(Optional.empty());

            // Mock save to return the subscription
            when(subscriptionDao.save(any(CargoVisibilitySubscription.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            // Act
            task.execute(Collections.singletonList(message), "test-queue-url");

        // Assert - Capture the saved subscription
        ArgumentCaptor<CargoVisibilitySubscription> subscriptionCaptor =
                ArgumentCaptor.forClass(CargoVisibilitySubscription.class);
        verify(subscriptionDao).save(subscriptionCaptor.capture());

        CargoVisibilitySubscription savedSubscription = subscriptionCaptor.getValue();

        // Validate subscription attributes
        assertThat(savedSubscription).isNotNull();
        assertThat(savedSubscription.getCarrierBookingNumber()).isNull(); // No booking number for this request
        assertThat(savedSubscription.getBillOfLadingNumber()).isEqualTo("SC2dha01BL789-CW1");
        assertThat(savedSubscription.getCarrierName()).isEqualTo("TESTqaCARRIER EDIF");
        assertThat(savedSubscription.getCarrierScac()).isEqualTo("CA20");
        assertThat(savedSubscription.getCarrierIntttraId()).isEqualTo("802435");
        assertThat(savedSubscription.getRequestedRecipients()).containsExactly("802442");
        assertThat(savedSubscription.getType()).isEqualTo(SubscriptionSource.CUSTOMER);
        assertThat(savedSubscription.getState()).isEqualTo(SubscriptionState.SUBMITTED);

        // Assert - Capture proto and validate structure
        ArgumentCaptor<INTTRACWSubscriptionRequestChangeEvent> protoCaptor =
                ArgumentCaptor.forClass(INTTRACWSubscriptionRequestChangeEvent.class);
        ArgumentCaptor<Map> tokensCaptor = ArgumentCaptor.forClass(Map.class);

        verify(grpcClient).invoke(
                protoCaptor.capture(),
                any(MetaData.class),
                eq("receipt-handle-customer-test"),
                tokensCaptor.capture()
        );

        INTTRACWSubscriptionRequestChangeEvent proto = protoCaptor.getValue();

        // Validate proto structure and all fields
        assertThat(proto).isNotNull();
        assertThat(proto.getUpsertsCount()).isEqualTo(1);

        CargowiseSubscription cwSub = proto.getUpserts(0);
        SubscriptionMessage subMsg = cwSub.getSubscription();

        // Validate all proto message fields
        assertThat(subMsg.getMessageType()).isEqualTo(MessageType.MESSAGE_TYPE_SUBSCRIPTION_REQUESTED);
        assertThat(subMsg.getCarrierName()).isEqualTo("TESTqaCARRIER EDIF");
        assertThat(subMsg.getCarrierCode()).isEqualTo("CA20");
        assertThat(subMsg.getReferencesCount()).isEqualTo(1);
        assertThat(subMsg.getReferences(0).getReferenceType())
                .isEqualTo(CWReferenceType.CWREFERENCE_TYPE_BILL_OF_LADING_NUMBER);
        assertThat(subMsg.getReferences(0).getReferenceValue()).isEqualTo("SC2dha01BL789-CW1");
    }
}

