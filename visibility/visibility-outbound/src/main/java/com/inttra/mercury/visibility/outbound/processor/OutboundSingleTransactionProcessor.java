package com.inttra.mercury.visibility.outbound.processor;

import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughputExceededException;
import com.amazonaws.services.sqs.model.Message;
import com.google.inject.Inject;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutboundMetaData;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundThresholdDao;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.common.processor.StatusEventProcessor;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.common.processor.sqs.SqsMessageHandler;
import com.inttra.mercury.visibility.outbound.config.OutboundProcessorConfig;
import com.inttra.mercury.visibility.outbound.config.SqsProcessConfig;
import com.inttra.mercury.visibility.outbound.processor.gis.OutboundGenerator;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Slf4j
public class OutboundSingleTransactionProcessor implements StatusEventProcessor<Message> {
    public static final String COMPONENT = "visibility-outbound";

    private final OutboundProcessorConfig config;
    private final SqsMessageHandler sqsMessageHandler;
    private final OutboundGenerator outboundGenerator;
    private final ContainerEventOutboundDao containerEventOutboundDao;
    private final ContainerEventDao containerEventDao;
    private final ContainerEventOutboundThresholdDao containerEventOutboundThresholdDao;
    private final IntegrationProfileFormatService integrationProfileFormatService;
    private final EventLogHandler eventLogHandler;

