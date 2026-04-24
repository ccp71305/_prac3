package com.inttra.mercury.cargo.visibility.task;

import com.amazonaws.services.sqs.model.Message;
import com.e2open.watermill.proto.logistics.INTTRACWSubscriptionRequestChangeEvent;
import com.google.inject.Inject;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.cargo.visibility.config.CargoVisibilitySubscriptionConfig;
import com.inttra.mercury.cargo.visibility.dao.BookingDao;
import com.inttra.mercury.cargo.visibility.dao.CargoVisibilitySubscriptionDao;
import com.inttra.mercury.cargo.visibility.grpc.CargoVisibilitySubscriptionGrpcClient;
import com.inttra.mercury.cargo.visibility.model.CargoVisibilitySubscription;
import com.inttra.mercury.cargo.visibility.model.ClientType;
import com.inttra.mercury.cargo.visibility.model.Location;
import com.inttra.mercury.cargo.visibility.model.LocationType;
import com.inttra.mercury.cargo.visibility.model.Reference;
import com.inttra.mercury.cargo.visibility.model.ReferenceType;
import com.inttra.mercury.cargo.visibility.model.SubscriptionSource;
import com.inttra.mercury.cargo.visibility.model.SubscriptionState;
import com.inttra.mercury.cargo.visibility.model.TransactionParty;
import com.inttra.mercury.cargo.visibility.model.WatermillBookingDetail;
import com.inttra.mercury.cargo.visibility.networkservices.participant.ParticipantService;
import com.inttra.mercury.cargo.visibility.util.TransformationHelper;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.watermill.commons.logging.EventLogHandler;
import com.inttra.mercury.watermill.commons.s3.WorkspaceService;
import com.inttra.mercury.watermill.commons.sqs.SQSClient;
import com.inttra.mercury.watermill.commons.support.Json;
import com.inttra.mercury.watermill.commons.task.Task;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
public class CargoVisibilitySubscriptionPublisherTask implements Task {

    public static final String BOOKING_STATE_CONFIRM = "CONFIRM";
    public static final String JSON_NODE_BILL_OF_LADING_NUMBER = "\"billOfLadingNumber\"";
    public static final String BILL_OF_LADING_REFERENCE = "billOfLadingReference";
    public static final String REASON = "reason";
    private static final String JSON_NODE_CARRIER_BOOKING_NUMBER = "\"carrierBookingNumber\"";
    private static final String JSON_NODE_ENRICHED_ATTRIBUTES = "\"enrichedAttributes\"";
    private static final String CARRIER_BOOKING_REFERENCE = "carrierBookingReference";
    private static final String RECIPIENTS = "recipients";
    private static final String CLIENT_REFERENCE = "clientReference";
    private static final String TOKENS_IGNORED = "Ignored";
    private static final String WATERMILL_CARGO_VISIBILITY_PUBLISHER = "watermill-cargo-visibility-publisher";
    public static final String BOOKING_STATE_DECLINE = "DECLINE";
    public static final String SUBSCRIPTION_STATE = "subscriptionState";
    public static final String SUBSCRIPTION_REFERENCE = "subscriptionReference";
    public static final String BOOKING_STATE_REPLACE = "REPLACE";
    public static final String BOOKING_STATE_CANCEL = "CANCEL";
    private static final Set<String> TERMINATING_STATES = Set.of(
            BOOKING_STATE_DECLINE, BOOKING_STATE_REPLACE, BOOKING_STATE_CANCEL);
    private final WorkspaceService workspaceService;
    private final SQSClient sqsClient;
    private final CargoVisibilitySubscriptionGrpcClient grpcClient;
    private final CargoVisibilitySubscriptionDao subscriptionDao;
    private final EventLogHandler eventLogHandler;
    private final ParticipantService participantService;
    private CargoVisibilitySubscriptionConfig configuration;
    private final BookingDao bookingDao;


    @Inject
    public CargoVisibilitySubscriptionPublisherTask(final WorkspaceService workspaceService,
                                                    final SQSClient sqsClient,
                                                    final CargoVisibilitySubscriptionGrpcClient grpcClient,
                                                    final CargoVisibilitySubscriptionConfig configuration,
                                                    final CargoVisibilitySubscriptionDao subscriptionDao,
                                                    final EventLogHandler eventLogHandler,
                                                    final ParticipantService participantService,
                                                    final BookingDao bookingDao) {
        this.workspaceService = workspaceService;
        this.sqsClient = sqsClient;
        this.grpcClient = grpcClient;
        this.configuration = configuration;
        this.subscriptionDao = subscriptionDao;
        this.eventLogHandler = eventLogHandler;
        this.participantService = participantService;
        this.bookingDao = bookingDao;
    }

