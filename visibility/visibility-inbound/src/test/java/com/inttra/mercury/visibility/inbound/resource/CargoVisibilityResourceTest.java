package com.inttra.mercury.visibility.inbound.resource;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.visibility.inbound.exception.CargoVisibilityPermissionException;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityBatchResponse;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityRequest;
import com.inttra.mercury.visibility.inbound.service.CargoVisibilityService;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.glassfish.jersey.media.multipart.FormDataContentDisposition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("CargoVisibilityResource Tests")
class CargoVisibilityResourceTest {

    private CargoVisibilityResource resource;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private CargoVisibilityService cargoVisibilityService;

    @Mock
    private FormDataContentDisposition fileDetail;

    private InttraPrincipal inttraPrincipal;

    @BeforeEach
    void setUp() {
        inttraPrincipal = new InttraPrincipal();
        inttraPrincipal.setCompanyId(802435);
        resource = new CargoVisibilityResource(cargoVisibilityService);

        // Default mock behavior
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
    }

    // ========================================
    // JSON Submission Tests
    // ========================================

    @Test
    @DisplayName("should_returnSuccess_when_singleJsonRecordProvided")
    void shouldReturnSuccessWhenSingleJsonRecordProvided() {
            // Given
            List<CargoVisibilityRequest> requests = List.of(
                    CargoVisibilityRequest.builder()
                            .carrierScac("MSCU")
                            .bookingNumber("BKG123456")
                            .billOfLadingNumber("BL789012")
                            .build()
            );

            CargoVisibilityBatchResponse expectedResponse = CargoVisibilityBatchResponse.builder()
                    .status("SUCCESS")
                    .message("Processed 1 out of 1 records")
                    .build();

            when(cargoVisibilityService.processJsonSubmission(requests, inttraPrincipal))
                    .thenReturn(expectedResponse);

            // When
            Response response = resource.submitCargoVisibilityJson(securityContext, requests);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getStatus()).isEqualTo(200);
            assertThat(response.getEntity()).isInstanceOf(CargoVisibilityBatchResponse.class);

            CargoVisibilityBatchResponse responseEntity = (CargoVisibilityBatchResponse) response.getEntity();
            assertThat(responseEntity.getStatus()).isEqualTo("SUCCESS");

