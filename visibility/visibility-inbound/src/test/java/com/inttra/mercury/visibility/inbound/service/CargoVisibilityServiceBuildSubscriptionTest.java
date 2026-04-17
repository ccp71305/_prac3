package com.inttra.mercury.visibility.inbound.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.util.Json;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.service.S3WorkspaceService;
import com.inttra.mercury.visibility.inbound.config.CargoVisibilityConfig;
import com.inttra.mercury.visibility.inbound.config.S3WorkspaceConfig;
import com.inttra.mercury.visibility.inbound.config.VisibilityInboundApplicationConfig;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityBatchResponse;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityReference;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityReferenceType;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityRequest;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilitySubscription;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.SubscriptionState;
import com.inttra.mercury.visibility.inbound.util.CsvParserUtil;
import com.inttra.mercury.visibility.inbound.validator.CargoVisibilityValidator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.List;
import java.util.Map;

import static com.inttra.mercury.visibility.inbound.service.CargoVisibilityService.COMPONENT_CARGO_VISIBILITY_API;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Test class focused on subscription building logic in CargoVisibilityService.
 * Tests all scenarios related to building CargoVisibilitySubscription objects
 * from incoming requests.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("CargoVisibilityService - Build Subscription Tests")
class CargoVisibilityServiceBuildSubscriptionTest {

    @Mock
    private S3WorkspaceService s3WorkspaceService;

    @Mock
    private VisibilityInboundApplicationConfig config;

    @Mock
    private S3WorkspaceConfig s3WorkspaceConfig;

    @Mock
    private CargoVisibilityConfig cargoVisibilityConfig;

    @Mock
    private SQSClient sqsClient;

    @Mock
    private CargoVisibilityValidator validator;

    @Mock
    private CsvParserUtil csvParserUtil;

    @Mock
    private InttraPrincipal actor;

    @Mock
    private NetworkParticipant networkParticipant;

    @Captor
    private ArgumentCaptor<String> contentCaptor;

    private CargoVisibilityService service;

    @Mock
    private EventLogHandler eventLogHandler;

    @BeforeEach
    void setUp() {
        service = new CargoVisibilityService(
                eventLogHandler,
                s3WorkspaceService,
                config,
                sqsClient,
                validator,
                csvParserUtil
        );

        doNothing().when(eventLogHandler).logEvent(any(MetaData.class), eq(null), eq(COMPONENT_CARGO_VISIBILITY_API), any(Boolean.class), any(Map.class), any(Exception.class));
        when(cargoVisibilityConfig.getCargoVisibilitySubscriptionQueue()).thenReturn("test-queue");
        when(config.getS3WorkspaceConfig()).thenReturn(s3WorkspaceConfig);
        when(s3WorkspaceConfig.getBucket()).thenReturn("test-bucket");
        when(config.getCargoVisibilityConfig()).thenReturn(cargoVisibilityConfig);
        when(actor.getCompanyId()).thenReturn(123456);
    }

    @AfterEach
    void tearDown() {
        // Cleanup executor service
        service.shutdown();
    }

    @Test
    @DisplayName("should_buildSubscription_with_bookingNumberOnly")
    void shouldBuildSubscriptionWithBookingNumberOnly() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .build();
        List<CargoVisibilityRequest> requests = List.of(request);