    // Add protected setter for configuration for test injection
    protected void setConfiguration(CargoVisibilitySubscriptionConfig config) {
        this.configuration = config;
    }

    /**
     * Executes the task by processing SQS messages containing cargo visibility subscription requests.
     * Each message is processed individually to handle subscription creation or updates.
     *
     * @param messages the list of SQS messages to process
     * @param queueUrl the URL of the SQS queue
     */
    @Override
    public void execute(List<Message> messages, String queueUrl) {
        grpcClient.handleStreamTermination();
        for (Message message : messages) {
            processMessage(message);
        }
    }

    /**
     * Processes a single SQS message by parsing metadata, retrieving file content from S3,
     * and delegating to subscription request processing.
     *
     * @param message the SQS message to process
     */
    private void processMessage(Message message) {
        final MetaData metaData = parseMetaData(message);
        log.info("Processing workflowId : {}", metaData.getWorkflowId());
        String fileContent;
        try {
            Map<String, String> tokens = new HashMap<>();
            fileContent = retrieveFileContent(metaData);
            log.info("workflowId: {} , s3Payload: {} , Metadata:  {} ", metaData.getWorkflowId(), fileContent, message.getBody());
            if (fileContent != null) {
                processSubscriptionRequest(fileContent, metaData, message, tokens);
            } else {
                throw new IllegalArgumentException("File content is null for workflowId: " + metaData.getWorkflowId());
            }
        } catch (Exception e) {
            log.error("Exception in Watermill publisher", e);
            throw new RuntimeException(e);
        }
    }

    /**
     * Parses the message body to extract metadata information.
     *
     * @param message the SQS message containing metadata in its body
     * @return the parsed MetaData object
     */
    protected MetaData parseMetaData(Message message) {
        return Json.fromJsonString(message.getBody(), MetaData.class);
    }

    /**
     * Retrieves file content from S3 using the bucket and file name from metadata.
     *
     * @param metaData the metadata containing S3 bucket and file information
     * @return the file content as a string
     */
    protected String retrieveFileContent(MetaData metaData) throws IOException {
        return workspaceService.getContent(metaData.getBucket(), metaData.getFileName(), StandardCharsets.ISO_8859_1);
    }

