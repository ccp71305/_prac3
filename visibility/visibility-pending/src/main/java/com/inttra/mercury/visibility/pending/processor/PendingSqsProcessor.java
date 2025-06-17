package com.inttra.mercury.visibility.pending.processor;

import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughputExceededException;
import com.amazonaws.services.sqs.model.Message;
import com.google.inject.Inject;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.messaging.util.RandomGenerator;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventPending;
import com.inttra.mercury.visibility.common.networkservices.format.FormatService;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventPendingDao;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.common.processor.StatusEventProcessor;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.common.processor.exception.RecoverableException;
import com.inttra.mercury.visibility.common.processor.model.PendingFilter;
import com.inttra.mercury.visibility.common.processor.sqs.SqsMessageHandler;
import com.inttra.mercury.visibility.matcher.processor.AbstractMatcher;
import com.inttra.mercury.visibility.matcher.processor.IntegrationSubscriptionService;
import com.inttra.mercury.visibility.matcher.processor.elasticsearch.TransactionSearchService;
import com.inttra.mercury.visibility.pending.config.PendingProcessorConfig;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Slf4j
public class PendingSqsProcessor extends AbstractMatcher implements StatusEventProcessor<Message> {
    public static final String COMPONENT = "visibility-pending";
    private final PendingProcessorConfig config;
    private final SqsMessageHandler sqsMessageHandler;
    private final IntegrationProfileFormatService integrationProfileFormatService;

    @Inject
    public PendingSqsProcessor(SQSClient sqsClient,
                               PendingProcessorConfig config,
                               TransactionSearchService transactionSearchService,
                               IntegrationSubscriptionService integrationSubscriptionService,
                               RandomGenerator randomGenerator,
                               ContainerEventDao containerEventDao,
                               ContainerEventOutboundDao containerEventOutboundDao,
                               FormatService formatService,
                               EventLogHandler eventLogHandler,
                               ContainerEventPendingDao containerEventPendingDao,
                               IntegrationProfileFormatService integrationProfileFormatService) {
        super(sqsClient,
                transactionSearchService,
                integrationSubscriptionService,
                randomGenerator,
                containerEventDao,
                containerEventOutboundDao,
                formatService,
                config.getOutboundSqsConfig(),
                eventLogHandler,
                containerEventPendingDao,
                integrationProfileFormatService);
        this.config = config;
        this.integrationProfileFormatService = integrationProfileFormatService;
        this.sqsMessageHandler = new SqsMessageHandler(
                sqsClient,
                config.getInboundSqsConfig(),
                config.getSqsThreadPoolConfig(),
                this::process);
    }

    @Override
    public void start()  {
        sqsMessageHandler.start();
    }

    @Override
    public void stop()  {
        sqsMessageHandler.stop();
    }

    @Override
    public boolean isEnabled() {
        return this.config.isEnabled();
    }

    //AbstractMatcher methods
    @Override
    protected String getMetadataComponentName() {
        return COMPONENT;
    };