        when(networkParticipant.getName()).thenReturn("MSC");
        when(networkParticipant.getInttraCompanyId()).thenReturn("800541");
        when(networkParticipant.getScacCode()).thenReturn("MSCU");
        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());
        doNothing().when(sqsClient).sendMessage(any(), any());

        // When
        CargoVisibilityBatchResponse response = service.processJsonSubmission(requests, actor);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getStatus()).isEqualTo("SUCCESS");

        verify(s3WorkspaceService, times(2)).putObject(anyString(), anyString(), contentCaptor.capture());

        List<String> capturedContents = contentCaptor.getAllValues();
        String subscriptionJson = capturedContents.get(1);

        CargoVisibilitySubscription subscription = Json.fromJsonString(subscriptionJson, CargoVisibilitySubscription.class);
        assertThat(subscription.getCarrierName()).isEqualTo("MSC");
        assertThat(subscription.getCarrierScac()).isEqualTo("MSCU");
        assertThat(subscription.getCarrierIntttraId()).isEqualTo("800541");
        assertThat(subscription.getCarrierBookingNumber()).isEqualTo("BN123");
        assertThat(subscription.getState()).isEqualTo(SubscriptionState.SUBMITTED);
        assertThat(subscription.isEnableLocationTracking()).isFalse();
        assertThat(subscription.getRequestedRecipients()).contains("123456");
        assertThat(subscription.getReferences()).hasSize(1);
        assertThat(subscription.getReferences().get(0).getReferenceType()).isEqualTo(CargoVisibilityReferenceType.BookingNumber);
        assertThat(subscription.getReferences().get(0).getReferenceValue()).isEqualTo("BN123");
    }

    @Test
    @DisplayName("should_buildSubscription_with_billOfLadingNumberOnly")
    void shouldBuildSubscriptionWithBillOfLadingNumberOnly() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .billOfLadingNumber("BL456")
                .build();
        List<CargoVisibilityRequest> requests = List.of(request);

        when(networkParticipant.getName()).thenReturn("MSC");
        when(networkParticipant.getInttraCompanyId()).thenReturn("800541");
        when(networkParticipant.getScacCode()).thenReturn("MSCU");
        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());
        doNothing().when(sqsClient).sendMessage(any(), any());

        // When
        CargoVisibilityBatchResponse response = service.processJsonSubmission(requests, actor);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getStatus()).isEqualTo("SUCCESS");

        verify(s3WorkspaceService, times(2)).putObject(anyString(), anyString(), contentCaptor.capture());

        List<String> capturedContents = contentCaptor.getAllValues();
        String subscriptionJson = capturedContents.get(1);

        CargoVisibilitySubscription subscription = Json.fromJsonString(subscriptionJson, CargoVisibilitySubscription.class);
        assertThat(subscription.getCarrierBookingNumber()).isNull();
        assertThat(subscription.getReferences()).hasSize(1);
        assertThat(subscription.getReferences().get(0).getReferenceType()).isEqualTo(CargoVisibilityReferenceType.BillOfLadingNumber);
        assertThat(subscription.getReferences().get(0).getReferenceValue()).isEqualTo("BL456");
    }

    @Test
    @DisplayName("should_buildSubscription_with_bothReferences")
    void shouldBuildSubscriptionWithBothReferences() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .billOfLadingNumber("BL456")
                .build();
        List<CargoVisibilityRequest> requests = List.of(request);

        when(networkParticipant.getName()).thenReturn("MSC");
        when(networkParticipant.getInttraCompanyId()).thenReturn("800541");
        when(networkParticipant.getScacCode()).thenReturn("MSCU");
        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());
        doNothing().when(sqsClient).sendMessage(any(), any());

        // When
        CargoVisibilityBatchResponse response = service.processJsonSubmission(requests, actor);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getStatus()).isEqualTo("SUCCESS");

        verify(s3WorkspaceService, times(2)).putObject(anyString(), anyString(), contentCaptor.capture());

        List<String> capturedContents = contentCaptor.getAllValues();
        String subscriptionJson = capturedContents.get(1);

        CargoVisibilitySubscription subscription = Json.fromJsonString(subscriptionJson, CargoVisibilitySubscription.class);
        assertThat(subscription.getCarrierBookingNumber()).isEqualTo("BN123");
        assertThat(subscription.getReferences()).hasSize(2);
        assertThat(subscription.getReferences()).extracting(CargoVisibilityReference::getReferenceType)
                .containsExactlyInAnyOrder(CargoVisibilityReferenceType.BookingNumber, CargoVisibilityReferenceType.BillOfLadingNumber);
    }

    @Test
    @DisplayName("should_trimWhitespace_in_bookingNumber")
    void shouldTrimWhitespaceInBookingNumber() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("  BN123  ")
                .build();
        List<CargoVisibilityRequest> requests = List.of(request);

        when(networkParticipant.getName()).thenReturn("MSC");
        when(networkParticipant.getInttraCompanyId()).thenReturn("800541");
        when(networkParticipant.getScacCode()).thenReturn("MSCU");
        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        // When
        service.processJsonSubmission(requests, actor);

        // Then
        verify(s3WorkspaceService, times(2)).putObject(anyString(), anyString(), contentCaptor.capture());

        List<String> capturedContents = contentCaptor.getAllValues();
        String subscriptionJson = capturedContents.get(1);

        CargoVisibilitySubscription subscription = Json.fromJsonString(subscriptionJson, CargoVisibilitySubscription.class);
        assertThat(subscription.getCarrierBookingNumber()).isEqualTo("BN123");
        assertThat(subscription.getReferences().get(0).getReferenceValue()).isEqualTo("BN123");
    }

    @Test
    @DisplayName("should_trimWhitespace_in_billOfLadingNumber")
    void shouldTrimWhitespaceInBillOfLadingNumber() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .billOfLadingNumber("  BL456  ")
                .build();
        List<CargoVisibilityRequest> requests = List.of(request);

        when(networkParticipant.getName()).thenReturn("MSC");
        when(networkParticipant.getInttraCompanyId()).thenReturn("800541");
        when(networkParticipant.getScacCode()).thenReturn("MSCU");
        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        // When
        service.processJsonSubmission(requests, actor);

        // Then
        verify(s3WorkspaceService, times(2)).putObject(anyString(), anyString(), contentCaptor.capture());

        List<String> capturedContents = contentCaptor.getAllValues();
        String subscriptionJson = capturedContents.get(1);

        CargoVisibilitySubscription subscription = Json.fromJsonString(subscriptionJson, CargoVisibilitySubscription.class);
        assertThat(subscription.getReferences().get(0).getReferenceValue()).isEqualTo("BL456");
    }

    @Test
    @DisplayName("should_setCorrectState_asSubmitted")
    void shouldSetCorrectStateAsSubmitted() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .build();
        List<CargoVisibilityRequest> requests = List.of(request);

        when(networkParticipant.getName()).thenReturn("MSC");
        when(networkParticipant.getInttraCompanyId()).thenReturn("800541");
        when(networkParticipant.getScacCode()).thenReturn("MSCU");
        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        // When
        service.processJsonSubmission(requests, actor);

        // Then
        verify(s3WorkspaceService, times(2)).putObject(anyString(), anyString(), contentCaptor.capture());

        List<String> capturedContents = contentCaptor.getAllValues();
        String subscriptionJson = capturedContents.get(1);

        CargoVisibilitySubscription subscription = Json.fromJsonString(subscriptionJson, CargoVisibilitySubscription.class);
        assertThat(subscription.getState()).isEqualTo(SubscriptionState.SUBMITTED);
    }

    @Test
    @DisplayName("should_setEnableLocationTracking_toFalse")
    void shouldSetEnableLocationTrackingToFalse() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .build();
        List<CargoVisibilityRequest> requests = List.of(request);

        when(networkParticipant.getName()).thenReturn("MSC");
        when(networkParticipant.getInttraCompanyId()).thenReturn("800541");
        when(networkParticipant.getScacCode()).thenReturn("MSCU");
        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        // When
        service.processJsonSubmission(requests, actor);

        // Then
        verify(s3WorkspaceService, times(2)).putObject(anyString(), anyString(), contentCaptor.capture());

        List<String> capturedContents = contentCaptor.getAllValues();
        String subscriptionJson = capturedContents.get(1);

        CargoVisibilitySubscription subscription = Json.fromJsonString(subscriptionJson, CargoVisibilitySubscription.class);
        assertThat(subscription.isEnableLocationTracking()).isFalse();
    }

    @Test
    @DisplayName("should_setRequestedRecipients_fromActorCompanyId")
    void shouldSetRequestedRecipientsFromActorCompanyId() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .build();
        List<CargoVisibilityRequest> requests = List.of(request);

        when(actor.getCompanyId()).thenReturn(999888);
        when(networkParticipant.getName()).thenReturn("MSC");
        when(networkParticipant.getInttraCompanyId()).thenReturn("800541");
        when(networkParticipant.getScacCode()).thenReturn("MSCU");
        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        // When
        service.processJsonSubmission(requests, actor);

        // Then
        verify(s3WorkspaceService, times(2)).putObject(anyString(), anyString(), contentCaptor.capture());

        List<String> capturedContents = contentCaptor.getAllValues();
        String subscriptionJson = capturedContents.get(1);

        CargoVisibilitySubscription subscription = Json.fromJsonString(subscriptionJson, CargoVisibilitySubscription.class);
        assertThat(subscription.getRequestedRecipients()).contains("999888");
    }

    @Test
    @DisplayName("should_ignoreEmptyBookingNumber")
    void shouldIgnoreEmptyBookingNumber() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("")
                .billOfLadingNumber("BL456")
                .build();
        List<CargoVisibilityRequest> requests = List.of(request);

        when(networkParticipant.getName()).thenReturn("MSC");
        when(networkParticipant.getInttraCompanyId()).thenReturn("800541");
        when(networkParticipant.getScacCode()).thenReturn("MSCU");
        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        // When
        service.processJsonSubmission(requests, actor);

        // Then
        verify(s3WorkspaceService, times(2)).putObject(anyString(), anyString(), contentCaptor.capture());

        List<String> capturedContents = contentCaptor.getAllValues();
        String subscriptionJson = capturedContents.get(1);

        CargoVisibilitySubscription subscription = Json.fromJsonString(subscriptionJson, CargoVisibilitySubscription.class);
        assertThat(subscription.getCarrierBookingNumber()).isNull();
        assertThat(subscription.getReferences()).hasSize(1);
        assertThat(subscription.getReferences().get(0).getReferenceType()).isEqualTo(CargoVisibilityReferenceType.BillOfLadingNumber);
    }

    @Test
    @DisplayName("should_ignoreWhitespaceOnlyBookingNumber")
    void shouldIgnoreWhitespaceOnlyBookingNumber() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("   ")
                .billOfLadingNumber("BL456")
                .build();
        List<CargoVisibilityRequest> requests = List.of(request);

        when(networkParticipant.getName()).thenReturn("MSC");
        when(networkParticipant.getInttraCompanyId()).thenReturn("800541");
        when(networkParticipant.getScacCode()).thenReturn("MSCU");
        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        // When
        service.processJsonSubmission(requests, actor);

        // Then
        verify(s3WorkspaceService, times(2)).putObject(anyString(), anyString(), contentCaptor.capture());

        List<String> capturedContents = contentCaptor.getAllValues();
        String subscriptionJson = capturedContents.get(1);

        CargoVisibilitySubscription subscription = Json.fromJsonString(subscriptionJson, CargoVisibilitySubscription.class);
        assertThat(subscription.getCarrierBookingNumber()).isNull();
        assertThat(subscription.getReferences()).hasSize(1);
    }

    @Test
    @DisplayName("should_setCarrierInfo_fromNetworkParticipant")
    void shouldSetCarrierInfoFromNetworkParticipant() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("HLCU")
                .bookingNumber("BN123")
                .build();
        List<CargoVisibilityRequest> requests = List.of(request);

        when(networkParticipant.getName()).thenReturn("Hapag-Lloyd");
        when(networkParticipant.getInttraCompanyId()).thenReturn("800123");
        when(networkParticipant.getScacCode()).thenReturn("HLCU");
        when(validator.validateAndGetCarrier("HLCU")).thenReturn(networkParticipant);
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        // When
        service.processJsonSubmission(requests, actor);

        // Then
        verify(s3WorkspaceService, times(2)).putObject(anyString(), anyString(), contentCaptor.capture());

        List<String> capturedContents = contentCaptor.getAllValues();
        String subscriptionJson = capturedContents.get(1);

        CargoVisibilitySubscription subscription = Json.fromJsonString(subscriptionJson, CargoVisibilitySubscription.class);
        assertThat(subscription.getCarrierName()).isEqualTo("Hapag-Lloyd");
        assertThat(subscription.getCarrierScac()).isEqualTo("HLCU");
        assertThat(subscription.getCarrierIntttraId()).isEqualTo("800123");
    }

    @Test
    @DisplayName("should_setOriginAndDestinationUNLOC_when_locationsProvided")
    void shouldSetOriginAndDestinationUnlocWhenLocationsProvided() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .startLocationUnloc("USLAX")
                .endLocationUnloc("CNSHA")
                .build();
        List<CargoVisibilityRequest> requests = List.of(request);

        when(networkParticipant.getName()).thenReturn("MSC");
        when(networkParticipant.getInttraCompanyId()).thenReturn("800541");
        when(networkParticipant.getScacCode()).thenReturn("MSCU");
        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        // When
        service.processJsonSubmission(requests, actor);

        // Then
        verify(s3WorkspaceService, times(2)).putObject(anyString(), anyString(), contentCaptor.capture());

        List<String> capturedContents = contentCaptor.getAllValues();
        String subscriptionJson = capturedContents.get(1);

        CargoVisibilitySubscription subscription = Json.fromJsonString(subscriptionJson, CargoVisibilitySubscription.class);
        assertThat(subscription.getOriginUNLOC()).isEqualTo("USLAX");
        assertThat(subscription.getDestinationUNLOC()).isEqualTo("CNSHA");
    }

    @Test
    @DisplayName("should_notSetLocations_when_locationsAreNull")
    void shouldNotSetLocationsWhenLocationsAreNull() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .build();
        List<CargoVisibilityRequest> requests = List.of(request);

        when(networkParticipant.getName()).thenReturn("MSC");
        when(networkParticipant.getInttraCompanyId()).thenReturn("800541");
        when(networkParticipant.getScacCode()).thenReturn("MSCU");
        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        // When
        service.processJsonSubmission(requests, actor);

        // Then
        verify(s3WorkspaceService, times(2)).putObject(anyString(), anyString(), contentCaptor.capture());

        List<String> capturedContents = contentCaptor.getAllValues();
        String subscriptionJson = capturedContents.get(1);

        CargoVisibilitySubscription subscription = Json.fromJsonString(subscriptionJson, CargoVisibilitySubscription.class);
        assertThat(subscription.getOriginUNLOC()).isNull();
        assertThat(subscription.getDestinationUNLOC()).isNull();
    }

    @Test
    @DisplayName("should_notSetLocations_when_locationsAreEmpty")
    void shouldNotSetLocationsWhenLocationsAreEmpty() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .startLocationUnloc("")
                .endLocationUnloc("")
                .build();
        List<CargoVisibilityRequest> requests = List.of(request);

        when(networkParticipant.getName()).thenReturn("MSC");
        when(networkParticipant.getInttraCompanyId()).thenReturn("800541");
        when(networkParticipant.getScacCode()).thenReturn("MSCU");
        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        // When
        service.processJsonSubmission(requests, actor);

        // Then
        verify(s3WorkspaceService, times(2)).putObject(anyString(), anyString(), contentCaptor.capture());

        List<String> capturedContents = contentCaptor.getAllValues();
        String subscriptionJson = capturedContents.get(1);

        CargoVisibilitySubscription subscription = Json.fromJsonString(subscriptionJson, CargoVisibilitySubscription.class);
        assertThat(subscription.getOriginUNLOC()).isNull();
        assertThat(subscription.getDestinationUNLOC()).isNull();
    }

    @Test
    @DisplayName("should_notSetLocations_when_locationsAreWhitespaceOnly")
    void shouldNotSetLocationsWhenLocationsAreWhitespaceOnly() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .startLocationUnloc("   ")
                .endLocationUnloc("   ")
                .build();
        List<CargoVisibilityRequest> requests = List.of(request);

        when(networkParticipant.getName()).thenReturn("MSC");
        when(networkParticipant.getInttraCompanyId()).thenReturn("800541");
        when(networkParticipant.getScacCode()).thenReturn("MSCU");
        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        // When
        service.processJsonSubmission(requests, actor);

        // Then
        verify(s3WorkspaceService, times(2)).putObject(anyString(), anyString(), contentCaptor.capture());

        List<String> capturedContents = contentCaptor.getAllValues();
        String subscriptionJson = capturedContents.get(1);

        CargoVisibilitySubscription subscription = Json.fromJsonString(subscriptionJson, CargoVisibilitySubscription.class);
        assertThat(subscription.getOriginUNLOC()).isNull();
        assertThat(subscription.getDestinationUNLOC()).isNull();
    }

    @Test
    @DisplayName("should_trimLocationWhitespace_when_locationsHavePadding")
    void shouldTrimLocationWhitespaceWhenLocationsHavePadding() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .startLocationUnloc("  USLAX  ")
                .endLocationUnloc("  CNSHA  ")
                .build();
        List<CargoVisibilityRequest> requests = List.of(request);

        when(networkParticipant.getName()).thenReturn("MSC");
        when(networkParticipant.getInttraCompanyId()).thenReturn("800541");
        when(networkParticipant.getScacCode()).thenReturn("MSCU");
        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        // When
        service.processJsonSubmission(requests, actor);

        // Then
        verify(s3WorkspaceService, times(2)).putObject(anyString(), anyString(), contentCaptor.capture());

        List<String> capturedContents = contentCaptor.getAllValues();
        String subscriptionJson = capturedContents.get(1);

        CargoVisibilitySubscription subscription = Json.fromJsonString(subscriptionJson, CargoVisibilitySubscription.class);
        assertThat(subscription.getOriginUNLOC()).isEqualTo("USLAX");
        assertThat(subscription.getDestinationUNLOC()).isEqualTo("CNSHA");
    }

    @Test
    @DisplayName("should_includeLocationsInSuccessResponse_when_locationsProvided")
    void shouldIncludeLocationsInSuccessResponseWhenLocationsProvided() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .startLocationUnloc("USLAX")
                .endLocationUnloc("CNSHA")
                .build();
        List<CargoVisibilityRequest> requests = List.of(request);

        when(networkParticipant.getName()).thenReturn("MSC");
        when(networkParticipant.getInttraCompanyId()).thenReturn("800541");
        when(networkParticipant.getScacCode()).thenReturn("MSCU");
        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        // When
        CargoVisibilityBatchResponse response = service.processJsonSubmission(requests, actor);

        // Then
        assertThat(response.getItems()).hasSize(1);
        assertThat(response.getItems().get(0).getStartLocationUnloc()).isEqualTo("USLAX");
        assertThat(response.getItems().get(0).getEndLocationUnloc()).isEqualTo("CNSHA");
        assertThat(response.getItems().get(0).getStatus()).isEqualTo("ACCEPTED");
    }

    @Test
    @DisplayName("should_includeLocationsInErrorResponse_when_validationFails")
    void shouldIncludeLocationsInErrorResponseWhenValidationFails() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("INVALID")
                .bookingNumber("BN123")
                .startLocationUnloc("USLAX")
                .endLocationUnloc("CNSHA")
                .build();
        List<CargoVisibilityRequest> requests = List.of(request);

        when(validator.validateAndGetCarrier("INVALID"))
                .thenThrow(new IllegalArgumentException("Invalid carrier"));
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        // When
        CargoVisibilityBatchResponse response = service.processJsonSubmission(requests, actor);

        // Then
        assertThat(response.getItems()).hasSize(1);
        assertThat(response.getItems().get(0).getStartLocationUnloc()).isEqualTo("USLAX");
        assertThat(response.getItems().get(0).getEndLocationUnloc()).isEqualTo("CNSHA");
        assertThat(response.getItems().get(0).getStatus()).isEqualTo("REJECTED");
    }
}
