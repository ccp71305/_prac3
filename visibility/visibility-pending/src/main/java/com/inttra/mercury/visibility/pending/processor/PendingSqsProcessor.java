package com.inttra.mercury.visibility.pending.processor;

import com.amazonaws.services.sqs.model.Message;
import com.google.inject.Inject;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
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
import com.inttra.mercury.visibility.common.processor.sqs.SqsMessageHandler;
import com.inttra.mercury.visibility.matcher.processor.AbstractMatcher;
import com.inttra.mercury.visibility.matcher.processor.IntegrationSubscriptionService;
import com.inttra.mercury.visibility.matcher.processor.elasticsearch.TransactionSearchService;
import com.inttra.mercury.visibility.pending.config.PendingProcessorConfig;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class PendingSqsProcessor extends AbstractMatcher implements StatusEventProcessor<Message> {
    public static final List<String> PREFIX = List.of(
            "0", "1", "2", "3", "4", "5", "6", "7", "8", "9",
            "a", "b", "c", "d", "e", "f",
            "A", "B", "C", "D", "E", "F"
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
        this.sqsMessageHandler = new PendingSqsHandler(
                sqsClient,
                config.getInboundSqsConfig(),
                config.getSqsThreadPoolConfig(),
                this::process);
        if (PREFIX_LIST.size() != 484) {
            log.debug("Prefix list size not as expected: {}", PREFIX_LIST);
        }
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
        LocalDateTime startTIme = LocalDateTime.now();
        LocalDate createDate;
        try {
            createDate = LocalDate.parse(sqsMessage.getBody());
            if (createDate == null) {
                throw new IllegalArgumentException("Could not get Container Event Pending Create Date from SQS Body " + sqsMessage.getBody());
            }
            // get data from Pending DDB in small batches
            // ID is 'ce:' + UUID, so loop through each hex value
            PREFIX_LIST.forEach(prefix -> processPending(createDate, prefix));
        } catch (Exception e) {
            log.error("Failed Pending Loader Processor for Create Date {}", sqsMessage.getBody(), e);
            throw new ProcessingException(e);
        }
        log.debug("Create Date: {}, Overall Duration (s): {}", createDate, (Duration.between(startTIme, LocalDateTime.now()).toMillis()/1000.0));
    }

    private void processPending( LocalDate createDate, String prefix) {
        LocalDateTime startTIme = LocalDateTime.now();
        List<ContainerEventPending> pendingContainerEventList = containerEventPendingDao.getPendingTransactionsByDate(createDate, prefix);
        LocalDateTime endQuery = LocalDateTime.now();
        if (!pendingContainerEventList.isEmpty()) {
            pendingContainerEventList
                    .parallelStream()
                    .forEach(this::findMatch);
        }
        log.debug("Create Date: {}, Prefix: {}, CE count: {}, Duration (s): {}, Query Time (s): {}",
                createDate,
                prefix,
                pendingContainerEventList.size(),
                (Duration.between(startTIme, LocalDateTime.now()).toMillis()/1000.0),
                (Duration.between(startTIme, endQuery).toMillis()/1000.0));
    }

    private void findMatch( ContainerEventPending containerEventPending) {
        LocalDateTime startTIme = LocalDateTime.now();
        ContainerEvent containerEvent = null;
        Map<String, String> tokens = null;
        MetaData metaData = null;
        try {
            containerEvent = containerEventDao.getSingleById(containerEventPending.getInboundContainerEventId());
            if (containerEvent == null) {
                throw new IllegalArgumentException("Could not find Container Event Id " + containerEventPending.getInboundContainerEventId());
            }

            boolean foundMatchedTransactions = transactionSearchService.findMatchingTransactions(containerEvent);

            // find matching transactions
            if (foundMatchedTransactions) {
                log.info("Container Event ID: {} matched", containerEventPending.getInboundContainerEventId());
                metaData = createMetaData(true);

                // Save container event before continuing
                containerEvent = containerEventDao.save(containerEvent);
                tokens = ProcessingConstants.buildContainerEventTokens(containerEvent);
                tokens.put(ProcessingConstants.MATCH_RESULT, String.valueOf(true));

                // Get Subscriptions for Recipients from matched products
                Set<Subscription> subscriptions = integrationSubscriptionService.getOutboundSubscriptionsByCompanyId(containerEvent.getEnrichedProperties().getRecipientCompanyIds());
                processOutbound(containerEvent, subscriptions, metaData, tokens, containerEventPending.toString());

                // remove pending transaction
                containerEventPendingDao.delete(containerEventPending);
                log.debug("Deleted {}", containerEventPending.getInboundContainerEventId());
            }
        } catch (Exception e) {
            log.error("{} - Failed matching process for {}", containerEventPending, e);
            try {
                if (metaData == null){
                    metaData = createMetaData(false);
                }
                if (tokens == null) {
                    tokens = ProcessingConstants.buildContainerEventTokens(containerEvent);
                }
                eventLogHandler.logEvent(metaData, containerEventPending.toString(), COMPONENT,false, tokens, e);
            } catch (Exception logExp) {
                log.error("{} - Could not write event ", containerEventPending, logExp);
            }
        }
        log.debug("CE: {}, Duration (s): {}", containerEventPending.getInboundContainerEventId(), (Duration.between(startTIme, LocalDateTime.now()).toMillis()/1000.0));
    }

    private MetaData createMetaData(boolean exitStatus) {
        String rootWorkflowId = randomGenerator.randomUUID();
        return new MetaData.Builder(
                rootWorkflowId,
                rootWorkflowId,
                rootWorkflowId,
                null,
                null,
                COMPONENT,
                LocalDateTime.now(Clock.systemUTC()))
                .setExitStatus(exitStatus ? MetaData.EXIT_STATUS_SUCCESS : MetaData.EXIT_STATUS_FAILURE)
                .setProjections(new HashMap<>())
                .build();
    }

}