    @Override
    public void process(Message sqsMessage) throws ProcessingException {
        PendingFilter pendingFilter = null;
        try {
            pendingFilter = JsonSupport.fromJson(sqsMessage.getBody(), PendingFilter.class);
            if (pendingFilter.getProcessDate() == null || pendingFilter.getPrefix() == null) {
                throw new IllegalArgumentException("Could not get Pending Filter from SQS Body " + sqsMessage.getBody());
            }

            LocalDateTime startTIme = LocalDateTime.now();
            List<ContainerEventPending> pendingContainerEventList =
                    containerEventPendingDao.getPendingTransactionsByDate(pendingFilter.getProcessDate(),
                            pendingFilter.getPrefix());
            LocalDateTime endQuery = LocalDateTime.now();
            log.info("{} records found for pending filter : {}", pendingContainerEventList.size(), pendingFilter);

            Collection<Map<ContainerEventPending, ContainerEvent>> pendingListOfMap = collectAndGroup(pendingContainerEventList);
            pendingListOfMap.parallelStream().forEach(pendingMap -> {
                try {
                    transactionSearchService.bulkMatchTransactions(new ArrayList<>(pendingMap.values()));
                    pendingMap.forEach(this::updatePending);
                } catch (RecoverableException e) {
                    throw e;
                }
                catch(Exception e) {
                    log.error("Failed to match", e);
                }
            });
            if (pendingContainerEventList.size() > 0) {
                log.info("Create Date: {}, Prefix: {}, CE count: {}, Duration (s): {}, Query Time (s): {}",
                        pendingFilter.getProcessDate(),
                        pendingFilter.getPrefix(),
                        pendingContainerEventList.size(),
                        (Duration.between(startTIme, LocalDateTime.now()).toMillis() / 1000.0),
                        (Duration.between(startTIme, endQuery).toMillis() / 1000.0));
            }

        } catch (Exception e) {
            // If provisioning error (ProvisionedThroughputExceededException)
            //      then don't copy to DLQ, don't delete SQS message - will be reprocessed automatically
            // Any other error - can be reprocessed by moving messages from DLQ
            //      then copy to DLQ, delete SQS message
            //TODO: Consider adding auto-retry for network service outage
            if (e instanceof ProvisionedThroughputExceededException || e instanceof  RecoverableException) {
                log.warn("Provisioning or Elastic index busy error while processing pending filter {}. Sending back to SQS for retry", pendingFilter);
                sqsMessageHandler.setDoNoSendToDlqKey(sqsMessage);
                sqsMessageHandler.setDoNotDelete(sqsMessage);
            } else {
                log.error("Failed processing pending filter: {} with sqs message body {}",
                        pendingFilter, sqsMessage.getBody(), e);
            }
            throw new ProcessingException(e);
        }
    }

    private void updatePending(ContainerEventPending containerEventPending, ContainerEvent containerEvent) {
        if (containerEventPending != null && containerEvent != null) {
            boolean matchedTransaction =
                    containerEvent.getEnrichedProperties().getMatchedBookings().size() > 0 ||
                            containerEvent.getEnrichedProperties().getMatchedShippingInstructions().size() > 0 ||
                            containerEvent.getEnrichedProperties().getMatchedBillOfLadings().size() > 0;
            MetaData metaData = null;
            Map<String, String> tokens = null;
            if (matchedTransaction) {
                log.info("Container Event ID: {} matched", containerEventPending.getInboundContainerEventId());
                metaData = createMetaData(containerEvent, true);

                // Save container event before continuing
                containerEvent = containerEventDao.save(containerEvent);
                tokens = ProcessingConstants.buildContainerEventTokens(containerEvent);
                tokens.put(ProcessingConstants.MATCH_RESULT, String.valueOf(true));

                // Get Subscriptions for Recipients from matched products
                Set<Subscription> subscriptions = integrationSubscriptionService.getOutboundSubscriptionsByCompanyId(containerEvent.getEnrichedProperties().getRecipientCompanyIds());
                processOutbound(containerEvent, subscriptions, metaData, tokens);

                // remove pending transaction
                containerEventPendingDao.delete(containerEventPending);
                log.info("Deleted {}", containerEventPending.getInboundContainerEventId());
                eventLogHandler.logEvent(metaData, JsonSupport.toJsonString(containerEventPending), COMPONENT,true, tokens, null);
            }
        }
    }

    private Collection<Map<ContainerEventPending, ContainerEvent>> collectAndGroup(List<ContainerEventPending> pendingTransactions) {
        List<Map<ContainerEventPending, ContainerEvent>> listOfMaps = new ArrayList<>();
        if (pendingTransactions == null || pendingTransactions.isEmpty()) {
            return Collections.emptyList();
        }
        AtomicInteger counter = new AtomicInteger(0);
        return pendingTransactions
                .stream()
                .map(pending -> {
                    try {
                        ContainerEvent containerEvent = containerEventDao.getSingleById(pending.getInboundContainerEventId());
                        return Map.entry(pending, containerEvent);
                    } catch (Exception e) {
                        log.error("Failed to get Container Event from Pending Transaction - {}", pending.getInboundContainerEventId());
                    }
                    return null;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(
                        entry -> (counter.incrementAndGet() - 1) / config.getElasticsearchRequestLimit(),
                        Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue)))
                .values();
    }
}

