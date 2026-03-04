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
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityBatchResponse;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityRequest;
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

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static com.inttra.mercury.visibility.inbound.service.CargoVisibilityService.COMPONENT_CARGO_VISIBILITY_API;
import static org.assertj.core.api.Assertions.assertThat;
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
 * Test class focused on event logging functionality in CargoVisibilityService.
 * Tests all scenarios related to EventLogHandler integration including
 * success and failure logging.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("CargoVisibilityService - Event Logging Tests")
class CargoVisibilityServiceEventLoggingTest {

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

    @Captor
    private ArgumentCaptor<MetaData> metaDataCaptor;


    @Captor
    private ArgumentCaptor<Map<String, String>> tokensCaptor;

    @Captor
    private ArgumentCaptor<Exception> exceptionCaptor;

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
    @DisplayName("should_logSuccessEvent_when_jsonProcessingSucceeds")
    void shouldLogSuccessEventWhenJsonProcessingSucceeds() {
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
        service.processJsonSubmission(requests, actor);

        // Then
        verify(eventLogHandler, times(1)).logEvent(
                any(MetaData.class),
                eq(null),
                eq(COMPONENT_CARGO_VISIBILITY_API),
                eq(true),
                any(Map.class),
                eq(null)
        );
    }

    @Test
    @DisplayName("should_logSuccessEvent_with_correctTokens")
    void shouldLogSuccessEventWithCorrectTokens() {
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
        service.processJsonSubmission(requests, actor);

        // Then
        verify(eventLogHandler).logEvent(
                any(MetaData.class),
                eq(null),
                eq(COMPONENT_CARGO_VISIBILITY_API),
                eq(true),
                tokensCaptor.capture(),
                eq(null)
        );

        Map<String, String> tokens = tokensCaptor.getValue();
        assertThat(tokens).isNotNull();
        assertThat(tokens.get("scac")).isEqualTo("MSCU");
        assertThat(tokens.get("carrierBookingReference")).isEqualTo("BN123");
        assertThat(tokens.get("billOfLadingReference")).isEqualTo("BL456");
    }

    @Test
    @DisplayName("should_logSuccessEvent_with_correctMetaData")
    void shouldLogSuccessEventWithCorrectMetaData() {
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
        verify(eventLogHandler).logEvent(
                metaDataCaptor.capture(),
                eq(null),
                eq(COMPONENT_CARGO_VISIBILITY_API),
                eq(true),
                any(Map.class),
                eq(null)
        );

        MetaData metaData = metaDataCaptor.getValue();
        assertThat(metaData).isNotNull();
        assertThat(metaData.getComponent()).isEqualTo(COMPONENT_CARGO_VISIBILITY_API);
        assertThat(metaData.getBucket()).isEqualTo("test-bucket");
    }

    @Test
    @DisplayName("should_logMultipleSuccessEvents_when_processingMultipleRequests")
    void shouldLogMultipleSuccessEventsWhenProcessingMultipleRequests() {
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
        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        // When
        service.processJsonSubmission(requests, actor);

        // Then
        verify(eventLogHandler, times(2)).logEvent(
                any(MetaData.class),
                eq(null),
                eq(COMPONENT_CARGO_VISIBILITY_API),
                eq(true),
                any(Map.class),
                eq(null)
        );
    }

    @Test
    @DisplayName("should_logSuccessEvent_when_csvProcessingSucceeds")
    void shouldLogSuccessEventWhenCsvProcessingSucceeds() throws Exception {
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
        service.processCsvSubmission(inputStream, actor);

        // Then
        verify(eventLogHandler, times(1)).logEvent(
                any(MetaData.class),
                eq(null),
                eq(COMPONENT_CARGO_VISIBILITY_API),
                eq(true),
                any(Map.class),
                eq(null)
        );
    }

    @Test
    @DisplayName("should_logFailureEvent_when_carrierValidationFails")
    void shouldLogFailureEventWhenCarrierValidationFails() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("INVALID")
                .bookingNumber("BN123")
                .build();
        List<CargoVisibilityRequest> requests = List.of(request);

        IllegalArgumentException exception = new IllegalArgumentException("Invalid carrier");
        doThrow(exception).when(validator).validateAndGetCarrier("INVALID");

        // When
        service.processJsonSubmission(requests, actor);