    @Inject
    public OutboundSingleTransactionProcessor(SQSClient sqsClient,
                                              OutboundProcessorConfig config,
                                              OutboundGenerator outboundGenerator,
                                              ContainerEventOutboundDao containerEventOutboundDao, ContainerEventDao containerEventDao,
                                              ContainerEventOutboundThresholdDao containerEventOutboundThresholdDao,
                                              IntegrationProfileFormatService integrationProfileFormatService,
                                              EventLogHandler eventLogHandler) {
        this.config = config;
        this.containerEventDao = containerEventDao;
        SqsProcessConfig sqsProcessConfig = config.getSingleTransactionSqsProcessConfig();
        this.sqsMessageHandler = new SqsMessageHandler(sqsClient, sqsProcessConfig.getSqsConfig(), sqsProcessConfig.getSqsThreadPoolConfig(), this::process);
        this.outboundGenerator = outboundGenerator;
        this.containerEventOutboundThresholdDao = containerEventOutboundThresholdDao;
        this.integrationProfileFormatService = integrationProfileFormatService;
        this.containerEventOutboundDao = containerEventOutboundDao;
        this.eventLogHandler = eventLogHandler;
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

    /**
     * The BODY of the sqs message should be a JSON representation of a MetaData object
     * After converting the JSON string into a MetaDta Object, there should be an JSON representation
     * of a Container Event Outbound object. After converting the JSON string to an Object,
     * save the outbound transaction to DynamoDB
     * Get the Integration Profile Format. If the transactions per file is 1, then create an outbound file
     * Otherwise increment outbound threshold table for batch processing
     * @param sqsMessage SQS Message containing outbound transaction to be saved and then processed
     * @throws ProcessingException Failure when any error is thrown
     */
    @Override
    public void process(Message sqsMessage) throws ProcessingException {
        MetaData metaData = null;
        ContainerEventOutbound containerEventOutbound = null;
        try {
            System.out.println(sqsMessage.getBody());
            metaData = JsonSupport.fromJson(sqsMessage.getBody(), MetaData.class);
            log.info("Processing SQS ID: {}, WorkflowId: {}", sqsMessage.getMessageId(), metaData.getWorkflowId());

            // Get and save Container Event Outbound Transaction
            containerEventOutbound = getAndSaveContainerEventOutbound(metaData);

            // Get IPF
            IntegrationProfileFormat ipf =
                    integrationProfileFormatService.getIntegrationProfileFormat(containerEventOutbound.getIntegrationProfileFormatId());

            // If IPF is valid, then process otherwise throw error
            if (ipf != null) {
                if (Objects.requireNonNullElse(ipf.getTransactionsPerFile(), 1) == 1) {
                    log.info("CE Inbound {} -> Writing Single CS Outbound -> {}-{}",
                            containerEventOutbound.getInboundContainerEventId(),
                            containerEventOutbound.getHashKey(),
                            containerEventOutbound.getSortKey());
                    ContainerEventOutboundMetaData containerEventOutboundMetaData = ContainerEventOutboundMetaData.builder()
                            .outboundEvent(containerEventOutbound)
                            .inboundEvent(getInboundContainerEvent(containerEventOutbound.getInboundContainerEventId())).build();
                    outboundGenerator.createAndSendSingleTransaction(containerEventOutboundMetaData, sqsMessage);
                } else {
                    boolean incrementResult = containerEventOutboundThresholdDao.incrementTransactionCount(
                            ipf.getIntegrationProfileFormatId(), ipf.getTransactionsPerFile(), ipf.getTimeLimitInMinutes());
                    log.info("CE Inbound {} -> Increment CE Outbound Threshold Table For IPF -> {}, status: {}",
                            containerEventOutbound.getInboundContainerEventId(),
                            ipf.getIntegrationProfileFormatId(),
                            incrementResult);
                }
            } else {
                throw new IllegalArgumentException("Could not find Integration Profile Format " + containerEventOutbound.getIntegrationProfileFormatId());
            }
        } catch (Exception e) {
            if (metaData == null) {
                metaData = new MetaData.Builder(
                        UUID.randomUUID().toString(),
                        UUID.randomUUID().toString(),
                        UUID.randomUUID().toString(),
                        null,
                        null,
                        COMPONENT,
                        LocalDateTime.now(Clock.systemUTC()))
                        .setExitStatus(MetaData.EXIT_STATUS_FAILURE)
                        .setProjections(new HashMap<>())
                        .build();
            }
            String ceId =  (containerEventOutbound != null)
                    ? String.format("Container Event Outbound Id: %s-%s, with Container Inbound Id: %s",
                            containerEventOutbound.getHashKey(),
                            containerEventOutbound.getSortKey(),
                            containerEventOutbound.getInboundContainerEventId())
                    : "Could not resolve Container Outbound Event Id from SQS Body: " + sqsMessage.getBody();

            // If provisioning error (ProvisionedThroughputExceededException)
            //      then don't copy to DLQ, don't delete SQS message - will be reprocessed automatically
            // Any other error - can be reprocessed by moving messages from DLQ
            //      then copy to DLQ, delete SQS message
            //TODO: Consider adding auto-retry for network service outage
            if (e instanceof ProvisionedThroughputExceededException) {
                log.warn("{} - Provisioning error occurred. Sending back to SQS for retry", ceId);
                sqsMessageHandler.setDoNoSendToDlqKey(sqsMessage);
                sqsMessageHandler.setDoNotDelete(sqsMessage);
            } else {
                log.error("{} - Failed Outbound Processor", ceId, e);
                try {
                    Map<String, String> tokens =
                            ProcessingConstants.buildContainerEventOutboundTokens(containerEventOutbound);
                    eventLogHandler.logEvent(metaData, sqsMessage.getBody(), COMPONENT,false, tokens, e);
                } catch (Exception logExp) {
                    log.error("{} - Could not write event ", ceId, logExp);
                }
            }
            throw new ProcessingException(e);
        }
    }

    private ContainerEventOutbound getAndSaveContainerEventOutbound(MetaData metaData) {
        String json = null;
        if (metaData == null ||
                metaData.getProjections() == null ||
                metaData.getProjections().isEmpty() ||
                Strings.isNullOrEmpty((json =
                        metaData.getProjections().get(ProcessingConstants.CONTAINER_EVENT_OUTBOUND_OBJECT)))) {
            throw new IllegalArgumentException("Invalid Meta Data - missing container event outbound JSON");
        }
        ContainerEventOutbound containerEventOutbound = JsonSupport.fromJson(json, ContainerEventOutbound.class);
        log.debug("Processing Container Event Outbound: {}-{}", containerEventOutbound.getHashKey(),
                containerEventOutbound.getSortKey() );

        // Save container event outbound transaction with current date/time
        return containerEventOutboundDao.save(
                        containerEventOutbound.getIntegrationProfileFormatId(),
                        containerEventOutbound.getSubscription(),
                        containerEventOutbound.getInboundContainerEventId(),
                        containerEventOutbound.getGisOutboundDetails());
    }

    private ContainerEvent getInboundContainerEvent(String inboundContainerEventId) {
        List<ContainerEvent> containerEvents = containerEventDao.findById(inboundContainerEventId);
        if (containerEvents == null || containerEvents.isEmpty()) {
            throw new IllegalArgumentException(String.format("Could not find inbound transaction with ID %s", inboundContainerEventId));
        }
        return containerEvents.get(0);
    }

}
