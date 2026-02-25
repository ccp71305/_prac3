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
    private final EventLogHandler eventLogHandler;
    private final S3WorkspaceService s3WorkspaceService;
    private final VisibilityInboundApplicationConfig config;
    private final SQSClient sqsClient;
    private final CargoVisibilityValidator validator;
    private final CsvParserUtil csvParserUtil;


    /**
     * Process JSON bulk submission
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

        // Process each request
        int successCount = 0;
        List<CargoVisibilityResponse> responseList = new ArrayList<>();

        for (CargoVisibilityRequest request : requests) {
            String workflowId = UUID.randomUUID().toString();
            Map<String, String> tokens = createTokens(request);
            MetaData metaData = new MetaData.Builder(rootMetaData)
                    .setWorkflowId(workflowId)
                    .setFileName(rootWorkflowId+"/"+workflowId)
                    .build();
            try {
                CargoVisibilityResponse response = processRequest(request, actor, tokens, metaData);
                responseList.add(response);
                successCount++;
            } catch (Exception e) {
                CargoVisibilityResponse errorResponse = createErrorResponse(request, e);
                responseList.add(errorResponse);
                log.warn("Failed to process record for carrier_scac: {}, booking_number: {}",
                        request.getCarrierScac(), request.getBookingNumber(), e);
                eventLogHandler.logEvent(metaData, null, COMPONENT_CARGO_VISIBILITY_API, false, tokens, e);
            }
        }

        log.info("Successfully processed {} out of {} JSON records", successCount, requests.size());

        return CargoVisibilityBatchResponse.builder()
                .items(responseList)
                .status(STATUS_SUCCESS)
                .message(String.format("%d of %d were successfully processed.", successCount, requests.size()))
                .build();
    }

    /**
     * Process CSV submission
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

        List<CargoVisibilityResponse> responseList = new ArrayList<>();

        // Parse CSV
        List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvContent);
        log.info("Parsed {} records from CSV", requests.size());

        // Process each request
        int successCount = 0;
        for (CargoVisibilityRequest request : requests) {
            String workflowId = UUID.randomUUID().toString();
            Map<String, String> tokens = createTokens(request);
            MetaData metaData = new MetaData.Builder(rootMetaData)
                    .setWorkflowId(workflowId)
                    .setFileName(rootWorkflowId+"/"+workflowId)
                    .build();
            try {
                CargoVisibilityResponse response = processRequest(request, actor, tokens, metaData);
                responseList.add(response);
                successCount++;
            } catch (Exception e) {
                log.warn("Failed to process record for carrier_scac: {}, booking_number: {}",
                        request.getCarrierScac(), request.getBookingNumber(), e);
                CargoVisibilityResponse errorResponse = createErrorResponse(request, e);
                responseList.add(errorResponse);
                eventLogHandler.logEvent(metaData, null, COMPONENT_CARGO_VISIBILITY_API, false, tokens, e);
            }
        }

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
                .build();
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
                .message(e.getMessage())
                .status(STATUS_REJECTED)
                .build();
    }
}