package com.inttra.mercury.visibility.common.processor.matcher;

import com.google.inject.Inject;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.messaging.util.Json;
import com.inttra.mercury.messaging.util.RandomGenerator;
import com.inttra.mercury.visibility.common.config.SQSConfig;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventResponse;
import com.inttra.mercury.visibility.common.model.containerEvent.GISOutboundDetails;
import com.inttra.mercury.visibility.common.model.containerEvent.converters.StatusEventFormat;
import com.inttra.mercury.visibility.common.networkservices.format.FormatService;
import com.inttra.mercury.visibility.common.networkservices.format.model.Format;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundThresholdDao;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static com.inttra.mercury.visibility.common.processor.ProcessingConstants.CONTAINER_EVENT_OUTBOUND_OBJECT;

@Slf4j
public abstract class AbstractMatcher {

    protected final SQSClient sqsClient;
    protected final TransactionSearchService transactionSearchService;
    protected final IntegrationSubscriptionService integrationSubscriptionService;
    protected final RandomGenerator randomGenerator;
    protected final ContainerEventDao containerEventDao;
    protected final ContainerEventOutboundDao containerEventOutboundDao;
    protected final ContainerEventOutboundThresholdDao containerEventOutboundThresholdDao;
    protected final FormatService formatService;
    protected final SQSConfig outboundSQS;
    protected final EventLogHandler eventLogHandler;

    @Inject
    public AbstractMatcher(SQSClient sqsClient,
                           TransactionSearchService transactionSearchService,
                           IntegrationSubscriptionService integrationSubscriptionService,
                           RandomGenerator randomGenerator,
                           ContainerEventDao containerEventDao,
                           ContainerEventOutboundDao containerEventOutboundDao,
                           ContainerEventOutboundThresholdDao containerEventOutboundThresholdDao,
                           FormatService formatService,
                           SQSConfig outboundSQS,
                           EventLogHandler eventLogHandler) {
        this.sqsClient = sqsClient;
        this.transactionSearchService = transactionSearchService;
        this.integrationSubscriptionService = integrationSubscriptionService;
        this.randomGenerator = randomGenerator;
        this.containerEventDao = containerEventDao;
        this.containerEventOutboundDao = containerEventOutboundDao;
        this.containerEventOutboundThresholdDao = containerEventOutboundThresholdDao;
        this.formatService = formatService;
        this.outboundSQS = outboundSQS;
        this.eventLogHandler = eventLogHandler;
    }

    abstract protected String getMetadataComponentName();

    /**
     * Get ContainerEvent object from DDB for the given ID
     * @param dynamoDbId - DDB ID of Container Event Transaction
     * @return ContainerEvent object or null if not found
     */
    protected ContainerEvent getContainerEvent(String dynamoDbId) {
        List<ContainerEvent> containerEvents = containerEventDao.findById(dynamoDbId);
        return (containerEvents == null
                || containerEvents.isEmpty()
                || containerEvents.get(0) == null
                || containerEvents.get(0).getContainerEventSubmission() == null)
                ? null
                : containerEvents.get(0);
    }

    /**
     * Update ContainerEvent with matched transactions
     * @param containerEvent - Container Event with references to be matched to transactions
     * @return boolean - True found matching transactions (BK, SI, or BL)
     * False - did not find any matching transactions
     * @throws ProcessingException - If not found
     */
    protected boolean updateContainerEventWithMatchedTransactions(ContainerEvent containerEvent) throws IOException {
        if ( containerEvent != null && transactionSearchService.findMatchingTransactions(containerEvent) ) {
            String matchedTransactions = String.join("",
                    (containerEvent.getEnrichedProperties().getMatchedBookings() != null &&
                            containerEvent.getEnrichedProperties().getMatchedBookings().size() > 0) ? "Booking, " : "",
                    (containerEvent.getEnrichedProperties().getMatchedShippingInstructions() != null &&
                            containerEvent.getEnrichedProperties().getMatchedShippingInstructions().size() > 0) ? "Shipping Instructions, " : "",
                    (containerEvent.getEnrichedProperties().getMatchedBillOfLadings() != null &&
                            containerEvent.getEnrichedProperties().getMatchedBillOfLadings().size() > 0) ? "Bill Of Lading, " : "")
                    .replaceAll("..$", "");
            log.info("Successfully matched container event Id {} to {}", containerEvent.getHashKey(), matchedTransactions);
            return true;
        }
        return false;
    }