            verify(cargoVisibilityService).processJsonSubmission(requests, inttraPrincipal);
        }

        @Test
        @DisplayName("should_returnSuccess_when_multipleJsonRecordsProvided")
        void shouldReturnSuccessWhenMultipleJsonRecordsProvided() {
            // Given
            List<CargoVisibilityRequest> requests = Arrays.asList(
                    CargoVisibilityRequest.builder()
                            .carrierScac("MSCU")
                            .bookingNumber("BKG123456")
                            .billOfLadingNumber("BL789012")
                            .build(),
                    CargoVisibilityRequest.builder()
                            .carrierScac("MAEU")
                            .bookingNumber("BKG654321")
                            .billOfLadingNumber("BL210987")
                            .build(),
                    CargoVisibilityRequest.builder()
                            .carrierScac("COSCO")
                            .bookingNumber("BKG111222")
                            .billOfLadingNumber("BL333444")
                            .build()
            );

            CargoVisibilityBatchResponse expectedResponse = CargoVisibilityBatchResponse.builder()
                    .status("SUCCESS")
                    .message("Processed 3 out of 3 records")
                    .build();

            when(cargoVisibilityService.processJsonSubmission(requests, inttraPrincipal))
                    .thenReturn(expectedResponse);

            // When
            Response response = resource.submitCargoVisibilityJson(securityContext, requests);

            // Then
            assertThat(response.getStatus()).isEqualTo(200);
            CargoVisibilityBatchResponse responseEntity = (CargoVisibilityBatchResponse) response.getEntity();
            assertThat(responseEntity.getStatus()).isEqualTo("SUCCESS");
        }

        @Test
        @DisplayName("should_returnError_when_emptyJsonListProvided")
        @Disabled("Ignored until further implementation of validation logic in resource")
        void shouldReturnErrorWhenEmptyJsonListProvided() {
            // Given
            List<CargoVisibilityRequest> requests = Collections.emptyList();

            // When
            Response response = resource.submitCargoVisibilityJson(securityContext, requests);

            // Then
            assertThat(response.getStatus()).isEqualTo(400);
            CargoVisibilityBatchResponse responseEntity = (CargoVisibilityBatchResponse) response.getEntity();
            assertThat(responseEntity.getStatus()).isEqualTo("ERROR");
            assertThat(responseEntity.getMessage()).contains("At least one request is required");

            verify(cargoVisibilityService, never()).processJsonSubmission(any(), any());
        }

        @Test
        @DisplayName("should_returnError_when_nullJsonListProvided")
        void shouldReturnErrorWhenNullJsonListProvided() {
            // When
            Response response = resource.submitCargoVisibilityJson(securityContext, null);

            // Then
            assertThat(response.getStatus()).isEqualTo(400);
            CargoVisibilityBatchResponse responseEntity = (CargoVisibilityBatchResponse) response.getEntity();
            assertThat(responseEntity.getStatus()).isEqualTo("ERROR");

            verify(cargoVisibilityService, never()).processJsonSubmission(any(), any());
        }

        @Test
        @DisplayName("should_returnForbidden_when_jsonPermissionDenied")
        void shouldReturnForbiddenWhenJsonPermissionDenied() {
            // Given
            List<CargoVisibilityRequest> requests = List.of(
                    CargoVisibilityRequest.builder().carrierScac("MSCU").build()
            );

            when(cargoVisibilityService.processJsonSubmission(requests, inttraPrincipal))
                    .thenThrow(new CargoVisibilityPermissionException(802435));

            // When
            Response response = resource.submitCargoVisibilityJson(securityContext, requests);

            // Then
            assertThat(response.getStatus()).isEqualTo(403);
            CargoVisibilityBatchResponse responseEntity = (CargoVisibilityBatchResponse) response.getEntity();
            assertThat(responseEntity.getStatus()).isEqualTo("ERROR");
        }

        @Test
        @DisplayName("should_returnInternalServerError_when_unexpectedJsonExceptionOccurs")
        void shouldReturnInternalServerErrorWhenUnexpectedJsonExceptionOccurs() {
            // Given
            List<CargoVisibilityRequest> requests = List.of(
                    CargoVisibilityRequest.builder().carrierScac("MSCU").build()
            );

            when(cargoVisibilityService.processJsonSubmission(requests, inttraPrincipal))
                    .thenThrow(new RuntimeException("Unexpected error"));

            // When
            Response response = resource.submitCargoVisibilityJson(securityContext, requests);

            // Then
            assertThat(response.getStatus()).isEqualTo(500);
            CargoVisibilityBatchResponse responseEntity = (CargoVisibilityBatchResponse) response.getEntity();
            assertThat(responseEntity.getStatus()).isEqualTo("ERROR");
            assertThat(responseEntity.getMessage()).contains("Unexpected error");
        }

    // ========================================
    // CSV Submission Tests
    // ========================================

    @Test
    @DisplayName("should_returnSuccess_when_validCsvFileProvided")
    void shouldReturnSuccessWhenValidCsvFileProvided() throws Exception {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number\n" +
                    "MSCU,BKG123456,BL789012\n" +
                    "MAEU,BKG654321,BL210987\n";
            InputStream inputStream = new ByteArrayInputStream(csvContent.getBytes(StandardCharsets.UTF_8));

            when(fileDetail.getFileName()).thenReturn("test.csv");

            CargoVisibilityBatchResponse expectedResponse = CargoVisibilityBatchResponse.builder()
                    .status("SUCCESS")
                    .message("Processed 2 out of 2 records")
                    .build();

            when(cargoVisibilityService.processCsvSubmission(any(InputStream.class), eq(inttraPrincipal)))
                    .thenReturn(expectedResponse);

            // When
            Response response = resource.submitCargoVisibilityCsv(securityContext, inputStream, fileDetail);

            // Then
            assertThat(response.getStatus()).isEqualTo(200);
            CargoVisibilityBatchResponse responseEntity = (CargoVisibilityBatchResponse) response.getEntity();
            assertThat(responseEntity.getStatus()).isEqualTo("SUCCESS");

            verify(cargoVisibilityService).processCsvSubmission(any(InputStream.class), eq(inttraPrincipal));
        }

        @Test
        @DisplayName("should_returnError_when_csvFileIsNull")
        void shouldReturnErrorWhenCsvFileIsNull() throws Exception {
            // When
            Response response = resource.submitCargoVisibilityCsv(securityContext, null, fileDetail);

            // Then
            assertThat(response.getStatus()).isEqualTo(400);
            CargoVisibilityBatchResponse responseEntity = (CargoVisibilityBatchResponse) response.getEntity();
            assertThat(responseEntity.getStatus()).isEqualTo("ERROR");
            assertThat(responseEntity.getMessage()).contains("CSV file is required");

            verify(cargoVisibilityService, never()).processCsvSubmission(any(), any());
        }

        @Test
        @DisplayName("should_returnError_when_csvFilenameIsNull")
        void shouldReturnErrorWhenCsvFilenameIsNull() throws Exception {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number\nMSCU,BKG1,BL1";
            InputStream inputStream = new ByteArrayInputStream(csvContent.getBytes(StandardCharsets.UTF_8));

            when(fileDetail.getFileName()).thenReturn(null);

            // When
            Response response = resource.submitCargoVisibilityCsv(securityContext, inputStream, fileDetail);

            // Then
            assertThat(response.getStatus()).isEqualTo(400);
            CargoVisibilityBatchResponse responseEntity = (CargoVisibilityBatchResponse) response.getEntity();
            assertThat(responseEntity.getStatus()).isEqualTo("ERROR");
            assertThat(responseEntity.getMessage()).contains("Invalid file format");

            verify(cargoVisibilityService, never()).processCsvSubmission(any(), any());
        }

        @Test
        @DisplayName("should_returnError_when_csvFileExtensionIsNotCsv")
        void shouldReturnErrorWhenCsvFileExtensionIsNotCsv() throws Exception {
            // Given
            String content = "some content";
            InputStream inputStream = new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));

            when(fileDetail.getFileName()).thenReturn("test.txt");

            // When
            Response response = resource.submitCargoVisibilityCsv(securityContext, inputStream, fileDetail);

            // Then
            assertThat(response.getStatus()).isEqualTo(400);
            CargoVisibilityBatchResponse responseEntity = (CargoVisibilityBatchResponse) response.getEntity();
            assertThat(responseEntity.getStatus()).isEqualTo("ERROR");
            assertThat(responseEntity.getMessage()).contains("Invalid file format");

            verify(cargoVisibilityService, never()).processCsvSubmission(any(), any());
        }

        @Test
        @DisplayName("should_acceptCsv_when_csvFilenameIsUppercase")
        void shouldAcceptCsvWhenCsvFilenameIsUppercase() throws Exception {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number\nMSCU,BKG1,BL1";
            InputStream inputStream = new ByteArrayInputStream(csvContent.getBytes(StandardCharsets.UTF_8));

            when(fileDetail.getFileName()).thenReturn("TEST.CSV");

            CargoVisibilityBatchResponse expectedResponse = CargoVisibilityBatchResponse.builder()
                    .status("SUCCESS")
                    .message("Processed 1 out of 1 records")
                    .build();

            when(cargoVisibilityService.processCsvSubmission(any(InputStream.class), eq(inttraPrincipal)))
                    .thenReturn(expectedResponse);

            // When
            Response response = resource.submitCargoVisibilityCsv(securityContext, inputStream, fileDetail);

            // Then
            assertThat(response.getStatus()).isEqualTo(200);
            verify(cargoVisibilityService).processCsvSubmission(any(InputStream.class), eq(inttraPrincipal));
        }

        @Test
        @DisplayName("should_returnForbidden_when_csvPermissionDenied")
        void shouldReturnForbiddenWhenCsvPermissionDenied() throws Exception {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number\nMSCU,BKG1,BL1";
            InputStream inputStream = new ByteArrayInputStream(csvContent.getBytes(StandardCharsets.UTF_8));

            when(fileDetail.getFileName()).thenReturn("test.csv");
            when(cargoVisibilityService.processCsvSubmission(any(InputStream.class), eq(inttraPrincipal)))
                    .thenThrow(new CargoVisibilityPermissionException(802435));

            // When
            Response response = resource.submitCargoVisibilityCsv(securityContext, inputStream, fileDetail);

            // Then
            assertThat(response.getStatus()).isEqualTo(403);
            CargoVisibilityBatchResponse responseEntity = (CargoVisibilityBatchResponse) response.getEntity();
            assertThat(responseEntity.getStatus()).isEqualTo("ERROR");
        }

        @Test
        @DisplayName("should_returnInternalServerError_when_csvExceptionOccurs")
        void shouldReturnInternalServerErrorWhenCsvExceptionOccurs() throws Exception {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number\nMSCU,BKG1,BL1";
            InputStream inputStream = new ByteArrayInputStream(csvContent.getBytes(StandardCharsets.UTF_8));

            when(fileDetail.getFileName()).thenReturn("test.csv");
            when(cargoVisibilityService.processCsvSubmission(any(InputStream.class), eq(inttraPrincipal)))
                    .thenThrow(new RuntimeException("Processing error"));

            // When
            Response response = resource.submitCargoVisibilityCsv(securityContext, inputStream, fileDetail);

            // Then
            assertThat(response.getStatus()).isEqualTo(500);
            CargoVisibilityBatchResponse responseEntity = (CargoVisibilityBatchResponse) response.getEntity();
            assertThat(responseEntity.getStatus()).isEqualTo("ERROR");
            assertThat(responseEntity.getMessage()).contains("Processing error");
        }

        @Test
        @DisplayName("should_processSuccessfully_when_largeCsvFileProvided")
        void shouldProcessSuccessfullyWhenLargeCsvFileProvided() throws Exception {
            // Given
            StringBuilder csvContent = new StringBuilder("carrier_scac,booking_number,bill_of_lading_number\n");
            int recordCount = 100;
            for (int i = 1; i <= recordCount; i++) {
                csvContent.append(String.format("SCAC%d,BKG%d,BL%d\n", i, i, i));
            }
            InputStream inputStream = new ByteArrayInputStream(csvContent.toString().getBytes(StandardCharsets.UTF_8));

            when(fileDetail.getFileName()).thenReturn("large_test.csv");

            CargoVisibilityBatchResponse expectedResponse = CargoVisibilityBatchResponse.builder()
                    .status("SUCCESS")
                    .message("Processed " + recordCount + " out of " + recordCount + " records")
                    .build();

            when(cargoVisibilityService.processCsvSubmission(any(InputStream.class), eq(inttraPrincipal)))
                    .thenReturn(expectedResponse);

            // When
            Response response = resource.submitCargoVisibilityCsv(securityContext, inputStream, fileDetail);

            // Then
            assertThat(response.getStatus()).isEqualTo(200);
            CargoVisibilityBatchResponse responseEntity = (CargoVisibilityBatchResponse) response.getEntity();
            assertThat(responseEntity.getStatus()).isEqualTo("SUCCESS");
            assertThat(responseEntity.getMessage()).contains(String.valueOf(recordCount));
        }
}