    /**
     * Processes subscription request by attempting to parse the file content as either
     * a SubscriptionRequest (customer-initiated) or a BookingDetail (INTTRA-initiated).
     * Routes to the appropriate handler based on the parsed type.
     * Supports both carrierBookingNumber and billOfLadingNumber based subscriptions.
     *
     * @param fileContent the JSON content retrieved from S3
     * @param metaData    the metadata associated with the message
     * @param message     the original SQS message
     * @param tokens      the map for collecting processing tokens and metadata
     */
    private void processSubscriptionRequest(String fileContent, MetaData metaData, Message message, Map<String, String> tokens) {
        try {
            // Try parsing as SubscriptionRequest first (customer-initiated)
            // Check if JSON has carrierBookingNumber field which is unique to CargoVisibilitySubscription
            if (fileContent.contains(JSON_NODE_CARRIER_BOOKING_NUMBER) || fileContent.contains(JSON_NODE_BILL_OF_LADING_NUMBER)) {
                CargoVisibilitySubscription subscriptionRequest;
                try {
                    subscriptionRequest = Json.fromJsonString(fileContent, CargoVisibilitySubscription.class);
                } catch (Exception e) {
                    log.debug("Failed to parse as SubscriptionRequest, trying BookingDetail", e);
                    subscriptionRequest = null;
                }
                // Allow either carrierBookingNumber OR billOfLadingNumber (at least one must be present)
                boolean hasBookingNumber = subscriptionRequest != null && subscriptionRequest.getCarrierBookingNumber() != null;
                boolean hasBillOfLading = subscriptionRequest != null && subscriptionRequest.getBillOfLadingNumber() != null;
                boolean hasRecipients = subscriptionRequest != null && subscriptionRequest.getRequestedRecipients() != null
                        && !subscriptionRequest.getRequestedRecipients().isEmpty();

                if ((hasBookingNumber || hasBillOfLading) && hasRecipients) {
                    log.info("Parsed as SubscriptionRequest for workflowId: {}", metaData.getWorkflowId());
                    processCustomerInitiatedSubscriptionRequest(subscriptionRequest, message, metaData, tokens);
                    return;
                }
            }

            // Try parsing as BookingDetail (INTTRA-initiated)
            // Check if JSON has enrichedAttributes field which is unique to WatermillBookingDetail
            if (fileContent.contains(JSON_NODE_ENRICHED_ATTRIBUTES)) {
                WatermillBookingDetail bookingDetail;
                try {
                    bookingDetail = Json.fromJsonString(fileContent, WatermillBookingDetail.class);
                } catch (Exception e) {
                    log.error("Failed to parse BookingDetail with error ", e);
                    bookingDetail = null;
                }
                if (bookingDetail != null) {
                    if (BOOKING_STATE_CONFIRM.equalsIgnoreCase(bookingDetail.getState()) && bookingDetail.getBookingNumber().isPresent()
                            && !bookingDetail.getBookingParties().isEmpty()) {
                        log.info("Parsed as BookingDetail for workflowId: {}", metaData.getWorkflowId());
                        processInttraInitiatedSubscriptionRequest(bookingDetail, metaData, message, tokens);
                    } else if (isTerminatingState(bookingDetail.getState())) {
                        supplementBookingNumberForTerminatingStates(bookingDetail);
                        processInttraInitiatedSubscriptionRequest(bookingDetail, metaData, message, tokens);
                    } else {
                        log.info("BookingDetail is not in a processable state or missing required fields for workflowId: {}. Skipping processing.", metaData.getWorkflowId());
                        String carrierBookingReference = bookingDetail.getBookingNumber().orElse(
                                bookingDetail.getPayload().getInttraReference() != null
                                        ? bookingDetail.getPayload().getInttraReference()
                                        : ""
                        );
                        tokens.put(CARRIER_BOOKING_REFERENCE, carrierBookingReference);
                        tokens.put(TOKENS_IGNORED, Boolean.TRUE.toString());
                        tokens.put(REASON, "Invalid BookingDetail state or missing fields");
                        handleSuccessfulProcessing(metaData, message, tokens);
                    }
                    return;
                }
            }

            throw new IllegalArgumentException("Invalid payload: neither BookingDetail nor SubscriptionRequest could be parsed.");
        } catch (Exception ex) {
            tokens.put("payload", fileContent);
            handleProcessingError(metaData, message, ex, tokens);
        }
    }

    /**
     * Checks if the given booking state is a terminating state (DECLINE, REPLACE, or CANCEL).
     *
     * @param state the booking state to check
     * @return true if the state is a terminating state
     */
    private static boolean isTerminatingState(String state) {
        return state != null && TERMINATING_STATES.contains(state.toUpperCase());
    }

    private void supplementBookingNumberForTerminatingStates(WatermillBookingDetail bookingDetail) {
        if (bookingDetail != null && bookingDetail.getBookingNumber().isEmpty()) {
            String inttraReferenceNumber = bookingDetail.getPayload().getInttraReference();
            if (StringUtils.isBlank(inttraReferenceNumber)) {
                log.warn("InttraReferenceNumber is blank. Cannot look up booking for supplementation.");
                return;
            }
            Optional<Booking> optionalBooking = bookingDao.findBookingByInttraReference(inttraReferenceNumber);
            optionalBooking.ifPresent(booking -> {
                String ocbn = booking.getCarrierReferenceNumber();
                if (StringUtils.isNotBlank(ocbn)) {
                    if (bookingDetail.getPayload().getReferences() == null) {
                        bookingDetail.getPayload().setReferences(new java.util.ArrayList<>());
                    }
                    bookingDetail.getPayload().getReferences().add(
                            Reference.builder()
                                    .referenceType(ReferenceType.BookingNumber)
                                    .referenceValue(ocbn)
                                    .build());
                    log.info("Supplemented booking number {} for terminating state with inttraReferenceNumber: {}", ocbn, inttraReferenceNumber);
                }
            });
        }
    }

