package com.inttra.mercury.visibility.common.processor.matcher;

import com.amazonaws.services.sqs.model.Message;
import com.google.inject.Inject;
import com.inttra.mercury.messaging.model.Event;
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
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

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
     * Find unique list of integration profiles formats from given set of subscriptions
     * For each IPF, save outbound transactions to outbound container event
     * @param containerEvent - Inbound container event
     * @param subscriptions - List of subscriptions
     * @param metaData - Details about the inbound container event transactions - used for Transaction Tracking
     * @param inboundTokens - Additional details about the process or transactions - used for Transaction Tracking
     * @param sqsMessage - Inbound message which initiate the process - used for Transaction Tracking
     */
    protected void processOutbound(ContainerEvent containerEvent,
                                   Set<Subscription> subscriptions,
                                   MetaData metaData,
                                   Map<String, String> inboundTokens,
                                   Message sqsMessage) {
        integrationSubscriptionService.getSubscriptionsPerIntegrationProfileFormat(subscriptions)
                .forEach( (integrationProfileFormat, subscription) -> {
                    MetaData outboundMetaData = null;
                    ContainerEventOutbound containerEventOutbound = null;
                    Map<String, String> tokens = new HashMap<>(inboundTokens);
                    try {
                        containerEventOutbound = createContainerEventOutbound(integrationProfileFormat, subscription, containerEvent);
                        LocalDateTime beforeSave = LocalDateTime.now(Clock.systemUTC());
                        log.debug("Saving Container Event Outbound to DDB for Integration Profile Format Id {}, with Inbound DDB ID {}", integrationProfileFormat.getIntegrationProfileFormatId(), containerEventOutbound.getInboundContainerEventId());
                        containerEventOutbound = containerEventOutboundDao.save(containerEventOutbound);
                        long delayInMills = ChronoUnit.MILLIS.between(beforeSave, LocalDateTime.now(Clock.systemUTC()));
                        if (delayInMills/1000.0 > 30.0) {
                            log.warn("Took {} seconds to save Container Event Outbound to DDB - {}", (delayInMills/1000.0), containerEventOutbound);
                        }
                        tokens.putAll(ProcessingConstants.buildContainerEventOutboundTokens(containerEventOutbound));
                        if (integrationProfileFormat.getTransactionsPerFile() > 1) {
                            outboundMetaData = sendToOutboundTable(tokens, integrationProfileFormat, metaData);
                        } else {
                            outboundMetaData = sendToOutboundSqs(tokens, metaData, containerEventOutbound);
                        }
                        eventLogHandler.logEvent(outboundMetaData, sqsMessage.getBody(), getMetadataComponentName(), true, tokens, null);
                    } catch (Exception e) {
                        if (outboundMetaData == null) {
                            outboundMetaData = metaData;
                        }
                        eventLogHandler.logEvent(outboundMetaData, sqsMessage.getBody(), getMetadataComponentName(), false, tokens, e);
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

    protected MetaData sendToOutboundSqs(Map<String, String> tokens,
                                         MetaData metaData,
                                         ContainerEventOutbound containerEventOutbound) {
        log.info("Sending outbound event IPF ID: {} Sort Key: {} to outbound SQS {}",
                containerEventOutbound.getIntegrationProfileFormatId(),
                containerEventOutbound.getSortKey(),
                outboundSQS.getUrl());
        Map<String, String> projections = new HashMap<>();
        projections.put(ProcessingConstants.CONTAINER_EVENT_OUTBOUND_OBJECT, Json.toJsonString(containerEventOutbound));
        MetaData sqsMetaData =   new MetaData.Builder(
                randomGenerator.randomUUID(),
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
        tokens.put(Event.Token.DROP_OFF_QUEUE, outboundSQS.getUrl());
        return sqsMetaData;
    }

    protected MetaData sendToOutboundTable(Map<String, String> tokens, IntegrationProfileFormat integrationProfileFormat, MetaData metaData) {
        boolean incrementResult = containerEventOutboundThresholdDao.incrementTransactionCount(integrationProfileFormat.getIntegrationProfileFormatId(), integrationProfileFormat.getTransactionsPerFile(), integrationProfileFormat.getTimeLimitInMinutes());
        log.info("Incremented transaction count for IPF {} to {}", integrationProfileFormat.getIntegrationProfileFormatId(), incrementResult) ;
        tokens.put(ProcessingConstants.CE_OUT_DELIVERY, "containerEventOutboundDynamoDB");
        return new MetaData.Builder(
                randomGenerator.randomUUID(),
                metaData.getParentWorkflowId(),
                metaData.getRootWorkflowId(),
                metaData.getBucket(),
                metaData.getFileName(),
                getMetadataComponentName(),
                LocalDateTime.now(Clock.systemUTC()))
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .setProjections(new HashMap<>())
                .build();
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

