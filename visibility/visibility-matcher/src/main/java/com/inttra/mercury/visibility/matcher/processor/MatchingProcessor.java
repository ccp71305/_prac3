package com.inttra.mercury.visibility.matcher.processor;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.OperationType;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.messaging.util.Json;
import com.inttra.mercury.messaging.util.RandomGenerator;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.networkservices.format.FormatService;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundThresholdDao;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.common.processor.StatusEventProcessor;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.common.processor.matcher.AbstractMatcher;
import com.inttra.mercury.visibility.common.processor.matcher.IntegrationSubscriptionService;
import com.inttra.mercury.visibility.common.processor.matcher.TransactionSearchService;
import com.inttra.mercury.visibility.common.processor.sqs.SqsMessageHandler;
import com.inttra.mercury.visibility.matcher.config.MatcherProcessorConfig;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.common.Strings;

import java.io.IOException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public class MatchingProcessor extends AbstractMatcher implements StatusEventProcessor<Message> {
    public static final String COMPONENT = "visibilityMatcher";
    private static final AttributeValue EMPTY_ATTRIBUTE = new AttributeValue();

    private final ObjectMapper objectMapper = MatcherObjectMapper.getObjectMapper();
    private final SqsMessageHandler sqsMessageHandler;
    private final MatcherProcessorConfig config;

    @Inject
    public MatchingProcessor(SQSClient sqsClient,
                             MatcherProcessorConfig config,
                             TransactionSearchService transactionSearchService,
                             IntegrationSubscriptionService integrationSubscriptionService,
                             RandomGenerator randomGenerator,
                             ContainerEventDao containerEventDao,
                             ContainerEventOutboundDao containerEventOutboundDao,
                             ContainerEventOutboundThresholdDao containerEventOutboundThresholdDao,
                             FormatService formatService,
                             EventLogHandler eventLogHandler) {
        super(sqsClient,
                transactionSearchService,
                integrationSubscriptionService,
                randomGenerator,
                containerEventDao,
                containerEventOutboundDao,
                containerEventOutboundThresholdDao,
                formatService,
                config.getOutboundSqsConfig(),
                eventLogHandler);
        this.config = config;
        this.sqsMessageHandler = new SqsMessageHandler(sqsClient, config.getInboundSqsConfig(), config.getThreadPoolConfig(), this::process);
    }

    @Override
    public void start() {
        sqsMessageHandler.start();
    }

    @Override
    public void stop() {
        sqsMessageHandler.stop();
    }

    @Override
    public boolean isEnabled() {
        return this.config.isEnabled();
    }

    @Override
    public void process(Message sqsMessage) throws ProcessingException {
        try {
            String containerEventId = getContainerEventIdFromSqsMessage(sqsMessage);
            if (Strings.isNullOrEmpty(containerEventId)) {
                log.debug("Ignoring SNS notification");
                return;
            }
            log.info("Processing DDB Container Event ID : {}", containerEventId);
            ContainerEvent containerEvent = getContainerEvent(containerEventId);
            if (containerEvent != null) {
                // Match transactions
                if (updateContainerEventWithMatchedTransactions(containerEvent)) {
                    processMatchedContainer(containerEvent);
                } else {
                    processPending(containerEvent);
                }
            } else {
                log.debug("Ignoring DDB ID: {}", containerEventId);
            }
        } catch (Exception e) {
            log.error("Failed Matching Processor", e);
            throw new ProcessingException(e);
        }
    }

    //AbstractMatcher methods
    @Override
    protected String getMetadataComponentName() {
        return COMPONENT;
    };

    private String getContainerEventIdFromSqsMessage(Message sqsMessage) throws IOException {
        SNSEvent.SNS sns = objectMapper.readValue(sqsMessage.getBody(), SNSEvent.SNS.class);
        log.debug("SNS = {}", sns);
        DynamodbEvent.DynamodbStreamRecord dynamodbStreamRecord = objectMapper.readValue(sns.getMessage(), DynamodbEvent.DynamodbStreamRecord.class);
        Map<String, AttributeValue> keys = dynamodbStreamRecord.getDynamodb().getKeys();
        return (OperationType.fromValue(dynamodbStreamRecord.getEventName()) == OperationType.INSERT)
                ? keys.getOrDefault("id", EMPTY_ATTRIBUTE).getS()
                : null;
    }

    protected void processPending(ContainerEvent containerEvent) throws IOException {
        log.info("Did not match container event Id: {}", containerEvent.getHashKey());
        Map<String, String> tokens = ProcessingConstants.buildContainerEventTokens(containerEvent);
        String rootWorkflowId = randomGenerator.randomUUID();
        Map<String, String> projections = new HashMap<>();
        projections.put(ProcessingConstants.CE_DYNAMO_ID, containerEvent.getHashKey());
        projections.put(ProcessingConstants.PENDING_START_TIME, LocalDateTime.now(Clock.systemUTC()).toString());
        projections.put(ProcessingConstants.ATTEMPTS, String.valueOf(1));
        MetaData metaData = new MetaData.Builder(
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
        this.sqsClient.sendMessage(this.config.getPendingSqsConfig().getUrl(), Json.toJsonString(metaData));
        tokens.put(ProcessingConstants.CE_OUT_PICKUP, this.config.getPendingSqsConfig().getUrl());
        eventLogHandler.logEvent(metaData, Json.toJsonString(metaData), getMetadataComponentName(),true, tokens, null);
        log.debug("Sending workflow id {} to pending SQS {}", metaData.getWorkflowId(), this.config.getPendingSqsConfig().getUrl());
    }
}
