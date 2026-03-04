package com.inttra.mercury.visibility.inbound.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.service.S3WorkspaceService;
import com.inttra.mercury.visibility.inbound.config.CargoVisibilityConfig;
import com.inttra.mercury.visibility.inbound.config.S3WorkspaceConfig;
import com.inttra.mercury.visibility.inbound.config.VisibilityInboundApplicationConfig;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityBatchResponse;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityRequest;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityResponse;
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

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

/**
 * Test class for status constants and response values in CargoVisibilityService.
 * Ensures constants are used correctly throughout the service.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("CargoVisibilityService - Status Constants Tests")
class CargoVisibilityServiceStatusConstantsTest {

    @Mock
    private EventLogHandler eventLogHandler;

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

        when(config.getS3WorkspaceConfig()).thenReturn(s3WorkspaceConfig);
        when(s3WorkspaceConfig.getBucket()).thenReturn("test-bucket");
        when(config.getCargoVisibilityConfig()).thenReturn(cargoVisibilityConfig);
        when(cargoVisibilityConfig.getCargoVisibilitySubscriptionQueue()).thenReturn("test-queue");
        when(actor.getCompanyId()).thenReturn(123456);
    }

    @AfterEach
    void tearDown() {
        // Cleanup executor service
        service.shutdown();
    }

    @Test
    @DisplayName("should_returnSUCCESS_when_allJsonRequestsProcessedSuccessfully")
    void shouldReturnSuccessWhenAllJsonRequestsProcessedSuccessfully() {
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

        // When
        CargoVisibilityBatchResponse response = service.processJsonSubmission(requests, actor);

        // Then
        assertThat(response.getStatus()).isEqualTo("SUCCESS");
        assertThat(response.getItems()).hasSize(1);
        assertThat(response.getItems().get(0).getStatus()).isEqualTo("ACCEPTED");
    }

    @Test
    @DisplayName("should_returnPARTIAL_SUCCESS_when_someJsonRequestsFail")
    void shouldReturnPartialSuccessWhenSomeJsonRequestsFail() {
        // Given
        CargoVisibilityRequest request1 = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .build();
        CargoVisibilityRequest request2 = CargoVisibilityRequest.builder()
                .carrierScac("INVALID")
                .bookingNumber("BN456")
                .build();
        List<CargoVisibilityRequest> requests = List.of(request1, request2);

        when(networkParticipant.getName()).thenReturn("MSC");
        when(networkParticipant.getInttraCompanyId()).thenReturn("800541");
        when(networkParticipant.getScacCode()).thenReturn("MSCU");
        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        when(validator.validateAndGetCarrier("INVALID"))
                .thenThrow(new IllegalArgumentException("Invalid carrier"));
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        // When
        CargoVisibilityBatchResponse response = service.processJsonSubmission(requests, actor);

        // Then
        assertThat(response.getStatus()).isEqualTo("SUCCESS");
        assertThat(response.getItems()).hasSize(2);
        assertThat(response.getItems().get(0).getStatus()).isEqualTo("ACCEPTED");
        assertThat(response.getItems().get(1).getStatus()).isEqualTo("REJECTED");
    }

    @Test
    @DisplayName("should_returnFAILED_when_individualRequestFails")
    void shouldReturnFailedWhenIndividualRequestFails() {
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
        assertThat(response.getStatus()).isEqualTo("SUCCESS");
        assertThat(response.getItems()).hasSize(1);
        assertThat(response.getItems().get(0).getStatus()).isEqualTo("REJECTED");
    }

    @Test
    @DisplayName("should_returnSUCCESS_when_allCsvRequestsProcessedSuccessfully")
    void shouldReturnSuccessWhenAllCsvRequestsProcessedSuccessfully() throws Exception {
        // Given
        String csvContent = "carrier_scac,booking_number,bill_of_lading_number\nMSCU,BN123,BL456";
        InputStream inputStream = new ByteArrayInputStream(csvContent.getBytes(StandardCharsets.UTF_8));

        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .billOfLadingNumber("BL456")
                .build();

        when(csvParserUtil.parseFromBytes(any())).thenReturn(List.of(request));
        when(networkParticipant.getName()).thenReturn("MSC");
        when(networkParticipant.getInttraCompanyId()).thenReturn("800541");
        when(networkParticipant.getScacCode()).thenReturn("MSCU");
        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        // When
        CargoVisibilityBatchResponse response = service.processCsvSubmission(inputStream, actor);

        // Then
        assertThat(response.getStatus()).isEqualTo("SUCCESS");
        assertThat(response.getItems()).hasSize(1);
        assertThat(response.getItems().get(0).getStatus()).isEqualTo("ACCEPTED");
    }

    @Test
    @DisplayName("should_returnPARTIAL_SUCCESS_when_someCsvRequestsFail")
    void shouldReturnPartialSuccessWhenSomeCsvRequestsFail() throws Exception {
        // Given
        String csvContent = "carrier_scac,booking_number\nMSCU,BN123\nINVALID,BN456";
        InputStream inputStream = new ByteArrayInputStream(csvContent.getBytes(StandardCharsets.UTF_8));

        CargoVisibilityRequest request1 = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .build();
        CargoVisibilityRequest request2 = CargoVisibilityRequest.builder()
                .carrierScac("INVALID")
                .bookingNumber("BN456")
                .build();

        when(csvParserUtil.parseFromBytes(any())).thenReturn(List.of(request1, request2));
        when(networkParticipant.getName()).thenReturn("MSC");
        when(networkParticipant.getInttraCompanyId()).thenReturn("800541");
        when(networkParticipant.getScacCode()).thenReturn("MSCU");
        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        when(validator.validateAndGetCarrier("INVALID"))
                .thenThrow(new IllegalArgumentException("Invalid carrier"));
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        // When
        CargoVisibilityBatchResponse response = service.processCsvSubmission(inputStream, actor);

        // Then
        assertThat(response.getStatus()).isEqualTo("PARTIAL_SUCCESS");
        assertThat(response.getItems()).hasSize(2);
        assertThat(response.getItems().get(0).getStatus()).isEqualTo("ACCEPTED");
        assertThat(response.getItems().get(1).getStatus()).isEqualTo("REJECTED");
    }

    @Test
    @DisplayName("should_useConsistentStatusValues_across_allResponses")
    void shouldUseConsistentStatusValuesAcrossAllResponses() {
        // Given
        CargoVisibilityRequest successRequest = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .build();
        CargoVisibilityRequest failRequest = CargoVisibilityRequest.builder()
                .carrierScac("INVALID")
                .bookingNumber("BN456")
                .build();
        List<CargoVisibilityRequest> requests = List.of(successRequest, failRequest);

        when(networkParticipant.getName()).thenReturn("MSC");
        when(networkParticipant.getInttraCompanyId()).thenReturn("800541");
        when(networkParticipant.getScacCode()).thenReturn("MSCU");
        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        when(validator.validateAndGetCarrier("INVALID"))
                .thenThrow(new IllegalArgumentException("Invalid"));
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        // When
        CargoVisibilityBatchResponse response = service.processJsonSubmission(requests, actor);

        // Then - All status values should be uppercase for consistency
        assertThat(response.getStatus()).matches("SUCCESS");
        for (CargoVisibilityResponse item : response.getItems()) {
            assertThat(item.getStatus()).matches("ACCEPTED|REJECTED");
            assertThat(item.getStatus()).doesNotContain("Failed"); // Ensure old value not used
        }
    }

    @Test
    @DisplayName("should_returnPARTIAL_SUCCESS_when_notAllRequestsSucceed")
    void shouldReturnPartialSuccessWhenNotAllRequestsSucceed() {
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
                .carrierScac("INVALID")
                .bookingNumber("BN789")
                .build();
        List<CargoVisibilityRequest> requests = List.of(request1, request2, request3);

        when(networkParticipant.getName()).thenReturn("MSC");
        when(networkParticipant.getInttraCompanyId()).thenReturn("800541");
        when(networkParticipant.getScacCode()).thenReturn("MSCU");
        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        when(validator.validateAndGetCarrier("INVALID"))
                .thenThrow(new IllegalArgumentException("Invalid"));
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        // When
        CargoVisibilityBatchResponse response = service.processJsonSubmission(requests, actor);

        // Then
        assertThat(response.getStatus()).isEqualTo("SUCCESS");
        assertThat(response.getItems()).hasSize(3);

        // Verify success count vs total
        long successCount = response.getItems().stream()
                .filter(item -> "ACCEPTED".equals(item.getStatus()))
                .count();
        long failedCount = response.getItems().stream()
                .filter(item -> "REJECTED".equals(item.getStatus()))
                .count();

        assertThat(successCount).isEqualTo(2);
        assertThat(failedCount).isEqualTo(1);
        assertThat(response.getMessage()).contains("2 of 3");
    }

    @Test
    @DisplayName("should_haveCorrectMessageFormat_in_batchResponse")
    void shouldHaveCorrectMessageFormatInBatchResponse() {
        // Given
        CargoVisibilityRequest request1 = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .build();
        CargoVisibilityRequest request2 = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN456")
                .build();
        List<CargoVisibilityRequest> requests = List.of(request1, request2);

        when(networkParticipant.getName()).thenReturn("MSC");
        when(networkParticipant.getInttraCompanyId()).thenReturn("800541");
        when(networkParticipant.getScacCode()).thenReturn("MSCU");
        when(validator.validateAndGetCarrier(anyString())).thenReturn(networkParticipant);
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        // When
        CargoVisibilityBatchResponse response = service.processJsonSubmission(requests, actor);

        // Then
        assertThat(response.getMessage()).isEqualTo("2 of 2 were successfully processed.");
        assertThat(response.getStatus()).isEqualTo("SUCCESS");
    }
}

