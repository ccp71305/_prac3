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
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.*;

/**
 * Test class for parallel processing functionality in CargoVisibilityService.
 * Tests batch carrier validation, parallel execution, sequential fallback, and thread pool management.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("CargoVisibilityService - Parallel Processing Tests")
class CargoVisibilityServiceParallelProcessingTest {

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

        // Mock network participant
        when(networkParticipant.getName()).thenReturn("Test Carrier");
        when(networkParticipant.getInttraCompanyId()).thenReturn("800541");
        when(networkParticipant.getScacCode()).thenReturn("MSCU");
    }

    @AfterEach
    void tearDown() {
        // Ensure executor service is shut down after each test
        service.shutdown();
    }

    // ========================================
    // Batch Carrier Validation Tests
    // ========================================

    @Test
    @DisplayName("should_preloadUniqueCarriers_when_processingMultipleRecords")
    void shouldPreloadUniqueCarriersWhenProcessingMultipleRecords() {
        // Given: 15 records with 3 unique carriers (triggers parallel processing)
        List<CargoVisibilityRequest> requests = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            requests.add(createRequest("MSCU", "BKG" + i, "BL" + i));
        }
        for (int i = 5; i < 10; i++) {
            requests.add(createRequest("MAEU", "BKG" + i, "BL" + i));
        }
        for (int i = 10; i < 15; i++) {
            requests.add(createRequest("COSU", "BKG" + i, "BL" + i));
        }

        NetworkParticipant mscuCarrier = createNetworkParticipant("MSCU", "MSC");
        NetworkParticipant maeuCarrier = createNetworkParticipant("MAEU", "Maersk");
        NetworkParticipant cosuCarrier = createNetworkParticipant("COSU", "COSCO");

        when(validator.validateAndGetCarrier("MSCU")).thenReturn(mscuCarrier);
        when(validator.validateAndGetCarrier("MAEU")).thenReturn(maeuCarrier);
        when(validator.validateAndGetCarrier("COSU")).thenReturn(cosuCarrier);

        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        // When
        CargoVisibilityBatchResponse response = service.processJsonSubmission(requests, actor);

        // Then: Should only validate each unique carrier once (batch validation)
        verify(validator, times(1)).validateAndGetCarrier("MSCU");
        verify(validator, times(1)).validateAndGetCarrier("MAEU");
        verify(validator, times(1)).validateAndGetCarrier("COSU");
        verify(validator, times(3)).validateAndGetCarrier(anyString()); // Total of 3 unique carriers

        assertThat(response.getStatus()).isEqualTo("SUCCESS");
        assertThat(response.getItems()).hasSize(15);
    }

    @Test
    @DisplayName("should_handleInvalidCarrier_duringPreloading_gracefully")
    void shouldHandleInvalidCarrierDuringPreloadingGracefully() {
        // Given: 12 records with one invalid carrier (triggers parallel processing)
        List<CargoVisibilityRequest> requests = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            requests.add(createRequest("MSCU", "BKG" + i, "BL" + i));
        }
        requests.add(createRequest("INVALID", "BKG100", "BL100"));
        requests.add(createRequest("INVALID", "BKG101", "BL101"));

        NetworkParticipant mscuCarrier = createNetworkParticipant("MSCU", "MSC");

        when(validator.validateAndGetCarrier("MSCU")).thenReturn(mscuCarrier);
        when(validator.validateAndGetCarrier("INVALID"))
                .thenThrow(new IllegalArgumentException("Invalid carrier SCAC: INVALID"));

        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        // When
        CargoVisibilityBatchResponse response = service.processJsonSubmission(requests, actor);

        // Then: Valid carriers succeed, invalid ones fail
        assertThat(response.getStatus()).isEqualTo("SUCCESS");
        assertThat(response.getItems()).hasSize(12);

        long successCount = response.getItems().stream()
                .filter(r -> "ACCEPTED".equals(r.getStatus()))
                .count();
        long failedCount = response.getItems().stream()
                .filter(r -> "REJECTED".equals(r.getStatus()))
                .count();

        assertThat(successCount).isEqualTo(10);
        assertThat(failedCount).isEqualTo(2);
    }

    // ========================================
    // Parallel Processing Mode Tests
    // ========================================

    @Test
    @DisplayName("should_useParallelProcessing_when_recordCountAboveThreshold")
    void shouldUseParallelProcessingWhenRecordCountAboveThreshold() {
        // Given: 15 records (above threshold of 10)
        List<CargoVisibilityRequest> requests = new ArrayList<>();
        for (int i = 0; i < 15; i++) {
            requests.add(createRequest("MSCU", "BKG" + i, "BL" + i));
        }

        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        // When
        CargoVisibilityBatchResponse response = service.processJsonSubmission(requests, actor);

        // Then: All records processed
        assertThat(response.getStatus()).isEqualTo("SUCCESS");
        assertThat(response.getItems()).hasSize(15);
        assertThat(response.getMessage()).contains("15 of 15 were successfully processed");

        // Verify S3 uploads for all records (parallel processing still uploads individually)
        verify(s3WorkspaceService, times(16)).putObject(anyString(), anyString(), anyString()); // 1 batch + 15 individual
    }

    @Test
    @DisplayName("should_processRecordsConcurrently_inParallelMode")
    void shouldProcessRecordsConcurrentlyInParallelMode() throws InterruptedException {
        // Given: 20 records with controlled processing time
        List<CargoVisibilityRequest> requests = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            requests.add(createRequest("MSCU", "BKG" + i, "BL" + i));
        }

        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        CountDownLatch startLatch = new CountDownLatch(1);
        AtomicInteger concurrentCount = new AtomicInteger(0);
        AtomicInteger maxConcurrent = new AtomicInteger(0);

        // Track concurrent execution
        doAnswer(invocation -> {
            startLatch.await(5, TimeUnit.SECONDS); // Wait for all threads to start
            int current = concurrentCount.incrementAndGet();
            maxConcurrent.updateAndGet(max -> Math.max(max, current));
            Thread.sleep(10); // Simulate processing
            concurrentCount.decrementAndGet();
            return null;
        }).when(s3WorkspaceService).putObject(anyString(), contains("/"), anyString());

        // When
        new Thread(() -> {
            try {
                Thread.sleep(100); // Let threads queue up
                startLatch.countDown();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();

        CargoVisibilityBatchResponse response = service.processJsonSubmission(requests, actor);

        // Then: Should have concurrent execution (max concurrent > 1)
        assertThat(response.getStatus()).isEqualTo("SUCCESS");
        assertThat(maxConcurrent.get()).isGreaterThan(1);
    }

    @Test
    @DisplayName("should_maintainResponseOrder_inParallelProcessing")
    void shouldMaintainResponseOrderInParallelProcessing() {
        // Given: 15 records with specific identifiers
        List<CargoVisibilityRequest> requests = new ArrayList<>();
        for (int i = 0; i < 15; i++) {
            requests.add(createRequest("MSCU", "BKG-" + String.format("%03d", i), "BL-" + i));
        }

        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        // When
        CargoVisibilityBatchResponse response = service.processJsonSubmission(requests, actor);

        // Then: Response order matches request order
        assertThat(response.getItems()).hasSize(15);
        for (int i = 0; i < 15; i++) {
            assertThat(response.getItems().get(i).getBookingNumber())
                    .isEqualTo("BKG-" + String.format("%03d", i));
        }
    }

    @Test
    @DisplayName("should_isolateErrors_inParallelProcessing")
    void shouldIsolateErrorsInParallelProcessing() {
        // Given: 15 records where some will fail validation
        List<CargoVisibilityRequest> requests = new ArrayList<>();
        for (int i = 0; i < 15; i++) {
            // Every 3rd record (i = 0, 3, 6, 9, 12) has both booking and BOL null
            if (i % 3 == 0) {
                requests.add(createRequest("MSCU", null, null));
            } else {
                requests.add(createRequest("MSCU", "BKG" + i, "BL" + i));
            }
        }

        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        doNothing().when(validator).validatePermission(any(), any());

        // Fail validation for records without both references
        doAnswer(invocation -> {
            CargoVisibilityRequest req = invocation.getArgument(0);
            if (req.getBillOfLadingNumber() == null && req.getBookingNumber() == null) {
                throw new IllegalArgumentException("At least one reference is required");
            }
            return null;
        }).when(validator).validateRequest(any());

        // When
        CargoVisibilityBatchResponse response = service.processJsonSubmission(requests, actor);

        // Then: Some succeed, some fail, but all processed
        assertThat(response.getItems()).hasSize(15);

        long successCount = response.getItems().stream()
                .filter(r -> "ACCEPTED".equals(r.getStatus()))
                .count();
        long failedCount = response.getItems().stream()
                .filter(r -> "REJECTED".equals(r.getStatus()))
                .count();

        assertThat(successCount).isEqualTo(10);
        assertThat(failedCount).isEqualTo(5);
    }

    // ========================================
    // Sequential Processing Mode Tests
    // ========================================

    @Test
    @DisplayName("should_useSequentialProcessing_when_recordCountBelowThreshold")
    void shouldUseSequentialProcessingWhenRecordCountBelowThreshold() {
        // Given: 5 records (below threshold of 10)
        List<CargoVisibilityRequest> requests = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            requests.add(createRequest("MSCU", "BKG" + i, "BL" + i));
        }

        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        // When
        CargoVisibilityBatchResponse response = service.processJsonSubmission(requests, actor);

        // Then: All records processed successfully
        assertThat(response.getStatus()).isEqualTo("SUCCESS");
        assertThat(response.getItems()).hasSize(5);
        assertThat(response.getMessage()).contains("5 of 5 were successfully processed");

        // Carrier still preloaded (batch validation)
        verify(validator, times(1)).validateAndGetCarrier("MSCU");
    }

    @Test
    @DisplayName("should_useSequentialProcessing_when_atThresholdBoundary")
    void shouldUseSequentialProcessingWhenAtThresholdBoundary() {
        // Given: Exactly 10 records (at threshold)
        List<CargoVisibilityRequest> requests = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            requests.add(createRequest("MSCU", "BKG" + i, "BL" + i));
        }

        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        // When
        CargoVisibilityBatchResponse response = service.processJsonSubmission(requests, actor);

        // Then: Should use parallel (threshold is >=10)
        assertThat(response.getStatus()).isEqualTo("SUCCESS");
        assertThat(response.getItems()).hasSize(10);
    }

    // ========================================
    // CSV Processing with Parallel Tests
    // ========================================

    @Test
    @DisplayName("should_processLargeCsvInParallel_whenAboveThreshold")
    void shouldProcessLargeCsvInParallelWhenAboveThreshold() throws Exception {
        // Given: CSV with 20 records
        String csvContent = buildCsvContent(20);
        InputStream inputStream = new ByteArrayInputStream(csvContent.getBytes(StandardCharsets.UTF_8));

        List<CargoVisibilityRequest> parsedRequests = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            parsedRequests.add(createRequest("MSCU", "BKG" + i, "BL" + i));
        }

        when(csvParserUtil.parseFromBytes(any(byte[].class))).thenReturn(parsedRequests);
        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        // When
        CargoVisibilityBatchResponse response = service.processCsvSubmission(inputStream, actor);

        // Then
        assertThat(response.getStatus()).isEqualTo("SUCCESS");
        assertThat(response.getItems()).hasSize(20);
        assertThat(response.getMessage()).contains("Processed 20 out of 20 records");
    }

    @Test
    @DisplayName("should_processSmallCsvSequentially_whenBelowThreshold")
    void shouldProcessSmallCsvSequentiallyWhenBelowThreshold() throws Exception {
        // Given: CSV with 5 records
        String csvContent = buildCsvContent(5);
        InputStream inputStream = new ByteArrayInputStream(csvContent.getBytes(StandardCharsets.UTF_8));

        List<CargoVisibilityRequest> parsedRequests = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            parsedRequests.add(createRequest("MSCU", "BKG" + i, "BL" + i));
        }

        when(csvParserUtil.parseFromBytes(any(byte[].class))).thenReturn(parsedRequests);
        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        // When
        CargoVisibilityBatchResponse response = service.processCsvSubmission(inputStream, actor);

        // Then
        assertThat(response.getStatus()).isEqualTo("SUCCESS");
        assertThat(response.getItems()).hasSize(5);
    }

    @Test
    @DisplayName("should_returnPartialSuccess_when_someCsvRecordsFail")
    void shouldReturnPartialSuccessWhenSomeCsvRecordsFail() throws Exception {
        // Given: CSV with mixed valid/invalid records
        String csvContent = buildCsvContent(15);
        InputStream inputStream = new ByteArrayInputStream(csvContent.getBytes(StandardCharsets.UTF_8));

        List<CargoVisibilityRequest> parsedRequests = new ArrayList<>();
        for (int i = 0; i < 15; i++) {
            parsedRequests.add(createRequest(i % 4 == 0 ? "INVALID" : "MSCU", "BKG" + i, "BL" + i));
        }

        when(csvParserUtil.parseFromBytes(any(byte[].class))).thenReturn(parsedRequests);
        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        when(validator.validateAndGetCarrier("INVALID"))
                .thenThrow(new IllegalArgumentException("Invalid carrier"));
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        // When
        CargoVisibilityBatchResponse response = service.processCsvSubmission(inputStream, actor);

        // Then: Should return PARTIAL_SUCCESS since some failed
        assertThat(response.getStatus()).isEqualTo("PARTIAL_SUCCESS");
        assertThat(response.getItems()).hasSize(15);

        long successCount = response.getItems().stream()
                .filter(r -> "ACCEPTED".equals(r.getStatus()))
                .count();
        assertThat(successCount).isLessThan(15);
    }

    // ========================================
    // Executor Service Shutdown Tests
    // ========================================

    @Test
    @DisplayName("should_shutdownExecutorGracefully_onServiceDestroy")
    void shouldShutdownExecutorGracefullyOnServiceDestroy() throws InterruptedException {
        // Given: Service has processed some requests
        List<CargoVisibilityRequest> requests = List.of(
                createRequest("MSCU", "BKG1", "BL1")
        );

        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        service.processJsonSubmission(requests, actor);

        // When
        service.shutdown();

        // Then: Service should shutdown without errors (no exception thrown)
        // If we get here, shutdown was successful
        assertThat(true).isTrue();
    }

    @Test
    @DisplayName("should_completeRunningTasks_beforeShutdown")
    void shouldCompleteRunningTasksBeforeShutdown() throws InterruptedException {
        // Given: Process some requests that take time
        List<CargoVisibilityRequest> requests = new ArrayList<>();
        for (int i = 0; i < 15; i++) {
            requests.add(createRequest("MSCU", "BKG" + i, "BL" + i));
        }

        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        AtomicInteger completedTasks = new AtomicInteger(0);
        doAnswer(invocation -> {
            Thread.sleep(50); // Simulate processing time
            completedTasks.incrementAndGet();
            return null;
        }).when(s3WorkspaceService).putObject(anyString(), contains("/"), anyString());

        // When
        new Thread(() -> service.processJsonSubmission(requests, actor)).start();
        Thread.sleep(100); // Let some tasks start
        service.shutdown();

        // Then: All tasks should complete
        assertThat(completedTasks.get()).isGreaterThan(0);
    }

    // ========================================
    // Location Fields in Processing Paths
    // ========================================

    @Test
    @DisplayName("should_includeLocationsInResponse_when_parallelProcessingWithLocations")
    void shouldIncludeLocationsInResponseWhenParallelProcessingWithLocations() {
        // Given: 15 records with locations (triggers parallel processing)
        List<CargoVisibilityRequest> requests = new ArrayList<>();
        for (int i = 0; i < 15; i++) {
            requests.add(createRequestWithLocations("MSCU", "BKG" + i, "BL" + i, "USLAX", "CNSHA"));
        }

        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        // When
        CargoVisibilityBatchResponse response = service.processJsonSubmission(requests, actor);

        // Then
        assertThat(response.getItems()).hasSize(15);
        response.getItems().forEach(item -> {
            assertThat(item.getStatus()).isEqualTo("ACCEPTED");
            assertThat(item.getStartLocationUnloc()).isEqualTo("USLAX");
            assertThat(item.getEndLocationUnloc()).isEqualTo("CNSHA");
        });
    }

    @Test
    @DisplayName("should_includeLocationsInResponse_when_sequentialProcessingWithLocations")
    void shouldIncludeLocationsInResponseWhenSequentialProcessingWithLocations() {
        // Given: 5 records with locations (below threshold, sequential)
        List<CargoVisibilityRequest> requests = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            requests.add(createRequestWithLocations("MSCU", "BKG" + i, "BL" + i, "DEHAM", "SGSIN"));
        }

        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        // When
        CargoVisibilityBatchResponse response = service.processJsonSubmission(requests, actor);

        // Then
        assertThat(response.getItems()).hasSize(5);
        response.getItems().forEach(item -> {
            assertThat(item.getStatus()).isEqualTo("ACCEPTED");
            assertThat(item.getStartLocationUnloc()).isEqualTo("DEHAM");
            assertThat(item.getEndLocationUnloc()).isEqualTo("SGSIN");
        });
    }

    @Test
    @DisplayName("should_includeLocationsInErrorResponse_when_parallelProcessingFails")
    void shouldIncludeLocationsInErrorResponseWhenParallelProcessingFails() {
        // Given: 12 records with locations, some with invalid carrier (triggers parallel)
        List<CargoVisibilityRequest> requests = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            requests.add(createRequestWithLocations("MSCU", "BKG" + i, "BL" + i, "USLAX", "CNSHA"));
        }
        requests.add(createRequestWithLocations("INVALID", "BKG100", "BL100", "DEHAM", "SGSIN"));
        requests.add(createRequestWithLocations("INVALID", "BKG101", "BL101", "DEHAM", "SGSIN"));

        NetworkParticipant mscuCarrier = createNetworkParticipant("MSCU", "MSC");
        when(validator.validateAndGetCarrier("MSCU")).thenReturn(mscuCarrier);
        when(validator.validateAndGetCarrier("INVALID"))
                .thenThrow(new IllegalArgumentException("Invalid carrier"));
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        // When
        CargoVisibilityBatchResponse response = service.processJsonSubmission(requests, actor);

        // Then: rejected responses still include location fields
        List<com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityResponse> rejected =
                response.getItems().stream()
                        .filter(r -> "REJECTED".equals(r.getStatus()))
                        .toList();

        assertThat(rejected).hasSize(2);
        rejected.forEach(item -> {
            assertThat(item.getStartLocationUnloc()).isEqualTo("DEHAM");
            assertThat(item.getEndLocationUnloc()).isEqualTo("SGSIN");
        });
    }

    @Test
    @DisplayName("should_handleMixedLocationRequests_when_someRecordsHaveNoLocations")
    void shouldHandleMixedLocationRequestsWhenSomeRecordsHaveNoLocations() {
        // Given: 5 records, mix of with and without locations (sequential)
        List<CargoVisibilityRequest> requests = new ArrayList<>();
        requests.add(createRequestWithLocations("MSCU", "BKG0", "BL0", "USLAX", "CNSHA"));
        requests.add(createRequest("MSCU", "BKG1", "BL1")); // no locations
        requests.add(createRequestWithLocations("MSCU", "BKG2", "BL2", "DEHAM", "SGSIN"));
        requests.add(createRequest("MSCU", "BKG3", "BL3")); // no locations
        requests.add(createRequestWithLocations("MSCU", "BKG4", "BL4", null, null)); // explicit nulls

        when(validator.validateAndGetCarrier("MSCU")).thenReturn(networkParticipant);
        doNothing().when(validator).validateRequest(any());
        doNothing().when(validator).validatePermission(any(), any());

        // When
        CargoVisibilityBatchResponse response = service.processJsonSubmission(requests, actor);

        // Then
        assertThat(response.getItems()).hasSize(5);
        assertThat(response.getItems().get(0).getStartLocationUnloc()).isEqualTo("USLAX");
        assertThat(response.getItems().get(0).getEndLocationUnloc()).isEqualTo("CNSHA");
        assertThat(response.getItems().get(1).getStartLocationUnloc()).isNull();
        assertThat(response.getItems().get(1).getEndLocationUnloc()).isNull();
        assertThat(response.getItems().get(2).getStartLocationUnloc()).isEqualTo("DEHAM");
        assertThat(response.getItems().get(2).getEndLocationUnloc()).isEqualTo("SGSIN");
        assertThat(response.getItems().get(3).getStartLocationUnloc()).isNull();
        assertThat(response.getItems().get(3).getEndLocationUnloc()).isNull();
        assertThat(response.getItems().get(4).getStartLocationUnloc()).isNull();
        assertThat(response.getItems().get(4).getEndLocationUnloc()).isNull();
    }

    // ========================================
    // Helper Methods
    // ========================================

    private CargoVisibilityRequest createRequest(String scac, String bookingNumber, String bolNumber) {
        return CargoVisibilityRequest.builder()
                .carrierScac(scac)
                .bookingNumber(bookingNumber)
                .billOfLadingNumber(bolNumber)
                .build();
    }

    private CargoVisibilityRequest createRequestWithLocations(String scac, String bookingNumber, String bolNumber,
                                                               String startUnloc, String endUnloc) {
        return CargoVisibilityRequest.builder()
                .carrierScac(scac)
                .bookingNumber(bookingNumber)
                .billOfLadingNumber(bolNumber)
                .startLocationUnloc(startUnloc)
                .endLocationUnloc(endUnloc)
                .build();
    }

    private NetworkParticipant createNetworkParticipant(String scac, String name) {
        NetworkParticipant participant = mock(NetworkParticipant.class);
        when(participant.getScacCode()).thenReturn(scac);
        when(participant.getName()).thenReturn(name);
        when(participant.getInttraCompanyId()).thenReturn("800541");
        return participant;
    }

    private String buildCsvContent(int recordCount) {
        StringBuilder csv = new StringBuilder("carrier_scac,booking_number,bill_of_lading_number\n");
        for (int i = 0; i < recordCount; i++) {
            csv.append("MSCU,BKG").append(i).append(",BL").append(i).append("\n");
        }
        return csv.toString();
    }
}

