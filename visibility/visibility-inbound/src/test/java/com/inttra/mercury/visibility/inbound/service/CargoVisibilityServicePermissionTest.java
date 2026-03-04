package com.inttra.mercury.visibility.inbound.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.service.S3WorkspaceService;
import com.inttra.mercury.visibility.inbound.config.CargoVisibilityConfig;
import com.inttra.mercury.visibility.inbound.config.S3WorkspaceConfig;
import com.inttra.mercury.visibility.inbound.config.VisibilityInboundApplicationConfig;
import com.inttra.mercury.visibility.inbound.exception.CargoVisibilityPermissionException;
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
import java.util.List;
import java.util.Map;

import static com.inttra.mercury.visibility.inbound.service.CargoVisibilityService.COMPONENT_CARGO_VISIBILITY_API;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

/**
 * Test class focused on permission validation in CargoVisibilityService.
 * Tests all scenarios related to checking cargo visibility permissions
 * for different submission types (JSON and CSV).
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("CargoVisibilityService - Permission Validation Tests")
class CargoVisibilityServicePermissionTest {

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

    @Test
    @DisplayName("should_throwException_when_permissionCheckFailsForMultipleJsonRequests")
    void shouldThrowExceptionWhenPermissionCheckFailsForMultipleJsonRequests() {
        // Given
        CargoVisibilityRequest request1 = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .build();
        CargoVisibilityRequest request2 = CargoVisibilityRequest.builder()
                .carrierScac("HLCU")
                .bookingNumber("BN456")
                .build();
        List<CargoVisibilityRequest> requests = List.of(request1, request2);

        doThrow(new CargoVisibilityPermissionException(123456))
                .when(validator).validatePermission(any(), any());

        // When/Then
        assertThatThrownBy(() -> service.processJsonSubmission(requests, actor))
                .isInstanceOf(CargoVisibilityPermissionException.class);
    }

    @Test
    @DisplayName("should_throwException_when_actorCompanyIdIsNull")
    void shouldThrowExceptionWhenActorCompanyIdIsNull() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .build();
        List<CargoVisibilityRequest> requests = List.of(request);

        when(actor.getCompanyId()).thenReturn(null);
        doThrow(new CargoVisibilityPermissionException(null))
                .when(validator).validatePermission(any(), any());

        // When/Then
        assertThatThrownBy(() -> service.processJsonSubmission(requests, actor))
                .isInstanceOf(CargoVisibilityPermissionException.class);
    }
}

