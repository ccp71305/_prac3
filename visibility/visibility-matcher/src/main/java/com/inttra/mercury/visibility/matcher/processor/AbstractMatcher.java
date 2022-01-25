package com.inttra.mercury.visibility.matcher.processor;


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
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundThresholdDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventPendingDao;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.matcher.processor.elasticsearch.TransactionSearchService;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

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
    protected final ContainerEventPendingDao containerEventPendingDao;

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
                           EventLogHandler eventLogHandler,
                           ContainerEventPendingDao containerEventPendingDao) {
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
        this.containerEventPendingDao = containerEventPendingDao;
    }

    abstract protected String getMetadataComponentName();

    /**
     * Find unique list of integration profiles formats from given set of subscriptions
     * For each IPF, save outbound transactions to outbound container event
     * @param containerEvent - Inbound container event
     * @param subscriptions - List of subscriptions
     * @param metaData - Details about the inbound container event transactions - used for Transaction Tracking
     * @param inboundTokens - Additional details about the process or transactions - used for Transaction Tracking
     * @param eventLoggerContent - Inbound message which initiate the process - used for Transaction Tracking
     */
    protected void processOutbound(ContainerEvent containerEvent,
                                   Set<Subscription> subscriptions,
                                   MetaData metaData,
                                   Map<String, String> inboundTokens,
                                   String eventLoggerContent) {
        integrationSubscriptionService.getSubscriptionsPerIntegrationProfileFormat(subscriptions)
                .forEach( (integrationProfileFormat, subscription) -> {
                    MetaData outboundMetaData = null;
                    ContainerEventOutbound containerEventOutbound = null;
                    Map<String, String> tokens = new HashMap<>(inboundTokens);
                    try {
                        containerEventOutbound = createContainerEventOutbound(integrationProfileFormat, subscription, containerEvent);
                        LocalDateTime beforeSave = LocalDateTime.now(Clock.systemUTC());
                        containerEventOutbound = containerEventOutboundDao.save(containerEventOutbound);
                        long delayInMills = ChronoUnit.MILLIS.between(beforeSave, LocalDateTime.now(Clock.systemUTC()));
                        if (delayInMills/1000.0 > 30.0) {
                            log.warn("Took {} seconds to save Container Event Outbound to DDB - {}", (delayInMills/1000.0), containerEventOutbound);
                        }
                        tokens.putAll(ProcessingConstants.buildContainerEventOutboundTokens(containerEventOutbound));
                        if (integrationProfileFormat.getTransactionsPerFile() > 1) {
                            outboundMetaData = sendToOutboundTable(tokens, metaData, containerEventOutbound, integrationProfileFormat);
                        } else {
                            outboundMetaData = sendToOutboundSqs(tokens, metaData, containerEventOutbound);
                        }
                        eventLogHandler.logEvent(outboundMetaData, eventLoggerContent, getMetadataComponentName(), true, tokens, null);
                    } catch (Exception e) {
                        String ceOutId = (containerEventOutbound != null)
                                ? "CE Outbound -> " + containerEventOutbound.getHashKey() + "," + containerEventOutbound.getSortKey()
                                : "Container Event Outbound not created";
                        log.error("CE Inbound {} -> {} File to create outbound message", containerEvent.getHashKey(),ceOutId, e);
                        if (outboundMetaData == null) {
                            outboundMetaData = metaData;
                        }
                        eventLogHandler.logEvent(outboundMetaData, eventLoggerContent, getMetadataComponentName(), false, tokens, e);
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
            log.warn("Failed to create GIS Details from Integration Profile Format Id: {}, due to {}", integrationProfileFormat.getIntegrationProfileFormatId(), e.getMessage());
            return null;
        }
    }

    protected MetaData sendToOutboundSqs(Map<String, String> tokens,
                                         MetaData metaData,
                                         ContainerEventOutbound containerEventOutbound) {
        log.info("CE Inbound {} -> CE Outbound -> {},{} sent to SQS {}",
                containerEventOutbound.getInboundContainerEventId(),
                containerEventOutbound.getHashKey(),
                containerEventOutbound.getSortKey(),
                outboundSQS.getUrl());
        Map<String, String> projections = new HashMap<>(metaData.getProjections());
        projections.put(ProcessingConstants.CE_OUT_IPF, containerEventOutbound.getHashKey());
        projections.put(ProcessingConstants.CE_OUT_SORT, containerEventOutbound.getSortKey());
        MetaData sqsMetaData =   new MetaData.Builder(
                metaData.getWorkflowId(),
                metaData.getParentWorkflowId(),
                metaData.getRootWorkflowId(),
                metaData.getBucket(),
                metaData.getFileName(),
                getMetadataComponentName(),
                LocalDateTime.now(Clock.systemUTC()))
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .setProjections(projections)
                .build();

        this.sqsClient.sendMessage(outboundSQS.getUrl(), Json.toJsonString(sqsMetaData));
        tokens.put(ProcessingConstants.CE_OUT_DELIVERY, outboundSQS.getUrl());
        return sqsMetaData;
    }

    protected MetaData sendToOutboundTable(Map<String, String> tokens,
                                           MetaData metaData,
                                           ContainerEventOutbound containerEventOutbound,
                                           IntegrationProfileFormat integrationProfileFormat) {
        boolean incrementResult = containerEventOutboundThresholdDao.incrementTransactionCount(integrationProfileFormat.getIntegrationProfileFormatId(), integrationProfileFormat.getTransactionsPerFile(), integrationProfileFormat.getTimeLimitInMinutes());
        log.info("CE Inbound {} -> CE Outbound Table -> {},{}, with increment status: {}",
                containerEventOutbound.getInboundContainerEventId(),
                containerEventOutbound.getHashKey(),
                containerEventOutbound.getSortKey(),
                incrementResult);
        tokens.put(ProcessingConstants.CE_OUT_DELIVERY, "containerEventOutboundDynamoDB");
        return new MetaData.Builder(
                metaData.getWorkflowId(),
                metaData.getParentWorkflowId(),
                metaData.getRootWorkflowId(),
                metaData.getBucket(),
                metaData.getFileName(),
                getMetadataComponentName(),
                LocalDateTime.now(Clock.systemUTC()))
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .setProjections(new HashMap<>(metaData.getProjections()))
                .build();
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

}
