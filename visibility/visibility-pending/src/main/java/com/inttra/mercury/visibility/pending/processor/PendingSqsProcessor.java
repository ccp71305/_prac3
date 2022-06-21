package com.inttra.mercury.visibility.pending.processor;

import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughputExceededException;
import com.amazonaws.services.sqs.model.Message;
import com.google.inject.Inject;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.messaging.util.Json;
import com.inttra.mercury.messaging.util.RandomGenerator;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventPending;
import com.inttra.mercury.visibility.common.networkservices.format.FormatService;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundThresholdDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventPendingDao;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.common.processor.StatusEventProcessor;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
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
    public static final List<String> PREFIX = List.of(
            "0", "1", "2", "3", "4", "5", "6", "7", "8", "9",
            "a", "b", "c", "d", "e", "f"
    );
    public static final List<String> PREFIX_LIST =
            PREFIX.stream()
                    .flatMap(firstChar -> PREFIX.stream().map(secondChar -> ContainerEvent.PRIMARY_KEY_PREFIX + firstChar + secondChar))
                    .collect(Collectors.toList());

    public static final String COMPONENT = "visibility-pending";
    private static final int VISIBILITY_TIMEOUT_IN_HOURS = 12;
    // Maximum number of weeks to retry matching
    private static final int MAX_WEEKS = 1;
    // Number of hours in MAX_WEEKS
    private static final double HOURS_IN_MAX_WEEKS = MAX_WEEKS * 7 * 24.0;
    // With a 12-hour visibility timeout: 2 times per day * 7 days per week * # weeks
    private static final double MAX_READ_ATTEMPTS = HOURS_IN_MAX_WEEKS / VISIBILITY_TIMEOUT_IN_HOURS;
    private final PendingProcessorConfig config;
    private final SqsMessageHandler sqsMessageHandler;

    @Inject
    public PendingSqsProcessor(SQSClient sqsClient,
                               PendingProcessorConfig config,
                               TransactionSearchService transactionSearchService,
                               IntegrationSubscriptionService integrationSubscriptionService,
                               RandomGenerator randomGenerator,
                               ContainerEventDao containerEventDao,
                               ContainerEventOutboundDao containerEventOutboundDao,
                               ContainerEventOutboundThresholdDao containerEventOutboundThresholdDao,
                               FormatService formatService,
                               EventLogHandler eventLogHandler,
                               ContainerEventPendingDao containerEventPendingDao) {
        super(sqsClient,
                transactionSearchService,
                integrationSubscriptionService,
                randomGenerator,
                containerEventDao,
                containerEventOutboundDao,
                containerEventOutboundThresholdDao,
                formatService,
                config.getOutboundSqsConfig(),
                eventLogHandler,
                containerEventPendingDao);
        this.config = config;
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
            pendingFilter = Json.fromJsonString(sqsMessage.getBody(), PendingFilter.class);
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
                } catch(Exception e) {
                    log.error("Failed to match", e);
                }
            });
            if (pendingContainerEventList != null && pendingContainerEventList.size() > 0) {
                log.debug("Create Date: {}, Prefix: {}, CE count: {}, Duration (s): {}, Query Time (s): {}\n\n",
                        pendingFilter.getProcessDate(),
                        pendingFilter.getPrefix(),
                        pendingContainerEventList.size(),
                        (Duration.between(startTIme, LocalDateTime.now()).toMillis() / 1000.0),
                        (Duration.between(startTIme, endQuery).toMillis() / 1000.0));
            }

        } catch (Exception e) {
            // If provisioning error, then don't copy to DLQ, don't delete SQS message - will be reprocessed
            // Any other error, then  copy to DLQ, delete SQS message
            if (e instanceof ProvisionedThroughputExceededException) {
                log.warn("Provisioning error while processing pending filter {}", pendingFilter);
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
                eventLogHandler.logEvent(metaData, Json.toJsonString(containerEventPending), COMPONENT,true, tokens, null);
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