    /**
     * Find subscriptions for requested customers (4F references)
     * @param recipients List of requested recipients to receive an outbound status event notification
     * @return List of Outbound Container Event Subscriptions for subscribed customers
     */
    protected Set<Subscription> getSubscriptionForRequestedRecipients(Set<NetworkParticipant> recipients) {
        Set<String> companyIds = (recipients != null)
                ? recipients
                    .stream()
                    .map(NetworkParticipant::getInttraCompanyId)
                    .collect(Collectors.toSet())
                : Collections.emptySet();
        return integrationSubscriptionService.getOutboundSubscriptions(companyIds);
    }

    /**
     * Find subscriptions for customers from matched products (BK, SI, BL)
     * @param recipientCompanyIds List of INTTRA Company Ids from matched products
     * @return List of Outbound Container Event Subscriptions for subscribed customers
     */
    protected Set<Subscription> getSubscriptionsForMatchedRecipients(Set<String> recipientCompanyIds) {
        return (recipientCompanyIds != null)
                ? integrationSubscriptionService.getOutboundSubscriptions(recipientCompanyIds)
                : new HashSet<>();
    }

    /**
     * Find unique list of integration profiles formats from given set of subscriptions
     * For each IPF, save inbound container event to outbound container event
     * @param containerEvent - Inbound container event
     * @param subscriptions - List of subscriptions
     */
    protected void processOutbound(ContainerEvent containerEvent, Set<Subscription> subscriptions) {
        Map<String, String> inboundTokens = ProcessingConstants.buildContainerEventTokens(containerEvent);
        integrationSubscriptionService.getSubscriptionsPerIntegrationProfileFormat(subscriptions)
                .forEach( (integrationProfileFormat, subscription) -> {
                    MetaData metaData = null;
                    ContainerEventOutbound containerEventOutbound = null;
                    Map<String, String> tokens = new HashMap<>(inboundTokens);
                    try {
                        containerEventOutbound = createContainerEventOutbound(integrationProfileFormat, subscription, containerEvent);
                        LocalDateTime beforeSave = LocalDateTime.now(Clock.systemUTC());
                        log.debug("Saving Container Event Outbound to DDB for Integration Profile Format Id {}, with Inbound DDB ID {}", integrationProfileFormat.getIntegrationProfileFormatId(), containerEventOutbound.getInboundContainerEventId());
                        containerEventOutboundDao.save(containerEventOutbound);
                        long delayInMills = ChronoUnit.MILLIS.between(beforeSave, LocalDateTime.now(Clock.systemUTC()));
                        if (delayInMills/1000.0 > 30.0) {
                            log.warn("Took {} seconds to save Container Event Outbound to DDB - {}", (delayInMills/1000.0), containerEventOutbound);
                        }
                        tokens.putAll(ProcessingConstants.buildContainerEventOutboundTokens(containerEventOutbound));
                        tokens.put(ProcessingConstants.SUBSCRIPTION_KEY, subscription.getHashKey());
                        metaData = getMetaData(containerEventOutbound);
                        if (integrationProfileFormat.getTransactionsPerFile() > 1) {
                            sendToOutboundTable(tokens, integrationProfileFormat);
                        } else {
                            sendToOutboundSqs(tokens, metaData);
                        }
                        eventLogHandler.logEvent(metaData, Json.toJsonString(new ContainerEventResponse(containerEvent.getHashKey())), getMetadataComponentName(), true, tokens, null);
                    } catch (Exception e) {
                        if (metaData == null) {
                            String rootWorkflowId = randomGenerator.randomUUID();
                            metaData = new MetaData.Builder(
                                    rootWorkflowId,
                                    rootWorkflowId,
                                    rootWorkflowId,
                                    null,
                                    null,
                                    getMetadataComponentName(),
                                    LocalDateTime.now(Clock.systemUTC()))
                                    .setExitStatus(MetaData.EXIT_STATUS_FAILURE)
                                    .build();
                        }
                        String message = (containerEvent != null)
                                ? Json.toJsonString(new ContainerEventResponse(containerEvent.getHashKey()))
                                : Json.toJsonString(Map.of("id", "missing inbound container event id"));
                        eventLogHandler.logEvent(metaData, message, getMetadataComponentName(), false, tokens, e);
                    }
                });
    }

