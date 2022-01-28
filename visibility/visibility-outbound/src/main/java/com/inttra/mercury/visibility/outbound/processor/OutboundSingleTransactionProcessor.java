package com.inttra.mercury.visibility.outbound.processor;

import com.amazonaws.services.sqs.model.Message;
import com.google.inject.Inject;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.messaging.util.Json;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundDao;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.common.processor.StatusEventProcessor;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.common.processor.sqs.SqsMessageHandler;
import com.inttra.mercury.visibility.outbound.config.OutboundProcessorConfig;
import com.inttra.mercury.visibility.outbound.config.SqsProcessConfig;
import com.inttra.mercury.visibility.outbound.processor.gis.GISOutboundGenerator;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

@Slf4j
public class OutboundSingleTransactionProcessor implements StatusEventProcessor<Message> {
    public static final String COMPONENT = "visibility-outbound";
    private final OutboundProcessorConfig config;
    private final SqsMessageHandler sqsMessageHandler;
    private final GISOutboundGenerator gisOutboundGenerator;
    private final EventLogHandler eventLogger;
    private final ContainerEventOutboundDao containerEventOutboundDao;

    @Inject
    public OutboundSingleTransactionProcessor(SQSClient sqsClient,
                                              OutboundProcessorConfig config,
                                              GISOutboundGenerator gisOutboundGenerator,
                                              EventLogHandler eventLogger,
                                              ContainerEventOutboundDao containerEventOutboundDao) {
        this.config = config;
        SqsProcessConfig sqsProcessConfig = config.getMultiTransactionSqsProcessConfig();
        this.sqsMessageHandler = new SqsMessageHandler(sqsClient, sqsProcessConfig.getSqsConfig(), sqsProcessConfig.getSqsThreadPoolConfig(), this::process);
        this.gisOutboundGenerator = gisOutboundGenerator;
        this.eventLogger = eventLogger;
        this.containerEventOutboundDao= containerEventOutboundDao;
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

    @Override
    public void process(Message sqsMessage) throws ProcessingException {
        ContainerEventOutbound containerEventOutbound = null;
        MetaData metaData = null;
        try {
            metaData = Json.fromJsonString(sqsMessage.getBody(), MetaData.class);
            log.info("Processing workflowId: {}", metaData.getWorkflowId());
            containerEventOutbound = getContainerEventOutboundFromMetaData(metaData);

            log.info("Processing CE Outbound Id: {}-{}", containerEventOutbound.getHashKey(), containerEventOutbound.getSortKey());
            gisOutboundGenerator.createAndSendSingleTransaction(containerEventOutbound, metaData, sqsMessage);
        } catch (Exception e) {
            log.error("Failed Outbound SQS Processor", e);
            logEvent(metaData, sqsMessage.getBody(), containerEventOutbound, false, e);
            throw new ProcessingException(e);
        }
    }

    private ContainerEventOutbound getContainerEventOutboundFromMetaData(MetaData metaData) {
        ContainerEventOutbound containerEventOutbound = null;
        Map<String, String> projections = metaData.getProjections();
        if (projections != null) {
            ContainerEventOutbound searchContainerEventOutbound = ContainerEventOutbound.builder()
                    .integrationProfileFormatId(projections.get(ProcessingConstants.CE_OUT_IPF))
                    .sequenceNumber(projections.get(ProcessingConstants.CE_OUT_SORT))
                    .build();
            containerEventOutbound = containerEventOutboundDao.findOne(searchContainerEventOutbound).orElse(null);
        }
        if (containerEventOutbound == null) {
            throw new IllegalArgumentException(String.format("Could not find Container Event Outbound with Projections - %s", projections));
        }
        return containerEventOutbound;
    }


    private void logEvent(MetaData metaData, String content, ContainerEventOutbound containerEventOutbound, boolean status, Exception failure) {
        Map<String, String> tokens =  ProcessingConstants.buildContainerEventOutboundTokens(containerEventOutbound);
        if (containerEventOutbound != null) {
            tokens.put(ProcessingConstants.CE_DYNAMO_ID, containerEventOutbound.getInboundContainerEventId());
        }
        eventLogger.logEvent(metaData, content, COMPONENT, status, tokens, failure);
    }
}
