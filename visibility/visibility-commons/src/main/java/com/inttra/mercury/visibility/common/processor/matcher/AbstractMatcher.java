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
        return containerEvent != null && transactionSearchService.findMatchingTransactions(containerEvent);
    }

    /**
     * Process Container Event which has matched transactions
     * - Find subscriptions for unique list of company's
     * - Save enriched data to Container Event DDB
     * - Send Inbound Container Event to subscribed customers
     * @param containerEvent - Inbound Container Event with matched transactions
     */
    protected void processMatchedContainer(ContainerEvent containerEvent) {
        String matchedTransactions = String.join("",
                (containerEvent.getEnrichedProperties().getMatchedBookings() != null &&
                        containerEvent.getEnrichedProperties().getMatchedBookings().size() > 0) ? "Booking, " : "",
                (containerEvent.getEnrichedProperties().getMatchedShippingInstructions() != null &&
                        containerEvent.getEnrichedProperties().getMatchedShippingInstructions().size() > 0) ? "Shipping Instructions, " : "",
                (containerEvent.getEnrichedProperties().getMatchedBillOfLadings() != null &&
                        containerEvent.getEnrichedProperties().getMatchedBillOfLadings().size() > 0) ? "Bill Of Lading, " : "")
                .replaceAll("..$", "");
        log.info("Successfully matched container event Id {} to {}", containerEvent.getHashKey(), matchedTransactions);
        getSubscriptions(containerEvent);
        containerEventDao.update(containerEvent);
        processOutbound(containerEvent);
    }

    /**
     * Find subscriptions for each unique company (matched and 4F)
     * @param containerEvent - Inbound Container Event with matched transactions and 4F references
     */
    protected void getSubscriptions(ContainerEvent containerEvent) {
        Set<String> companyIds = new HashSet<>();
        // get resolved "4F" recipients from inbound message
        companyIds.addAll(
                (containerEvent.getEnrichedProperties().getRequestedRecipients() != null)
                        ? containerEvent.getEnrichedProperties().getRequestedRecipients()
                            .stream()
                            .map(NetworkParticipant::getInttraCompanyId)
                            .collect(Collectors.toSet())
                        : Collections.emptySet()
        );
        // get company ids from matched transactions
        companyIds.addAll(
                (containerEvent.getEnrichedProperties().getRecipientCompanyIds() != null)
                        ? containerEvent.getEnrichedProperties().getRecipientCompanyIds()
                        : Collections.emptySet()
        );

        // get set of subscriptions for company ids subscribed to receive T&T outbound
        containerEvent.getEnrichedProperties()
                .setSubscriptions(integrationSubscriptionService.getSubscriptions(companyIds));
    }

    /**
     * Save inbound container event to outbound container event, for company's wanting batched transactions
     * Send inbound container event to Outbound SQS, for company's wanting single transaction files
     * @param containerEvent - Inbound container event
     */
    protected void processOutbound(ContainerEvent containerEvent) {
        Map<String, String> tokens = ProcessingConstants.buildContainerEventTokens(containerEvent);
        integrationSubscriptionService.getSubscriptionsPerIntegrationProfileFormat(containerEvent.getEnrichedProperties().getSubscriptions())
                .forEach( (integrationProfileFormat, subscription) -> {
                    MetaData metaData = null;
                    ContainerEventOutbound containerEventOutbound = createContainerEventOutbound(integrationProfileFormat, subscription, containerEvent);
                    tokens.putAll(ProcessingConstants.buildContainerEventOutboundTokens(containerEventOutbound));
                    if (integrationProfileFormat.getTransactionsPerFile() > 1) {
                        metaData = sendToOutboundTable(containerEventOutbound, integrationProfileFormat, tokens);
                    } else {
                        metaData = sendToOutboundSqs(containerEventOutbound, tokens);
                    }
                    eventLogHandler.logEvent(metaData, Json.toJsonString(metaData), getMetadataComponentName(), true, tokens, null);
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

    protected MetaData sendToOutboundSqs(ContainerEventOutbound containerEventOutbound, Map<String, String> tokens) {
        MetaData metaData =  getMetaData(containerEventOutbound);
        log.debug("Sending new workflow {} to outbound SQS {}", metaData.getWorkflowId(),  outboundSQS.getUrl());
        this.sqsClient.sendMessage(outboundSQS.getUrl(), Json.toJsonString(metaData));
        tokens.put(ProcessingConstants.CE_OUT_PICKUP, outboundSQS.getUrl());
        return metaData;
    }

    protected MetaData sendToOutboundTable(ContainerEventOutbound containerEventOutbound,
                                           IntegrationProfileFormat integrationProfileFormat,
                                           Map<String, String> tokens) {
        log.debug("Saving Container Event Outbound to DDB for Integration Profile Format Id {}, with Inbound DDB ID {}", integrationProfileFormat.getIntegrationProfileFormatId(), containerEventOutbound.getInboundContainerEventId()) ;
        containerEventOutboundDao.save(containerEventOutbound);
        boolean incrementResult = containerEventOutboundThresholdDao.incrementTransactionCount(integrationProfileFormat.getIntegrationProfileFormatId(), integrationProfileFormat.getTransactionsPerFile(), integrationProfileFormat.getTimeLimitInMinutes());
        log.debug("Incremented transaction count for IPF {}, result = {}", integrationProfileFormat.getIntegrationProfileFormatId(), incrementResult) ;
        tokens.put(ProcessingConstants.CE_OUT_PICKUP, "containerEventOutboundDynamoDB");
        return getMetaData(containerEventOutbound);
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