        // Then
        verify(eventLogHandler, times(1)).logEvent(
                any(MetaData.class),
                eq(null),
                eq(COMPONENT_CARGO_VISIBILITY_API),
                eq(false),
                any(Map.class),
                any(Exception.class)
        );
    }

    @Test
    @DisplayName("should_logFailureEvent_with_correctException")
    void shouldLogFailureEventWithCorrectException() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .build();
        List<CargoVisibilityRequest> requests = List.of(request);

        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        IllegalArgumentException exception = new IllegalArgumentException("Missing required fields");
        doThrow(exception).when(validator).validateRequest(any());

        // When
        service.processJsonSubmission(requests, actor);

        // Then
        verify(eventLogHandler).logEvent(
                any(MetaData.class),
                eq(null),
                eq(COMPONENT_CARGO_VISIBILITY_API),
                eq(false),
                any(Map.class),
                exceptionCaptor.capture()
        );

        Exception capturedException = exceptionCaptor.getValue();
        assertThat(capturedException).isNotNull();
        assertThat(capturedException).isInstanceOf(IllegalArgumentException.class);
        assertThat(capturedException.getMessage()).isEqualTo("Missing required fields");
    }

    @Test
    @DisplayName("should_logFailureEvent_with_correctTokens")
    void shouldLogFailureEventWithCorrectTokens() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .billOfLadingNumber("BL456")
                .build();
        List<CargoVisibilityRequest> requests = List.of(request);

        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        doThrow(new IllegalArgumentException("Validation failed")).when(validator).validateRequest(any());

        // When
        service.processJsonSubmission(requests, actor);

        // Then
        verify(eventLogHandler).logEvent(
                any(MetaData.class),
                eq(null),
                eq(COMPONENT_CARGO_VISIBILITY_API),
                eq(false),
                tokensCaptor.capture(),
                any(Exception.class)
        );

        Map<String, String> tokens = tokensCaptor.getValue();
        assertThat(tokens).isNotNull();
        assertThat(tokens.get("scac")).isEqualTo("MSCU");
        assertThat(tokens.get("carrierBookingReference")).isEqualTo("BN123");
        assertThat(tokens.get("billOfLadingReference")).isEqualTo("BL456");
    }

    @Test
    @DisplayName("should_logMultipleFailureEvents_when_multipleRequestsFail")
    void shouldLogMultipleFailureEventsWhenMultipleRequestsFail() {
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

        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        doThrow(new IllegalArgumentException("Validation failed")).when(validator).validateRequest(any());

        // When
        service.processJsonSubmission(requests, actor);

        // Then
        verify(eventLogHandler, times(2)).logEvent(
                any(MetaData.class),
                eq(null),
                eq(COMPONENT_CARGO_VISIBILITY_API),
                eq(false),
                any(Map.class),
                any(Exception.class)
        );
    }

    @Test
    @DisplayName("should_logFailureEvent_when_csvProcessingFails")
    void shouldLogFailureEventWhenCsvProcessingFails() throws Exception {
        // Given
        String csvContent = "carrier_scac,booking_number,bill_of_lading_number\nMSCU,BN123,BL456";
        InputStream inputStream = new ByteArrayInputStream(csvContent.getBytes(StandardCharsets.UTF_8));

        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .billOfLadingNumber("BL456")
                .build();

        when(csvParserUtil.parseFromBytes(any())).thenReturn(List.of(request));
        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        doThrow(new IllegalArgumentException("Validation failed")).when(validator).validateRequest(any());

        // When
        service.processCsvSubmission(inputStream, actor);

        // Then
        verify(eventLogHandler, times(1)).logEvent(
                any(MetaData.class),
                eq(null),
                eq(COMPONENT_CARGO_VISIBILITY_API),
                eq(false),
                any(Map.class),
                any(Exception.class)
        );
    }

    @Test
    @DisplayName("should_logBothSuccessAndFailure_when_partialProcessingSucceeds")
    void shouldLogBothSuccessAndFailureWhenPartialProcessingSucceeds() {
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

        // Verify one success and one failure event logged
        verify(eventLogHandler, times(1)).logEvent(
                any(MetaData.class),
                eq(null),
                eq(COMPONENT_CARGO_VISIBILITY_API),
                eq(true),
                any(Map.class),
                eq(null)
        );

        verify(eventLogHandler, times(1)).logEvent(
                any(MetaData.class),
                eq(null),
                eq(COMPONENT_CARGO_VISIBILITY_API),
                eq(false),
                any(Map.class),
                any(Exception.class)
        );
    }

    @Test
    @DisplayName("should_notLogSuccess_when_allRequestsFail")
    void shouldNotLogSuccessWhenAllRequestsFail() {
        // Given
        CargoVisibilityRequest request1 = CargoVisibilityRequest.builder()
                .carrierScac("INVALID1")
                .bookingNumber("BN123")
                .build();
        CargoVisibilityRequest request2 = CargoVisibilityRequest.builder()
                .carrierScac("INVALID2")
                .bookingNumber("BN456")
                .build();
        List<CargoVisibilityRequest> requests = List.of(request1, request2);

        doThrow(new IllegalArgumentException("Invalid carrier")).when(validator).validateAndGetCarrier(anyString());

        // When
        service.processJsonSubmission(requests, actor);

        // Then
        // Verify no success events logged
        verify(eventLogHandler, never()).logEvent(
                any(MetaData.class),
                eq(null),
                eq(COMPONENT_CARGO_VISIBILITY_API),
                eq(true),
                any(Map.class),
                eq(null)
        );

        // Verify two failure events logged
        verify(eventLogHandler, times(2)).logEvent(
                any(MetaData.class),
                eq(null),
                eq(COMPONENT_CARGO_VISIBILITY_API),
                eq(false),
                any(Map.class),
                any(Exception.class)
        );
    }

    @Test
    @DisplayName("should_useCorrectComponentName_for_successEvents")
    void shouldUseCorrectComponentNameForSuccessEvents() {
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
        verify(eventLogHandler).logEvent(
                any(MetaData.class),
                eq(null),
                eq("cargo-visibility-api"),
                eq(true),
                any(Map.class),
                eq(null)
        );
    }

    @Test
    @DisplayName("should_useCorrectComponentName_for_failureEvents")
    void shouldUseCorrectComponentNameForFailureEvents() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("INVALID")
                .bookingNumber("BN123")
                .build();
        List<CargoVisibilityRequest> requests = List.of(request);

        doThrow(new IllegalArgumentException("Invalid")).when(validator).validateAndGetCarrier("INVALID");

        // When
        service.processJsonSubmission(requests, actor);

        // Then
        verify(eventLogHandler).logEvent(
                any(MetaData.class),
                eq(null),
                eq("cargo-visibility-api"),
                eq(false),
                any(Map.class),
                any(Exception.class)
        );
    }
}