    /**
     * Processes an INTTRA-initiated subscription request from booking details.
     * Filters eligible recipients and either updates an existing subscription or creates a new one.
     * Extracts bill of lading numbers from references for dual-index subscription lookup.
     *
     * @param bookingDetail the booking detail containing booking information and parties
     * @param metaData      the metadata associated with the message
     * @param message       the original SQS message
     * @param tokens        the map for collecting processing tokens and metadata
     */
    private void processInttraInitiatedSubscriptionRequest(WatermillBookingDetail bookingDetail, MetaData metaData, Message message, Map<String, String> tokens) {
        Optional<String> optionalBookingNumber = bookingDetail.getBookingNumber();
        if (optionalBookingNumber.isEmpty()) {
            log.warn("No booking number available for workflowId: {} after supplementation attempt. Skipping processing.",
                    metaData.getWorkflowId());
            tokens.put(TOKENS_IGNORED, Boolean.TRUE.toString());
            tokens.put(REASON, "No booking number available");
            handleSuccessfulProcessing(metaData, message, tokens);
            return;
        }

        String bookingNumber = optionalBookingNumber.get();

        // Validate carrierScac is present (required for composite key query)
        String carrierScac = bookingDetail.getCarrierScac();
        if (carrierScac == null || carrierScac.trim().isEmpty()) {
            log.warn("carrierScac is missing for bookingNumber: {}. Skipping subscription creation/update.", bookingNumber);
            tokens.put(CARRIER_BOOKING_REFERENCE, bookingNumber);
            tokens.put(TOKENS_IGNORED, Boolean.TRUE.toString());
            tokens.put(REASON, "Missing carrierScac");
            handleSuccessfulProcessing(metaData, message, tokens);
            return;
        }

        tokens.put(CARRIER_BOOKING_REFERENCE, bookingNumber);

        // Extract bill of lading numbers for tokens and subscription lookup
        List<String> billOfLadingNumbers = Optional.ofNullable(bookingDetail.getPayload().getReferences())
                .orElse(Collections.emptyList())
                .stream()
                .filter(ref -> ref != null && ref.getReferenceType() == ReferenceType.BillOfLadingNumber)
                .map(Reference::getReferenceValue)
                .filter(value -> value != null && !value.trim().isEmpty())
                .collect(Collectors.toList());

        if (!billOfLadingNumbers.isEmpty()) {
            tokens.put(BILL_OF_LADING_REFERENCE, String.join(", ", billOfLadingNumbers));
        }

        String billOfLadingNumber = !billOfLadingNumbers.isEmpty() ? billOfLadingNumbers.get(0) : null;

        // Handle Booking Terminating flow: cancel existing accepted subscription
        if (isTerminatingState(bookingDetail.getState())) {
            processSubscriptionCancellation(bookingNumber, billOfLadingNumber, carrierScac, metaData, message, tokens);
            return;
        }

        Set<String> eligibleRecipients = filterEligibleRecipients(bookingDetail.getBookingParties());

        if (eligibleRecipients.isEmpty()) {
            log.warn("No eligible recipients for bookingNumber: {}. Skipping subscription creation/update.", bookingNumber);
            tokens.put(TOKENS_IGNORED, Boolean.TRUE.toString());
            handleSuccessfulProcessing(metaData, message, tokens);
            return;
        }

        Optional<CargoVisibilitySubscription> existingSubscription =
                subscriptionDao.findLatestSubscription(bookingNumber, billOfLadingNumber, carrierScac);

        if (existingSubscription.isPresent()) {
            updateExistingSubscription(existingSubscription.get(), eligibleRecipients, bookingNumber, tokens);
            handleSuccessfulProcessing(metaData, message, tokens);
        } else {
            CargoVisibilitySubscription subscription = createInttraSubscription(bookingNumber, billOfLadingNumber,
                    eligibleRecipients, bookingDetail);
            tokens.put(CLIENT_REFERENCE, subscription.getHashKey());
            tokens.put(RECIPIENTS, String.join(",", eligibleRecipients));
            publishSubscriptionEvent(subscription, metaData, message.getReceiptHandle(), tokens);
        }
    }

