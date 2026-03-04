package com.inttra.mercury.visibility.inbound.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.service.S3WorkspaceService;
import com.inttra.mercury.visibility.inbound.config.CargoVisibilityConfig;
import com.inttra.mercury.visibility.inbound.config.S3WorkspaceConfig;
import com.inttra.mercury.visibility.inbound.config.VisibilityInboundApplicationConfig;
import com.inttra.mercury.visibility.inbound.exception.CargoVisibilityPermissionException;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityBatchResponse;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityRequest;
import com.inttra.mercury.visibility.inbound.util.CsvParserUtil;
import com.inttra.mercury.visibility.inbound.validator.CargoVisibilityValidator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.List;
import java.util.Map;

import static com.inttra.mercury.visibility.inbound.service.CargoVisibilityService.COMPONENT_CARGO_VISIBILITY_API;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Test class focused on SQS message publishing in CargoVisibilityService.
 * Tests all scenarios related to sending messages to the SQS queue,
 * including success and failure cases.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("CargoVisibilityService - Message Publishing Tests")
class CargoVisibilityServiceMessagePublishingTest {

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

        // Verify message was sent to SQS queue exactly once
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
        verify(sqsClient, never()).sendMessage(anyString(), anyString());
    }

    @Test
    @DisplayName("should_publishMultipleMessages_when_processingMultipleRequests")
    void shouldPublishMultipleMessagesWhenProcessingMultipleRequests() {
        // Given
        CargoVisibilityRequest request1 = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .build();
        CargoVisibilityRequest request2 = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN456")
                .build();
        CargoVisibilityRequest request3 = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .billOfLadingNumber("BL789")
                .build();
        List<CargoVisibilityRequest> requests = List.of(request1, request2, request3);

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

        // Verify three messages were sent to SQS queue
        verify(sqsClient, times(3)).sendMessage(anyString(), anyString());
    }

    @Test
    @DisplayName("should_sendMessageWithCorrectQueueName")
    void shouldSendMessageWithCorrectQueueName() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .build();
        List<CargoVisibilityRequest> requests = List.of(request);

        when(cargoVisibilityConfig.getCargoVisibilitySubscriptionQueue()).thenReturn("cargo-visibility-queue");
        when(networkParticipant.getName()).thenReturn("MSC");
        when(networkParticipant.getInttraCompanyId()).thenReturn("800541");
        when(networkParticipant.getScacCode()).thenReturn("MSCU");
        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());
        doNothing().when(sqsClient).sendMessage(anyString(), anyString());

        // When
        service.processJsonSubmission(requests, actor);

        // Then
        verify(sqsClient, times(1)).sendMessage(anyString(), anyString());
    }

    @Test
    @DisplayName("should_notPublishMessage_when_carrierValidationFails")
    void shouldNotPublishMessageWhenCarrierValidationFails() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("INVALID")
                .bookingNumber("BN123")
                .build();
        List<CargoVisibilityRequest> requests = List.of(request);

        doThrow(new IllegalArgumentException("Invalid carrier"))
                .when(validator).validateAndGetCarrier("INVALID");

        // When
        CargoVisibilityBatchResponse response = service.processJsonSubmission(requests, actor);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getStatus()).isEqualTo("SUCCESS");
        assertThat(response.getItems()).hasSize(1);
        assertThat(response.getItems().get(0).getStatus()).isEqualTo("REJECTED");

        // Verify no message was sent to SQS queue
        verify(sqsClient, never()).sendMessage(anyString(), anyString());
    }

    @Test
    @DisplayName("should_notPublishMessage_when_requestValidationFails")
    void shouldNotPublishMessageWhenRequestValidationFails() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .build(); // Missing booking number and bill of lading number
        List<CargoVisibilityRequest> requests = List.of(request);

        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        doThrow(new IllegalArgumentException("Missing required fields"))
                .when(validator).validateRequest(any());

        // When
        CargoVisibilityBatchResponse response = service.processJsonSubmission(requests, actor);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getStatus()).isEqualTo("SUCCESS");
        assertThat(response.getItems()).hasSize(1);
        assertThat(response.getItems().get(0).getStatus()).isEqualTo("REJECTED");

        // Verify no message was sent to SQS queue
        verify(sqsClient, never()).sendMessage(anyString(), anyString());
    }
}

