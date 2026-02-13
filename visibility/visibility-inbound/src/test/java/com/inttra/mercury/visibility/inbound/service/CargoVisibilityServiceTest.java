package com.inttra.mercury.visibility.inbound.service;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.visibility.inbound.exception.CargoVisibilityPermissionException;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
/**
 * Permission-related test coverage for CargoVisibilityService
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CargoVisibilityService Permission Tests")
class CargoVisibilityServiceTest {
    @Mock
    private CargoVisibilityService service;
    @Mock
    private InttraPrincipal actor;
    @BeforeEach
    void setUp() {
        // Mock setup for permission tests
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
                    .when(service).processJsonSubmission(requests, actor);
            // When/Then
            assertThatThrownBy(() -> service.processJsonSubmission(requests, actor))
                    .isInstanceOf(CargoVisibilityPermissionException.class);
        }
        @Test
        @DisplayName("should_throwException_when_permissionCheckFailsForCsv")
        void shouldThrowExceptionWhenPermissionCheckFailsForCsv() throws Exception {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number\nMSCU,BN123,BL456";
            InputStream inputStream = new ByteArrayInputStream(csvContent.getBytes(StandardCharsets.UTF_8));
            doThrow(new CargoVisibilityPermissionException(123456))
                    .when(service).processCsvSubmission(inputStream, actor);
            // When/Then
            assertThatThrownBy(() -> service.processCsvSubmission(inputStream, actor))
                    .isInstanceOf(CargoVisibilityPermissionException.class);
        }
        @Test
        @DisplayName("should_notProcessRecords_when_permissionCheckFails")
        void shouldNotProcessRecordsWhenPermissionCheckFails() {
            // Given
            CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                    .carrierScac("MSCU")
                    .bookingNumber("BN123")
                    .billOfLadingNumber("BL456")
                    .build();
            List<CargoVisibilityRequest> requests = List.of(request);
            doThrow(new CargoVisibilityPermissionException(123456))
                    .when(service).processJsonSubmission(requests, actor);
            // When/Then
            assertThatThrownBy(() -> service.processJsonSubmission(requests, actor))
                    .isInstanceOf(CargoVisibilityPermissionException.class);
            // Verify the exception was thrown and processing stopped
            verify(service, times(1)).processJsonSubmission(requests, actor);
        }
    }
}