    /**
     * Processes a booking terminating state (DECLINE, REPLACE, CANCEL) by cancelling an existing
     * accepted subscription. Looks up the existing subscription by booking number. If found and
     * the subscription has a subscriptionReference (indicating it was previously accepted), sets
     * the state to CANCELLED and publishes a cancellation event via gRPC.
     *
     * @param bookingNumber      the carrier booking number
     * @param billOfLadingNumber the bill of lading number (optional, can be null)
     * @param carrierScac        the carrier SCAC code
     * @param metaData           the metadata associated with the message
     * @param message            the original SQS message
     * @param tokens             the map for collecting processing tokens and metadata
     */
    private void processSubscriptionCancellation(String bookingNumber, String billOfLadingNumber, String carrierScac,
                                                 MetaData metaData, Message message, Map<String, String> tokens) {
        Optional<CargoVisibilitySubscription> existingSubscription =
                subscriptionDao.findLatestSubscription(bookingNumber, billOfLadingNumber, carrierScac);

        if (existingSubscription.isPresent() &&
                StringUtils.isNotBlank(existingSubscription.get().getSubscriptionReference()) &&
                SubscriptionState.CANCELLED != existingSubscription.get().getState()) {
            CargoVisibilitySubscription subscription = existingSubscription.get();
            log.info("Terminating state received for bookingNumber: {}. Cancelling subscription with subscriptionReference: {}",
                    bookingNumber, subscription.getSubscriptionReference());
            subscription.setState(SubscriptionState.CANCELLED);
            subscription.setModifiedOn(new Date());
            subscriptionDao.save(subscription);
            tokens.put(CLIENT_REFERENCE, subscription.getHashKey());
            tokens.put(SUBSCRIPTION_STATE, subscription.getState().name());
            tokens.put(SUBSCRIPTION_REFERENCE, subscription.getSubscriptionReference());
            publishSubscriptionEvent(subscription, metaData, message.getReceiptHandle(), tokens);
        } else {
            log.info("No accepted subscription found for bookingNumber: {} to cancel on terminating state. Skipping.", bookingNumber);
            tokens.put(TOKENS_IGNORED, Boolean.TRUE.toString());
            tokens.put(REASON, "No accepted subscription to cancel for terminating state");
            handleSuccessfulProcessing(metaData, message, tokens);
        }
    }

    /**
     * Processes a customer-initiated subscription request.
     * Filters eligible recipients and either updates an existing subscription or creates a new one.
     * Supports subscriptions by carrierBookingNumber, billOfLadingNumber, or both.
     *
     * @param subscriptionRequest the subscription request containing booking/BOL number and recipient information
     * @param message             the original SQS message
     * @param metaData            the metadata associated with the message
     * @param tokens              the map for collecting processing tokens and metadata
     */
    private void processCustomerInitiatedSubscriptionRequest(CargoVisibilitySubscription subscriptionRequest, Message message,
                                                             MetaData metaData, Map<String, String> tokens) {
        String billOfLadingNumber = subscriptionRequest.getBillOfLadingNumber();
        String bookingNumber = subscriptionRequest.getCarrierBookingNumber();
        String carrierScac = subscriptionRequest.getCarrierScac();
        if (bookingNumber != null) {
            tokens.put(CARRIER_BOOKING_REFERENCE, bookingNumber);
        }
        if (billOfLadingNumber != null) {
            tokens.put(BILL_OF_LADING_REFERENCE, billOfLadingNumber);
        }

        // Validate carrierScac is present (required for composite key query)
        if (carrierScac == null || carrierScac.trim().isEmpty()) {
            log.warn("carrierScac is missing for bookingNumber: {}, billofLadinNumber: {}. Skipping subscription creation/update.", bookingNumber, billOfLadingNumber);
            tokens.put(TOKENS_IGNORED, Boolean.TRUE.toString());
            tokens.put(REASON, "Missing carrierScac");
            handleSuccessfulProcessing(metaData, message, tokens);
            return;
        }

        Set<String> eligibleRecipients = filterEligibleRecipients(subscriptionRequest.getRequestedRecipients());
        if (eligibleRecipients.isEmpty()) {
            log.warn("No eligible recipients for bookingNumber: {}. Skipping subscription creation/update.", bookingNumber);
            tokens.put(TOKENS_IGNORED, Boolean.TRUE.toString());
            handleSuccessfulProcessing(metaData, message, tokens);
            return;
        }
        Optional<CargoVisibilitySubscription> existingSubscription = subscriptionDao.findLatestSubscription(bookingNumber, billOfLadingNumber, carrierScac);

        if (existingSubscription.isPresent()) {
            updateExistingSubscription(existingSubscription.get(), eligibleRecipients, bookingNumber, tokens);
            handleSuccessfulProcessing(metaData, message, tokens);
        } else {
            CargoVisibilitySubscription subscription = createCustomerSubscription(bookingNumber, billOfLadingNumber, eligibleRecipients, subscriptionRequest, tokens);
            publishSubscriptionEvent(subscription, metaData, message.getReceiptHandle(), tokens);
            // Note: Event will be logged by ResponseObserver after gRPC acknowledgment
        }
    }

