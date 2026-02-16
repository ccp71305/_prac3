package com.inttra.mercury.visibility.inbound.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.util.Json;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.service.S3WorkspaceService;
import com.inttra.mercury.visibility.inbound.config.CargoVisibilityConfig;
import com.inttra.mercury.visibility.inbound.config.S3WorkspaceConfig;
import com.inttra.mercury.visibility.inbound.config.VisibilityInboundApplicationConfig;
import com.inttra.mercury.visibility.inbound.exception.CargoVisibilityPermissionException;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityBatchResponse;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityReference;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityReferenceType;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityRequest;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilitySubscription;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.SubscriptionState;
import com.inttra.mercury.visibility.inbound.util.CsvParserUtil;
import com.inttra.mercury.visibility.inbound.validator.CargoVisibilityValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Comprehensive test coverage for CargoVisibilityService
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("CargoVisibilityService Tests")
class CargoVisibilityServiceTest {

    @Mock
    private S3WorkspaceService s3WorkspaceService;

    @Mock
    private VisibilityInboundApplicationConfig config;

    @Mock
    private S3WorkspaceConfig s3WorkspaceConfig;

    @Mock
    private CargoVisibilityConfig cargoVisibilityConfig;

    @Mock
    SQSClient sqsClient;

    @Mock
    private CargoVisibilityValidator validator;

    @Mock
    private CsvParserUtil csvParserUtil;

    @Mock
    private InttraPrincipal actor;

    @Mock
    private NetworkParticipant networkParticipant;

    @Captor
    private ArgumentCaptor<String> fileNameCaptor;

    @Captor
    private ArgumentCaptor<String> contentCaptor;

    private CargoVisibilityService service;

    @BeforeEach
    void setUp() {
        service = new CargoVisibilityService(
                s3WorkspaceService,
                config,
                sqsClient,
                validator,
                csvParserUtil
        );

        // Default mocks
        when(cargoVisibilityConfig.getCargoVisibilitySubscriptionQueue()).thenReturn("test-queue");
        when(config.getS3WorkspaceConfig()).thenReturn(s3WorkspaceConfig);
        when(s3WorkspaceConfig.getBucket()).thenReturn("test-bucket");
        when(config.getCargoVisibilityConfig()).thenReturn(cargoVisibilityConfig);
        when(actor.getCompanyId()).thenReturn(123456);
    }

    @Nested
    @DisplayName("BuildSubscription Tests")
    class BuildSubscriptionTests {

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

            // Verify subscription was saved with correct data - capture both calls
            verify(s3WorkspaceService, times(2)).putObject(anyString(), fileNameCaptor.capture(), contentCaptor.capture());

            List<String> capturedContents = contentCaptor.getAllValues();
            String subscriptionJson = capturedContents.get(1); // Second call is the subscription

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

            // Verify subscription has BL reference only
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

            // Verify subscription has both references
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
    }

    @Nested
    @DisplayName("Permission Validation Tests")
    class PermissionValidationTests {

        @Test
        @DisplayName("should_throwException_when_permissionCheckFailsForJson")
        void shouldThrowExceptionWhenPermissionCheckFailsForJson() {
            // Given
            CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                    .carrierScac("MSCU")
                    .bookingNumber("BN123")
                    .billOfLadingNumber("BL456")
                    .build();
            List<CargoVisibilityRequest> requests = List.of(request);

            doThrow(new CargoVisibilityPermissionException(123456))
                    .when(validator).validatePermission(any(), any());

            // When/Then
            assertThatThrownBy(() -> service.processJsonSubmission(requests, actor))
                    .isInstanceOf(CargoVisibilityPermissionException.class);
        }

        @Test
        @DisplayName("should_throwException_when_permissionCheckFailsForCsv")
        void shouldThrowExceptionWhenPermissionCheckFailsForCsv() {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number\nMSCU,BN123,BL456";
            InputStream inputStream = new ByteArrayInputStream(csvContent.getBytes(StandardCharsets.UTF_8));

            doThrow(new CargoVisibilityPermissionException(123456))
                    .when(validator).validatePermission(any(), any());

            // When/Then
            assertThatThrownBy(() -> service.processCsvSubmission(inputStream, actor))
                    .isInstanceOf(CargoVisibilityPermissionException.class);
        }
    }

    @Nested
    @DisplayName("SQS Message Publishing Tests")
    class SqsMessagePublishingTests {

        @Test
        @DisplayName("should_publishMessageToQueue_when_processingSucceeds")
        void shouldPublishMessageToQueueWhenProcessingSucceeds() {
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
            doNothing().when(sqsClient).sendMessage(anyString(), anyString());

            // When
            CargoVisibilityBatchResponse response = service.processJsonSubmission(requests, actor);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getStatus()).isEqualTo("SUCCESS");

            // Verify message was sent to SQS queue
            verify(sqsClient, times(1)).sendMessage(anyString(), anyString());
        }

        @Test
        @DisplayName("should_notPublishMessageToQueue_when_validationFails")
        void shouldNotPublishMessageToQueueWhenValidationFails() {
            // Given
            CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                    .carrierScac("MSCU")
                    .bookingNumber("BN123")
                    .billOfLadingNumber("BL456")
                    .build();
            List<CargoVisibilityRequest> requests = List.of(request);

            doThrow(new CargoVisibilityPermissionException(123456))
                    .when(validator).validatePermission(any(), any());

            // When/Then
            assertThatThrownBy(() -> service.processJsonSubmission(requests, actor))
                    .isInstanceOf(CargoVisibilityPermissionException.class);

            // Verify no message was sent to SQS queue
            verify(sqsClient, times(0)).sendMessage(anyString(), anyString());
        }
    }
}
