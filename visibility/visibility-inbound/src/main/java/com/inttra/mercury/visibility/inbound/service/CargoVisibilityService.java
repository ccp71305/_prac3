package com.inttra.mercury.visibility.inbound.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.util.Json;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.service.S3WorkspaceService;
import com.inttra.mercury.visibility.inbound.config.VisibilityInboundApplicationConfig;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityBatchResponse;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityReference;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityReferenceType;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityRequest;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityResponse;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilitySubscription;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.SubscriptionSource;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.SubscriptionState;
import com.inttra.mercury.visibility.inbound.util.CsvParserUtil;
import com.inttra.mercury.visibility.inbound.validator.CargoVisibilityValidator;
import com.google.inject.Inject;
import jakarta.inject.Singleton;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import jakarta.annotation.PreDestroy;

/**
 * Service for handling cargo visibility business logic
 */
@Slf4j
@Singleton
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class CargoVisibilityService {

    public static final String COMPONENT_CARGO_VISIBILITY_API = "cargo-visibility-api";
    private static final String STATUS_SUCCESS = "SUCCESS";
    private static final String STATUS_ACCEPTED = "ACCEPTED";
    private static final String STATUS_REJECTED = "REJECTED";
    private static final String STATUS_PARTIAL_SUCCESS = "PARTIAL_SUCCESS";
    private static final String STATUS_ERROR = "ERROR";

    // Parallel processing configuration
    private static final int PARALLEL_PROCESSING_THRESHOLD = 10; // Process in parallel if more than 10 records
    private static final int THREAD_POOL_SIZE = 20; // Configurable thread pool size

    private final EventLogHandler eventLogHandler;
    private final S3WorkspaceService s3WorkspaceService;
    private final VisibilityInboundApplicationConfig config;
    private final SQSClient sqsClient;
    private final CargoVisibilityValidator validator;
    private final CsvParserUtil csvParserUtil;

    // ExecutorService for parallel processing
    private final ExecutorService executorService = Executors.newFixedThreadPool(
            THREAD_POOL_SIZE,
            r -> {
                Thread thread = new Thread(r);
                thread.setName("cargo-visibility-processor-" + thread.getId());
                thread.setDaemon(true);
                return thread;
            }
    );


    /**
     * Process JSON bulk submission with parallel processing optimization
     */
    public CargoVisibilityBatchResponse processJsonSubmission(List<CargoVisibilityRequest> requests,
                                                              InttraPrincipal actor) {
        // Validate inputs
        if (requests == null || requests.isEmpty()) {
            throw new IllegalArgumentException("Requests cannot be null or empty");
        }
        if (actor == null) {
            throw new IllegalArgumentException("Actor cannot be null");
        }

        String rootWorkflowId = UUID.randomUUID().toString();
        String fileName = rootWorkflowId + "/cargo_visibility_submission_" + rootWorkflowId + ".json";
        String bucketName = config.getS3WorkspaceConfig().getBucket();

        // Upload to S3
        s3WorkspaceService.putObject(bucketName, fileName, Json.toJsonString(requests));

        MetaData rootMetaData = createMetaData(rootWorkflowId, bucketName, fileName);

        // Validate permission
        validator.validatePermission(actor, rootMetaData);

        // Batch validate carriers upfront (reduces HTTP calls from N to M unique carriers)
        Map<String, NetworkParticipant> carrierCache = preloadCarriers(requests);

        // Process records: parallel if above threshold, sequential otherwise
        List<CargoVisibilityResponse> responseList;
        int successCount;

        if (requests.size() >= PARALLEL_PROCESSING_THRESHOLD) {
            log.info("Processing {} JSON records in parallel with {} threads", requests.size(), THREAD_POOL_SIZE);
            responseList = processRequestsInParallel(requests, actor, rootMetaData, rootWorkflowId, carrierCache);
        } else {
            log.info("Processing {} JSON records sequentially (below threshold)", requests.size());
            responseList = processRequestsSequentially(requests, actor, rootMetaData, rootWorkflowId, carrierCache);
        }

        // Count successes
        successCount = (int) responseList.stream()
                .filter(r -> STATUS_ACCEPTED.equals(r.getStatus()))
                .count();

        log.info("Successfully processed {} out of {} JSON records", successCount, requests.size());

        return CargoVisibilityBatchResponse.builder()
                .items(responseList)
                .status(STATUS_SUCCESS)
                .message(String.format("%d of %d were successfully processed.", successCount, requests.size()))
                .build();
    }

    /**
     * Process CSV submission with parallel processing optimization
     */
    public CargoVisibilityBatchResponse processCsvSubmission(InputStream inputStream,
                                                             InttraPrincipal actor) throws Exception {
        // Validate inputs
        if (inputStream == null) {
            throw new IllegalArgumentException("InputStream cannot be null");
        }
        if (actor == null) {
            throw new IllegalArgumentException("Actor cannot be null");
        }

        String rootWorkflowId = UUID.randomUUID().toString();
        String fileName = rootWorkflowId+"/cargo_visibility_submission_" + rootWorkflowId + ".csv";
        String bucketName = config.getS3WorkspaceConfig().getBucket();

        // Upload to S3
        byte[] csvContent = inputStream.readAllBytes();
        s3WorkspaceService.putObject(bucketName, fileName, new String(csvContent));

        MetaData rootMetaData = createMetaData(rootWorkflowId, bucketName, fileName);

        // Validate permission
        validator.validatePermission(actor, rootMetaData);

        // Parse CSV
        List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvContent);
        if (requests == null) {
            throw new IllegalArgumentException("Parsed CSV requests cannot be null");
        }
        log.info("Parsed {} records from CSV", requests.size());

        // Batch validate carriers upfront (reduces HTTP calls from N to M unique carriers)
        Map<String, NetworkParticipant> carrierCache = preloadCarriers(requests);

        // Process records: parallel if above threshold, sequential otherwise
        List<CargoVisibilityResponse> responseList;
        int successCount;

        if (requests.size() >= PARALLEL_PROCESSING_THRESHOLD) {
            log.info("Processing {} CSV records in parallel with {} threads", requests.size(), THREAD_POOL_SIZE);
            responseList = processRequestsInParallel(requests, actor, rootMetaData, rootWorkflowId, carrierCache);
        } else {
            log.info("Processing {} CSV records sequentially (below threshold)", requests.size());
            responseList = processRequestsSequentially(requests, actor, rootMetaData, rootWorkflowId, carrierCache);
        }

        // Count successes
        successCount = (int) responseList.stream()
                .filter(r -> STATUS_ACCEPTED.equals(r.getStatus()))
                .count();

        log.info("Successfully processed {} out of {} CSV records", successCount, requests.size());
        return CargoVisibilityBatchResponse.builder()
                .items(responseList)
                .status(successCount == requests.size() ? STATUS_SUCCESS : STATUS_PARTIAL_SUCCESS)
                .message(String.format("Processed %d out of %d records", successCount, requests.size()))
                .build();
    }

    /**
     * Process a single cargo visibility request
     */
    private CargoVisibilityResponse processRequest(CargoVisibilityRequest request,
                                                   InttraPrincipal actor,
                                                   Map<String, String> tokens,
                                                   MetaData metaData) {
        // Validate request
        validator.validateRequest(request);

        // Get carrier info
        NetworkParticipant carrier = validator.validateAndGetCarrier(request.getCarrierScac());

        return processRequestWithCarrier(request, carrier, actor, tokens, metaData);
    }

    /**
     * Process a single cargo visibility request with pre-loaded carrier (optimized for batch processing)
     */
    private CargoVisibilityResponse processRequestWithCarrier(CargoVisibilityRequest request,
                                                              NetworkParticipant carrier,
                                                              InttraPrincipal actor,
                                                              Map<String, String> tokens,
                                                              MetaData metaData) {
        // Create subscription
        CargoVisibilitySubscription subscription = buildSubscription(request, carrier, actor);

        s3WorkspaceService.putObject(metaData.getBucket(), metaData.getFileName(), Json.toJsonString(subscription));

        // Publish to SQS
        publishToSqs(subscription, metaData);

        // Log success
        logSuccessfulProcessing(request, actor, tokens, metaData);

        return CargoVisibilityResponse.builder()
                .status(STATUS_ACCEPTED)
                .message("Shipment was accepted for processing.")
                .carrierScac(request.getCarrierScac())
                .bookingNumber(request.getBookingNumber())
                .billOfLadingNumber(request.getBillOfLadingNumber())
                .startLocationUnloc(request.getStartLocationUnloc())
                .endLocationUnloc(request.getEndLocationUnloc())
                .build();
    }

    /**
     * Preload all unique carriers to reduce HTTP calls from N records to M unique carriers
     */
    private Map<String, NetworkParticipant> preloadCarriers(List<CargoVisibilityRequest> requests) {
        Set<String> uniqueCarriers = requests.stream()
                .map(CargoVisibilityRequest::getCarrierScac)
                .filter(scac -> scac != null && !scac.trim().isEmpty())
                .collect(Collectors.toSet());

        log.info("Preloading {} unique carriers for batch validation", uniqueCarriers.size());

        Map<String, NetworkParticipant> carrierCache = new HashMap<>();
        for (String scac : uniqueCarriers) {
            try {
                NetworkParticipant carrier = validator.validateAndGetCarrier(scac);
                carrierCache.put(scac, carrier);
            } catch (Exception e) {
                log.warn("Failed to validate carrier SCAC: {}", scac, e);
                // Don't add to cache - will fail during individual processing
            }
        }

        log.info("Successfully preloaded {} out of {} carriers", carrierCache.size(), uniqueCarriers.size());
        return carrierCache;
    }

    /**
     * Process requests in parallel using CompletableFuture
     */
    private List<CargoVisibilityResponse> processRequestsInParallel(List<CargoVisibilityRequest> requests,
                                                                     InttraPrincipal actor,
                                                                     MetaData rootMetaData,
                                                                     String rootWorkflowId,
                                                                     Map<String, NetworkParticipant> carrierCache) {
        List<CompletableFuture<CargoVisibilityResponse>> futures = requests.stream()
                .map(request -> CompletableFuture.supplyAsync(() -> {
                    String workflowId = UUID.randomUUID().toString();
                    Map<String, String> tokens = createTokens(request);
                    MetaData metaData = new MetaData.Builder(rootMetaData)
                            .setWorkflowId(workflowId)
                            .setFileName(rootWorkflowId + "/" + workflowId)
                            .build();

                    try {
                        // Validate request first
                        validator.validateRequest(request);

                        // Get carrier from cache or validate if not in cache
                        NetworkParticipant carrier = carrierCache.get(request.getCarrierScac());
                        if (carrier == null) {
                            carrier = validator.validateAndGetCarrier(request.getCarrierScac());
                        }

                        return processRequestWithCarrier(request, carrier, actor, tokens, metaData);
                    } catch (Exception e) {
                        log.warn("Failed to process record for carrier_scac: {}, booking_number: {}",
                                request.getCarrierScac(), request.getBookingNumber(), e);
                        eventLogHandler.logEvent(metaData, null, COMPONENT_CARGO_VISIBILITY_API, false, tokens, e);
                        return createErrorResponse(request, e);
                    }
                }, executorService))
                .toList();

        // Wait for all futures to complete and collect results
        return futures.stream()
                .map(CompletableFuture::join)
                .toList();
    }

    /**
     * Process requests sequentially (fallback for small batches)
     */
    private List<CargoVisibilityResponse> processRequestsSequentially(List<CargoVisibilityRequest> requests,
                                                                       InttraPrincipal actor,
                                                                       MetaData rootMetaData,
                                                                       String rootWorkflowId,
                                                                       Map<String, NetworkParticipant> carrierCache) {
        List<CargoVisibilityResponse> responseList = new ArrayList<>();

        for (CargoVisibilityRequest request : requests) {
            String workflowId = UUID.randomUUID().toString();
            Map<String, String> tokens = createTokens(request);
            MetaData metaData = new MetaData.Builder(rootMetaData)
                    .setWorkflowId(workflowId)
                    .setFileName(rootWorkflowId + "/" + workflowId)
                    .build();

            try {
                // Validate request first
                validator.validateRequest(request);

                // Get carrier from cache or validate if not in cache
                NetworkParticipant carrier = carrierCache.get(request.getCarrierScac());
                if (carrier == null) {
                    carrier = validator.validateAndGetCarrier(request.getCarrierScac());
                }

                CargoVisibilityResponse response = processRequestWithCarrier(request, carrier, actor, tokens, metaData);
                responseList.add(response);
            } catch (Exception e) {
                log.warn("Failed to process record for carrier_scac: {}, booking_number: {}",
                        request.getCarrierScac(), request.getBookingNumber(), e);
                CargoVisibilityResponse errorResponse = createErrorResponse(request, e);
                responseList.add(errorResponse);
                eventLogHandler.logEvent(metaData, null, COMPONENT_CARGO_VISIBILITY_API, false, tokens, e);
            }
        }

        return responseList;
    }

    /**
     * Build cargo visibility subscription from request
     */
    private CargoVisibilitySubscription buildSubscription(CargoVisibilityRequest request,
                                                          NetworkParticipant carrier,
                                                          InttraPrincipal actor) {
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder().build();

        // Set carrier info
        subscription.setCarrierName(carrier.getName());
        subscription.setCarrierIntttraId(carrier.getInttraCompanyId());
        subscription.setCarrierScac(carrier.getScacCode());
        subscription.setType(SubscriptionSource.CUSTOMER);

        // Set location info
        if (request.getStartLocationUnloc() != null && !request.getStartLocationUnloc().trim().isEmpty()) {
            subscription.setOriginUNLOC(request.getStartLocationUnloc().trim());
        }
        if (request.getEndLocationUnloc() != null && !request.getEndLocationUnloc().trim().isEmpty()) {
            subscription.setDestinationUNLOC(request.getEndLocationUnloc().trim());
        }

        // Build references
        List<CargoVisibilityReference> references = new ArrayList<>();

        if (request.getBookingNumber() != null && !request.getBookingNumber().trim().isEmpty()) {
            subscription.setCarrierBookingNumber(request.getBookingNumber().trim());
            references.add(CargoVisibilityReference.builder()
                    .referenceType(CargoVisibilityReferenceType.BookingNumber)
                    .referenceValue(request.getBookingNumber().trim())
                    .build());
        }

        if (request.getBillOfLadingNumber() != null && !request.getBillOfLadingNumber().trim().isEmpty()) {
            subscription.setBillOfLadingNumber(request.getBillOfLadingNumber().trim());
            references.add(CargoVisibilityReference.builder()
                    .referenceType(CargoVisibilityReferenceType.BillOfLadingNumber)
                    .referenceValue(request.getBillOfLadingNumber().trim())
                    .build());
        }
        subscription.setState(SubscriptionState.SUBMITTED);
        subscription.setReferences(references);
        subscription.setEnableLocationTracking(false);
        subscription.setRequestedRecipients(Set.of(String.valueOf(actor.getCompanyId())));

        return subscription;
    }

    /**
     * Publish subscription to SQS
     */
    private void publishToSqs(CargoVisibilitySubscription subscription, MetaData metaData) {
        String queueUrl = config.getCargoVisibilityConfig().getCargoVisibilitySubscriptionQueue();
        String message = Json.toJsonString(metaData);
        sqsClient.sendMessage(queueUrl, message);
        log.debug("Published subscription to SQS for carrier: {}, booking: {}",
                subscription.getCarrierScac(), subscription.getCarrierBookingNumber());
    }

    /**
     * Log successful processing
     */
    private void logSuccessfulProcessing(CargoVisibilityRequest request,
                                         InttraPrincipal actor,
                                         Map<String, String> tokens,
                                         MetaData metaData) {
        log.info("Processing cargo visibility for carrier_scac: {}, booking_number: {}, bill_of_lading_number: {} by company: {}",
                request.getCarrierScac(), request.getBookingNumber(),
                request.getBillOfLadingNumber(), actor.getCompanyId());

        MetaData updatedMetaData = new MetaData.Builder(metaData)
                .setWorkflowId(UUID.randomUUID().toString())
                .build();
        eventLogHandler.logEvent(updatedMetaData, null, COMPONENT_CARGO_VISIBILITY_API, true, tokens, null);
    }

    /**
     * Create metadata for tracking
     */
    private MetaData createMetaData(String rootWorkflowId, String bucketName, String fileName) {
        return new MetaData.Builder(
                rootWorkflowId,
                rootWorkflowId,
                rootWorkflowId,
                bucketName,
                fileName,
                COMPONENT_CARGO_VISIBILITY_API,
                LocalDateTime.now()
        ).build();
    }

    /**
     * Create tracking tokens
     */
    private Map<String, String> createTokens(CargoVisibilityRequest request) {
        Map<String, String> tokens = new HashMap<>();
        tokens.put("scac", request.getCarrierScac());
        tokens.put("carrierBookingReference", request.getBookingNumber());
        tokens.put("billOfLadingReference", request.getBillOfLadingNumber());
        tokens.put("startLocationUnloc", request.getStartLocationUnloc());
        tokens.put("endLocationUnloc", request.getEndLocationUnloc());
        return tokens;
    }

    /**
     * Create error response
     */
    private CargoVisibilityResponse createErrorResponse(CargoVisibilityRequest request, Exception e) {
        return CargoVisibilityResponse.builder()
                .bookingNumber(request.getBookingNumber())
                .billOfLadingNumber(request.getBillOfLadingNumber())
                .carrierScac(request.getCarrierScac())
                .startLocationUnloc(request.getStartLocationUnloc())
                .endLocationUnloc(request.getEndLocationUnloc())
                .message(e.getMessage())
                .status(STATUS_REJECTED)
                .build();
    }

    /**
     * Cleanup method to shut down executor service gracefully
     */
    @PreDestroy
    public void shutdown() {
        log.info("Shutting down cargo visibility executor service...");
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(60, TimeUnit.SECONDS)) {
                log.warn("Executor service did not terminate gracefully, forcing shutdown");
                executorService.shutdownNow();
                if (!executorService.awaitTermination(10, TimeUnit.SECONDS)) {
                    log.error("Executor service did not terminate after forced shutdown");
                }
            }
            log.info("Cargo visibility executor service shutdown complete");
        } catch (InterruptedException e) {
            log.error("Interrupted while waiting for executor service shutdown", e);
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}