    /**
     * Filters recipients to include only those eligible for cargo visibility.
     * Eligibility is determined by checking if the participant has cargo visibility access.
     * If an exception occurs while checking a specific recipient, it logs the error and skips that recipient.
     *
     * @param recipients the set of recipient identifiers to filter
     * @return a set containing only eligible recipients with cargo visibility access
     */
    private Set<String> filterEligibleRecipients(Set<String> recipients) {
        Set<String> eligibleRecipients = new HashSet<>();
        for (String recipient : recipients) {
            try {
                if (participantService.hasCargoVisibility(recipient)) {
                    eligibleRecipients.add(recipient);
                }
            } catch (Exception e) {
                log.error("Error while checking cargo visibility eligibility for recipient: {}. Skipping this recipient.", recipient, e);
            }
        }
        return eligibleRecipients;
    }

    /**
     * Updates an existing subscription by adding new eligible recipients.
     * Only performs an update if there are recipients not already in the subscription.
     * Updates the modification timestamp upon successful addition of new recipients.
     * No need to publish message as the subscription is already known to INTTRA.
     *
     * @param subscription       the existing subscription to update
     * @param eligibleRecipients the set of eligible recipients to potentially add
     * @param bookingNumber      the booking number for logging purposes
     * @param tokens             the map for collecting processing tokens and metadata
     */
    protected void updateExistingSubscription(CargoVisibilitySubscription subscription, Set<String> eligibleRecipients, String bookingNumber, Map<String, String> tokens) {
        Set<String> currentRecipients = subscription.getRequestedRecipients();
        Set<String> newRecipients = identifyNewRecipients(currentRecipients, eligibleRecipients);
        tokens.put(CLIENT_REFERENCE, subscription.getHashKey());

        if (!newRecipients.isEmpty()) {
            Set<String> updatedRecipients = mergeRecipients(currentRecipients, newRecipients);
            subscription.setRequestedRecipients(updatedRecipients);
            subscription.setModifiedOn(new Date());
            subscriptionDao.save(subscription);
            tokens.put(RECIPIENTS, String.join(",", newRecipients));
            log.info("Updated requestedRecipients for bookingNumber {} with new recipients: {}", bookingNumber, newRecipients);
        } else {
            tokens.put(RECIPIENTS, String.join(",", currentRecipients));
            tokens.put(TOKENS_IGNORED, Boolean.TRUE.toString());
            log.info("No new recipients to add for bookingNumber {}, current recipients: {}", bookingNumber, currentRecipients);
        }
    }

    /**
     * Identifies recipients that are new and not already in the current subscription.
     * Performs a set difference operation to find recipients in requested but not in current.
     *
     * @param currentRecipients   the set of recipients currently in the subscription (maybe null)
     * @param requestedRecipients the set of requested recipients to evaluate
     * @return a set containing only recipients not present in the current subscription
     */
    protected Set<String> identifyNewRecipients(Set<String> currentRecipients, Set<String> requestedRecipients) {
        Set<String> newRecipients = new HashSet<>();
        if (!requestedRecipients.isEmpty()) {
            newRecipients.addAll(requestedRecipients);
            if (currentRecipients != null && !currentRecipients.isEmpty()) {
                newRecipients.removeAll(currentRecipients);
            }
        }
        return newRecipients;
    }

    /**
     * Merges current recipients with new recipients into a single set.
     * Combines both sets, ensuring no duplicates due to Set semantics.
     *
     * @param currentRecipients the existing recipients (maybe null)
     * @param newRecipients     the new recipients to add
     * @return a set containing all recipients from both inputs
     */
    protected Set<String> mergeRecipients(Set<String> currentRecipients, Set<String> newRecipients) {
        Set<String> updatedRecipients = new HashSet<>();
        if (currentRecipients != null) {
            updatedRecipients.addAll(currentRecipients);
        }
        updatedRecipients.addAll(newRecipients);
        return updatedRecipients;
    }

    /**
     * Creates a new INTTRA-initiated cargo visibility subscription.
     * Builds the subscription entity, populates it with booking detail data, and persists it.
     *
     * @param bookingNumber      the booking number for the subscription
     * @param billOfLadingNumber the bill of lading number for the subscription (optional, can be null)
     * @param eligibleRecipients the set of eligible recipients
     * @param bookingDetail      the booking detail containing carrier and transport information
     * @return the created CargoVisibilitySubscription
     */
    private CargoVisibilitySubscription createInttraSubscription(String bookingNumber, String billOfLadingNumber,
                                                                 Set<String> eligibleRecipients,
                                                                 WatermillBookingDetail bookingDetail) {
        CargoVisibilitySubscription subscription = buildNewSubscription(bookingNumber, billOfLadingNumber, eligibleRecipients);
        subscription.setClientType(ClientType.RESTRICTED);
        populateFromBookingDetail(subscription, bookingDetail);
        return subscriptionDao.save(subscription);
    }

