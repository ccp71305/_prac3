package com.inttra.mercury.visibility.matcher.processor;


import com.google.inject.Inject;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.messaging.util.RandomGenerator;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.visibility.common.config.SQSConfig;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.model.containerEvent.GISOutboundDetails;
import com.inttra.mercury.visibility.common.model.containerEvent.converters.StatusEventEnvelopeCode;
import com.inttra.mercury.visibility.common.model.containerEvent.converters.StatusEventFormat;
import com.inttra.mercury.visibility.common.networkservices.format.FormatService;
import com.inttra.mercury.visibility.common.networkservices.format.model.Format;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventPendingDao;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.matcher.processor.elasticsearch.TransactionSearchService;
import com.inttra.mercury.visibility.subscription.SubscriptionHelper;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public abstract class AbstractMatcher {

    protected final SQSClient sqsClient;
    protected final TransactionSearchService transactionSearchService;
    protected final IntegrationSubscriptionService integrationSubscriptionService;
    protected final RandomGenerator randomGenerator;
    protected final ContainerEventDao containerEventDao;
    protected final ContainerEventOutboundDao containerEventOutboundDao;
    protected final FormatService formatService;
    protected final SQSConfig outboundSQS;
    protected final EventLogHandler eventLogHandler;
    protected final ContainerEventPendingDao containerEventPendingDao;
    protected final IntegrationProfileFormatService integrationProfileFormatService;
    public static final String PREMIUM_VISIBILITY = "PremiumVisibility";


    @Inject
    public AbstractMatcher(SQSClient sqsClient,
                           TransactionSearchService transactionSearchService,
                           IntegrationSubscriptionService integrationSubscriptionService,
                           RandomGenerator randomGenerator,
                           ContainerEventDao containerEventDao,
                           ContainerEventOutboundDao containerEventOutboundDao,
                           FormatService formatService,
                           SQSConfig outboundSQS,
                           EventLogHandler eventLogHandler,
                           ContainerEventPendingDao containerEventPendingDao, IntegrationProfileFormatService integrationProfileFormatService) {
        this.sqsClient = sqsClient;
        this.transactionSearchService = transactionSearchService;
        this.integrationSubscriptionService = integrationSubscriptionService;
        this.randomGenerator = randomGenerator;
        this.containerEventDao = containerEventDao;
        this.containerEventOutboundDao = containerEventOutboundDao;
        this.formatService = formatService;
        this.outboundSQS = outboundSQS;
        this.eventLogHandler = eventLogHandler;
        this.containerEventPendingDao = containerEventPendingDao;
        this.integrationProfileFormatService = integrationProfileFormatService;
    }

    abstract protected String getMetadataComponentName();

    /**
     * Find unique list of integration profiles formats from given set of subscriptions
     * For each distinct IPF, send outbound transactions to outbound SQS
     * @param containerEvent - Inbound container event
     * @param subscriptions - List of subscriptions
     * @param metaData - Details about the inbound container event transactions - used for Transaction Tracking
     * @param inboundTokens - Additional details about the process or transactions - used for Transaction Tracking
     */
    protected void processOutbound(ContainerEvent containerEvent,
                                   Set<Subscription> subscriptions,
                                   MetaData metaData,
                                   Map<String, String> inboundTokens) {
        subscriptions = filterSubscriptionsForPremiumVisibility(containerEvent, subscriptions);
        log.debug("Subscriptions for Container Event id : {} before filtering {}", containerEvent.getHashKey(),
                subscriptions.stream().map(subscription -> subscription.getInttraCompanyId() + " " + subscription.getHashKey()).collect(Collectors.toSet()));
        subscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, subscriptions, integrationProfileFormatService);
        log.debug("Subscriptions for Container Event id : {} after filtering {}", containerEvent.getHashKey(),
                subscriptions.stream().map(subscription -> subscription.getInttraCompanyId() + " " + subscription.getHashKey()).collect(Collectors.toSet()));

        // Create outbound transactions without saving to outbound table.
        List<ContainerEventOutbound> outboundTransactions =
                integrationSubscriptionService.getSubscriptionsPerIntegrationProfileFormat(subscriptions)
                        .entrySet()
                        .stream()
                        .map(entry -> createContainerEventOutbound(entry.getKey(), entry.getValue(), containerEvent))
                        .collect(Collectors.toList());

        // Send outbound transactions to SQS
        outboundTransactions.forEach(containerEventOutbound -> sendToOutboundSqs(containerEventOutbound, metaData,
                inboundTokens));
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
        Format format = formatService.getFormat(String.valueOf(integrationProfileFormat.getFormatId()));
        if (format == null) {
            throw new IllegalArgumentException(String.format("Could not retrieve format from service for IntegrationProfileFormat: %s", JsonSupport.toJsonString(integrationProfileFormat)));
        }

        String receiverEDIId = integrationProfileFormat.getReceiverEdiId();
        //NOTE: Inbound format set the same as outbound format which may not work for GIS
        //If output file is not correct, then retrieve inbound format from file
        return GISOutboundDetails.builder()
                .receiverEDIId(receiverEDIId)
                .outboundFormat(StatusEventFormat.getByFormat(format.getFormat()))
                .outboundEnvelopeCode(StatusEventEnvelopeCode.getByEnvelopeCode(format.getEnvelopeCode()))
                .inboundFormat(StatusEventFormat.getByFormat(format.getFormat()))
                .build();
    }

    protected void sendToOutboundSqs(ContainerEventOutbound containerEventOutbound, MetaData metaData,
                                     Map<String, String> inboundTokens) {
        Map<String,String> projections = new HashMap<>(metaData.getProjections());
        projections.putAll(inboundTokens);
        projections.put(ProcessingConstants.CONTAINER_EVENT_OUTBOUND_OBJECT, JsonSupport.toJsonString(containerEventOutbound));
        MetaData outboundMetaData = new MetaData.Builder(
                metaData.getWorkflowId(),
                metaData.getParentWorkflowId(),
                metaData.getRootWorkflowId(),
                null,
                null,
                getMetadataComponentName(),
                LocalDateTime.now(Clock.systemUTC()))
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .setProjections(projections)
                .build();
        log.info("CE Inbound {} -> CE Outbound -> {},{} sent to SQS {}",
                containerEventOutbound.getInboundContainerEventId(),
                containerEventOutbound.getHashKey(),
                containerEventOutbound.getSortKey(),
                outboundSQS.getUrl());
        this.sqsClient.sendMessage(outboundSQS.getUrl(), JsonSupport.toJsonString(outboundMetaData));
    }

    protected MetaData createMetaData(ContainerEvent containerEvent, boolean exitStatus) {
        String rootWorkflowId = null;
        String workflowId = null;
        Map<String, String> projections = null;
        if (containerEvent != null && containerEvent.getMetaData() != null) {
            rootWorkflowId = containerEvent.getMetaData().getRootWorkflowId();
            workflowId = containerEvent.getMetaData().getWorkflowId();
            projections = new HashMap<>(containerEvent.getMetaData().getProjections());
        } else {
            rootWorkflowId = randomGenerator.randomUUID();
            workflowId = rootWorkflowId;
            projections = new HashMap<>();
        }
        return new MetaData.Builder(
                workflowId,
                rootWorkflowId,
                rootWorkflowId,
                null,
                null,
                getMetadataComponentName(),
                LocalDateTime.now(Clock.systemUTC()))
                .setExitStatus(exitStatus ? MetaData.EXIT_STATUS_SUCCESS : MetaData.EXIT_STATUS_FAILURE)
                .setProjections(projections)
                .build();
    }

    public Set<Subscription> filterSubscriptionsForPremiumVisibility(final ContainerEvent containerEvent, Set<Subscription> subscriptions) {
        if (subscriptions != null && !subscriptions.isEmpty()) {
            return subscriptions.stream().filter(subscription -> (isPremiumEvent(containerEvent) && isPremiumVisibilitySubscriber(subscription))
                    || (!isPremiumEvent(containerEvent) && !isPremiumVisibilitySubscriber(subscription))).collect(Collectors.toSet());

        }
        return Collections.emptySet();
    }

    private boolean isPremiumEvent(ContainerEvent containerEvent) {
        return Boolean.TRUE.equals(containerEvent.getContainerEventSubmission().getPremiumEvent());
    }

    private boolean isPremiumVisibilitySubscriber(Subscription subscription) {
        boolean hasPremiumVisibility = false;
        if (subscription != null && subscription.getReadOnlyConfigurations() != null) {
            hasPremiumVisibility = subscription.getReadOnlyConfigurations().get(PREMIUM_VISIBILITY) != null &&
                    Boolean.TRUE.equals(Boolean.parseBoolean(subscription.getReadOnlyConfigurations().get(PREMIUM_VISIBILITY)));
        }
        return hasPremiumVisibility;
    }
}
