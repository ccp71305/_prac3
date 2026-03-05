package com.inttra.mercury.visibility.inbound.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.service.S3WorkspaceService;
import com.inttra.mercury.visibility.inbound.config.CargoVisibilityConfig;
import com.inttra.mercury.visibility.inbound.config.S3WorkspaceConfig;
import com.inttra.mercury.visibility.inbound.config.VisibilityInboundApplicationConfig;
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

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Test class for input validation in CargoVisibilityService.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("CargoVisibilityService - Input Validation Tests")
class CargoVisibilityServiceInputValidationTest {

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
    @DisplayName("should_throwIllegalArgumentException_when_jsonRequestsIsNull")
    void shouldThrowIllegalArgumentExceptionWhenJsonRequestsIsNull() {
        // When/Then
        assertThatThrownBy(() -> service.processJsonSubmission(null, actor))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Requests cannot be null or empty");
    }

    @Test
    @DisplayName("should_throwIllegalArgumentException_when_jsonRequestsIsEmpty")
    void shouldThrowIllegalArgumentExceptionWhenJsonRequestsIsEmpty() {
        // Given
        List<CargoVisibilityRequest> emptyRequests = new ArrayList<>();

        // When/Then
        assertThatThrownBy(() -> service.processJsonSubmission(emptyRequests, actor))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Requests cannot be null or empty");
    }

    @Test
    @DisplayName("should_throwIllegalArgumentException_when_jsonActorIsNull")
    void shouldThrowIllegalArgumentExceptionWhenJsonActorIsNull() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .build();
        List<CargoVisibilityRequest> requests = List.of(request);

        // When/Then
        assertThatThrownBy(() -> service.processJsonSubmission(requests, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Actor cannot be null");
    }

    @Test
    @DisplayName("should_throwIllegalArgumentException_when_csvInputStreamIsNull")
    void shouldThrowIllegalArgumentExceptionWhenCsvInputStreamIsNull() {
        // When/Then
        assertThatThrownBy(() -> service.processCsvSubmission(null, actor))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("InputStream cannot be null");
    }

    @Test
    @DisplayName("should_throwIllegalArgumentException_when_csvActorIsNull")
    void shouldThrowIllegalArgumentExceptionWhenCsvActorIsNull() {
        // Given
        String csvContent = "carrier_scac,booking_number,bill_of_lading_number\nMSCU,BN123,BL456";
        InputStream inputStream = new ByteArrayInputStream(csvContent.getBytes(StandardCharsets.UTF_8));

        // When/Then
        assertThatThrownBy(() -> service.processCsvSubmission(inputStream, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Actor cannot be null");
    }

    @Test
    @DisplayName("should_throwIllegalArgumentException_when_bothJsonRequestsAndActorAreNull")
    void shouldThrowIllegalArgumentExceptionWhenBothJsonRequestsAndActorAreNull() {
        // When/Then - Should fail on requests first (fail-fast)
        assertThatThrownBy(() -> service.processJsonSubmission(null, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Requests cannot be null or empty");
    }

    @Test
    @DisplayName("should_throwIllegalArgumentException_when_bothCsvInputStreamAndActorAreNull")
    void shouldThrowIllegalArgumentExceptionWhenBothCsvInputStreamAndActorAreNull() {
        // When/Then - Should fail on inputStream first (fail-fast)
        assertThatThrownBy(() -> service.processCsvSubmission(null, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("InputStream cannot be null");
    }

    @Test
    @DisplayName("should_validateInputsBeforeProcessing_for_jsonSubmission")
    void shouldValidateInputsBeforeProcessingForJsonSubmission() {
        // Given
        List<CargoVisibilityRequest> emptyList = List.of();

        // When/Then - Should throw before any processing
        assertThatThrownBy(() -> service.processJsonSubmission(emptyList, actor))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Requests cannot be null or empty");

        // Verify no processing occurred (no S3 calls, no validation calls, etc.)
        // This is implicit - if validation failed early, other mocks won't be called
    }

    @Test
    @DisplayName("should_validateInputsBeforeProcessing_for_csvSubmission")
    void shouldValidateInputsBeforeProcessingForCsvSubmission() {
        // When/Then - Should throw before any processing
        assertThatThrownBy(() -> service.processCsvSubmission(null, actor))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("InputStream cannot be null");

        // Verify no processing occurred
        // This is implicit - if validation failed early, other mocks won't be called
    }

    @Test
    @DisplayName("should_haveCorrectExceptionType_for_nullJsonRequests")
    void shouldHaveCorrectExceptionTypeForNullJsonRequests() {
        // When
        Throwable thrown = null;
        try {
            service.processJsonSubmission(null, actor);
        } catch (Exception e) {
            thrown = e;
        }

        // Then
        assertThat(thrown).isNotNull();
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
        assertThat(thrown.getMessage()).contains("Requests");
        assertThat(thrown.getMessage()).contains("null");
    }

    @Test
    @DisplayName("should_haveCorrectExceptionType_for_nullCsvInputStream")
    void shouldHaveCorrectExceptionTypeForNullCsvInputStream() {
        // When
        Throwable thrown = null;
        try {
            service.processCsvSubmission(null, actor);
        } catch (Exception e) {
            thrown = e;
        }

        // Then
        assertThat(thrown).isNotNull();
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
        assertThat(thrown.getMessage()).contains("InputStream");
        assertThat(thrown.getMessage()).contains("null");
    }

    @Test
    @DisplayName("should_throwException_when_csvMissingRequiredHeader")
    void shouldThrowExceptionWhenCsvMissingRequiredHeader() throws Exception {
        // Given - CSV without header (data starts immediately)
        String csvContent = "MSCU,BN123,BL456\n" +
                "MAEU,BN789,BL012";
        byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);
        InputStream inputStream = new ByteArrayInputStream(csvBytes);

        // Mock CSV parser to throw exception when header is missing
        // Note: Service calls inputStream.readAllBytes() first, creating a new byte array,
        // then calls parseFromBytes() - so we need to use any(byte[].class) matcher
        when(csvParserUtil.parseFromBytes(any(byte[].class)))
                .thenThrow(new IllegalArgumentException(
                        "Invalid CSV format: Missing required header. Expected format: carrier_scac,booking_number,bill_of_lading_number. Found: MSCU,BN123,BL456"
                ));

        // When/Then
        assertThatThrownBy(() -> service.processCsvSubmission(inputStream, actor))
                .isInstanceOf(Exception.class)
                .hasMessageContaining("Invalid CSV format")
                .hasMessageContaining("Missing required header");
    }

    @Test
    @DisplayName("should_throwException_when_csvHeaderIsMalformed")
    void shouldThrowExceptionWhenCsvHeaderIsMalformed() throws Exception {
        // Given - CSV with incorrect header
        String csvContent = "scac,booking,bol\n" +
                "MSCU,BN123,BL456";
        byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);
        InputStream inputStream = new ByteArrayInputStream(csvBytes);

        // Mock CSV parser to throw exception when header format is wrong
        // Note: Service calls inputStream.readAllBytes() first, creating a new byte array,
        // then calls parseFromBytes() - so we need to use any(byte[].class) matcher
        when(csvParserUtil.parseFromBytes(any(byte[].class)))
                .thenThrow(new IllegalArgumentException(
                        "Invalid CSV format: Missing required header. Expected format: carrier_scac,booking_number,bill_of_lading_number. Found: scac,booking,bol"
                ));

        // When/Then
        assertThatThrownBy(() -> service.processCsvSubmission(inputStream, actor))
                .isInstanceOf(Exception.class)
                .hasMessageContaining("Invalid CSV format");
    }
}