    protected ContainerEventOutbound createContainerEventOutbound(IntegrationProfileFormat integrationProfileFormat,
                                                                  Subscription subscription,
                                                                  ContainerEvent containerEvent) {
        GISOutboundDetails gisOutboundDetails = createGisOutboundDetails(integrationProfileFormat);
        return containerEventOutboundDao.createContainerEventOutbound(
                        String.valueOf(integrationProfileFormat.getIntegrationProfileFormatId())
                        , subscription
                        , containerEvent.getHashKey()
                        , gisOutboundDetails);
    }

    protected GISOutboundDetails createGisOutboundDetails(IntegrationProfileFormat integrationProfileFormat) {
        try {
            String receiverEDIId = integrationProfileFormat.getReceiverEdiId();
            Format format = formatService.getFormat(String.valueOf(integrationProfileFormat.getFormatId()));
            if (format == null) {
                log.warn("Could not find format {}", integrationProfileFormat.getFormatId());
                return null;
            }

            //NOTE: Inbound format set the same as outbound format which may not work for GIS
            //If output file is not correct, then retrieve inbound format from file
            return GISOutboundDetails.builder()
                    .receiverEDIId(receiverEDIId)
                    .outboundFormat(StatusEventFormat.getByFormat(format.getFormat()))
                    .inboundFormat(StatusEventFormat.getByFormat(format.getFormat()))
                    .build();
        } catch (Exception e) {
            log.warn("Failed to create GIS Details from Integration Profile Format Id: {}", integrationProfileFormat.getIntegrationProfileFormatId());
            return null;
        }
    }

    protected void sendToOutboundSqs(Map<String, String> tokens, MetaData metaData) {
        log.info("Sending outbound event IPF ID: {} Sort Key: {} to outbound SQS {}",
                metaData.getProjections().getOrDefault(ProcessingConstants.CE_OUT_IPF, "<No IPF>"),
                metaData.getProjections().getOrDefault(ProcessingConstants.CE_OUT_SORT, "<No Sort>"),
                outboundSQS.getUrl());
        this.sqsClient.sendMessage(outboundSQS.getUrl(), Json.toJsonString(metaData));
        tokens.put(ProcessingConstants.CE_OUT_DELIVERY, outboundSQS.getUrl());
    }

    protected void sendToOutboundTable(Map<String, String> tokens, IntegrationProfileFormat integrationProfileFormat) {
        boolean incrementResult = containerEventOutboundThresholdDao.incrementTransactionCount(integrationProfileFormat.getIntegrationProfileFormatId(), integrationProfileFormat.getTransactionsPerFile(), integrationProfileFormat.getTimeLimitInMinutes());
        log.info("Incremented transaction count for IPF {} to {}", integrationProfileFormat.getIntegrationProfileFormatId(), incrementResult) ;
        tokens.put(ProcessingConstants.CE_OUT_DELIVERY, "containerEventOutboundDynamoDB");
    }

    protected MetaData getMetaData(ContainerEventOutbound containerEventOutbound) {
        String rootWorkflowId = randomGenerator.randomUUID();
        Map<String, String> projections = new HashMap<>();
        projections.put(CONTAINER_EVENT_OUTBOUND_OBJECT, Json.toJsonString(containerEventOutbound));
        return new MetaData.Builder(
                rootWorkflowId,
                rootWorkflowId,
                rootWorkflowId,
                null,
                null,
                getMetadataComponentName(),
                LocalDateTime.now(Clock.systemUTC()))
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .setProjections(projections)
                .build();
    }
}