    /**
     * Creates a new customer-initiated cargo visibility subscription.
     * Builds the subscription entity, populates it with subscription request data, and persists it.
     *
     * @param bookingNumber       the booking number for the subscription (optional, can be null)
     * @param billOfLadingNumber  the bill of lading number for the subscription (optional, can be null)
     * @param eligibleRecipients  the set of eligible recipients
     * @param subscriptionRequest the subscription request containing carrier and transport information
     * @param tokens              the map for collecting processing tokens and metadata
     * @return the created CargoVisibilitySubscription
     */
    private CargoVisibilitySubscription createCustomerSubscription(String bookingNumber, String billOfLadingNumber, Set<String> eligibleRecipients,
                                                                   CargoVisibilitySubscription subscriptionRequest, Map<String, String> tokens) {
        CargoVisibilitySubscription subscription = buildNewSubscription(bookingNumber, billOfLadingNumber, eligibleRecipients);
        subscription.setClientType(ClientType.UNRESTRICTED);
        populateFromSubscriptionRequest(subscription, subscriptionRequest);
        tokens.put(CARRIER_BOOKING_REFERENCE, bookingNumber);
        tokens.put(CLIENT_REFERENCE, subscription.getHashKey());
        tokens.put(SUBSCRIPTION_STATE, subscription.getState().name());
        tokens.put(RECIPIENTS, String.join(",", eligibleRecipients));
        return subscriptionDao.save(subscription);
    }

    /**
     * Publishes a subscription event (creation or cancellation) to the gRPC client.
     *
     * @param subscription         the subscription to publish
     * @param metaData             the metadata associated with the message
     * @param messageReceiptHandle the SQS message receipt handle
     * @param tokens               the map containing processing tokens to pass to ResponseObserver
     */
    private void publishSubscriptionEvent(CargoVisibilitySubscription subscription, MetaData metaData, String messageReceiptHandle, Map<String, String> tokens) {
        INTTRACWSubscriptionRequestChangeEvent eventMessage = TransformationHelper.buildSubscriptionRequest(subscription);
        grpcClient.invoke(eventMessage, metaData, messageReceiptHandle, tokens);
        log.info("Published CargoVisibilitySubscription event for subscription ID: {}, state: {}", subscription.getHashKey(), subscription.getState());
    }

    /**
     * Builds a new cargo visibility subscription with core attributes.
     * Generates a unique ID, sets timestamps, calculates expiration date (400 days),
     * and initializes the subscription in SUBMITTED state.
     * Supports dual-index lookup by both booking number and bill of lading number.
     *
     * @param bookingNumber      the booking number for the subscription (optional, can be null)
     * @param billOfLadingNumber the bill of lading number for the subscription (optional, can be null)
     * @param eligibleRecipients the set of eligible recipients for notifications
     * @return a new subscription instance with all core attributes initialized
     */
    protected CargoVisibilitySubscription buildNewSubscription(String bookingNumber, String billOfLadingNumber,
                                                               Set<String> eligibleRecipients) {
        String id = UUID.randomUUID().toString().toLowerCase();
        Date now = new Date();

        CargoVisibilitySubscription subscription = new CargoVisibilitySubscription();
        subscription.setHashKey(id);
        subscription.setCarrierBookingNumber(bookingNumber);
        subscription.setBillOfLadingNumber(billOfLadingNumber);
        subscription.setModifiedOn(now);
        subscription.setCreatedOn(now);
        subscription.setExpiresOn(calculateExpirationDate(now));
        subscription.setRequestedRecipients(eligibleRecipients);
        subscription.setState(SubscriptionState.SUBMITTED);
        subscription.setEnableLocationTracking(false);

        return subscription;
    }

    /**
     * Calculates the expiration date for a subscription.
     * Subscriptions expire 400 days after creation.
     *
     * @param creationDate the date when the subscription is created
     * @return the expiration date (400 days after creation date)
     */
    protected Date calculateExpirationDate(Date creationDate) {
        return new Date(creationDate.getTime() + 400L * 24 * 60 * 60 * 1000); // 400 days expiry
    }


    /**
     * Populates subscription details from an INTTRA booking detail.
     * Sets subscription type to INTTRA, extracts transport legs, references,
     * and carrier information from the booking detail.
     *
     * @param subscription  the subscription to populate
     * @param bookingDetail the booking detail containing data to extract
     */
    private void populateFromBookingDetail(CargoVisibilitySubscription subscription, WatermillBookingDetail bookingDetail) {
        subscription.setType(SubscriptionSource.INTTRA);
        subscription.setTransportLegs(bookingDetail.getPayload().getTransportLegs());
        subscription.setReferences(bookingDetail.getPayload().getReferences());
        populateOriginAndDestination(subscription, bookingDetail);
        subscription.setServiceType(bookingDetail.getPayload().getServiceType() != null ? bookingDetail.getPayload().getServiceType().name() : null);

        TransactionParty carrier = bookingDetail.getCarrierParty();
        if (carrier != null) {
            subscription.setCarrierName(carrier.getPartyName());
            subscription.setCarrierScac(bookingDetail.getCarrierScac());
            subscription.setCarrierIntttraId(carrier.getPartyINTTRACompanyId());
        }
    }

    /**
     * Populates the origin and destination UNLOC codes in the subscription
     * based on the booking detail's transaction locations.
     *
     * @param subscription  the subscription to populate
     * @param bookingDetail the booking detail containing location data
     */
    private void populateOriginAndDestination(CargoVisibilitySubscription subscription, WatermillBookingDetail bookingDetail) {
        Optional<Location> placeOfReceipt = bookingDetail.getPayload().getTransactionLocations()
                .stream()
                .filter(location -> location.getLocationType() == LocationType.PlaceOfReceipt)
                .findFirst();

        Optional<Location> placeOfDelivery = bookingDetail.getPayload().getTransactionLocations()
                .stream()
                .filter(location -> location.getLocationType() == LocationType.PlaceOfDelivery)
                .findFirst();

        placeOfReceipt.ifPresent(location -> subscription.setOriginUNLOC(location.getIdentifierValue()));
        placeOfDelivery.ifPresent(location -> subscription.setDestinationUNLOC(location.getIdentifierValue()));
    }

    /**
     * Populates subscription details from a customer subscription request.
     * Sets subscription type to CUSTOMER and copies carrier information,
     * transport legs, and references from the request.
     *
     * @param subscription        the subscription to populate
     * @param subscriptionRequest the subscription request containing data to copy
     */
    private void populateFromSubscriptionRequest(CargoVisibilitySubscription subscription, CargoVisibilitySubscription subscriptionRequest) {
        subscription.setType(SubscriptionSource.CUSTOMER);
        subscription.setCarrierName(subscriptionRequest.getCarrierName());
        subscription.setCarrierScac(subscriptionRequest.getCarrierScac());
        subscription.setCarrierIntttraId(subscriptionRequest.getCarrierIntttraId());
        subscription.setTransportLegs(subscriptionRequest.getTransportLegs());
        subscription.setReferences(subscriptionRequest.getReferences());
        subscription.setOriginUNLOC(subscriptionRequest.getOriginUNLOC());
        subscription.setDestinationUNLOC(subscriptionRequest.getDestinationUNLOC());
    }

    /**
     * Handles processing errors by logging the error, deleting the problematic message from the queue,
     * and recording the event in the event log for audit and troubleshooting purposes.
     *
     * @param metaData the metadata associated with the failed message
     * @param message  the SQS message that failed processing
     * @param ex       the exception that occurred during processing
     * @param tokens   the map containing processing tokens and metadata
     */
    protected void handleProcessingError(MetaData metaData, Message message, Exception ex, Map<String, String> tokens) {
        sqsClient.deleteMessage(configuration.getSqsPickupConfig().getQueueUrl(), message.getReceiptHandle());
        log.error("Transformation Error -> MetaData: {}", metaData, ex);
        eventLogHandler.logEvent(metaData, JsonSupport.toJsonString(metaData), WATERMILL_CARGO_VISIBILITY_PUBLISHER, false, tokens, ex);
    }

    /**
     * Handles successful processing by deleting the message from the queue
     * and recording the event in the event log for audit purposes.
     *
     * @param metaData the metadata associated with the message
     * @param message  the SQS message that was successfully processed
     * @param tokens   the map containing processing tokens and metadata
     */
    protected void handleSuccessfulProcessing(MetaData metaData, Message message, Map<String, String> tokens) {
        sqsClient.deleteMessage(configuration.getSqsPickupConfig().getQueueUrl(), message.getReceiptHandle());
        eventLogHandler.logEvent(metaData, JsonSupport.toJsonString(metaData), WATERMILL_CARGO_VISIBILITY_PUBLISHER, true, tokens, null);
    }
}
