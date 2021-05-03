package com.inttra.mercury.visibility.outbound.processor;

import com.amazonaws.services.sqs.model.Message;
import com.google.inject.Inject;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.messaging.util.Json;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.common.processor.StatusEventProcessor;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.common.processor.sqs.SqsMessageHandler;
import com.inttra.mercury.visibility.outbound.config.OutboundProcessorConfig;
import com.inttra.mercury.visibility.outbound.processor.gis.GISOutboundGenerator;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

import static com.inttra.mercury.visibility.common.processor.ProcessingConstants.CONTAINER_EVENT_OUTBOUND_OBJECT;

@Slf4j
public class OutboundSqsProcessor implements StatusEventProcessor<Message> {
    public static final String COMPONENT = "visibility-outbound";
    private final OutboundProcessorConfig config;
    private final SqsMessageHandler sqsMessageHandler;
    private final GISOutboundGenerator gisOutboundGenerator;
    private final EventLogHandler eventLogger;

    @Inject
    public OutboundSqsProcessor(SQSClient sqsClient,
                                OutboundProcessorConfig config,
                                GISOutboundGenerator gisOutboundGenerator,
                                EventLogHandler eventLogger) {
        this.config = config;
        this.sqsMessageHandler = new SqsMessageHandler(sqsClient, config.getInboundSqsConfig(), config.getSqsThreadPoolConfig(), this::process);
        this.gisOutboundGenerator = gisOutboundGenerator;
        this.eventLogger = eventLogger;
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
            log.debug("Processing workflowId : {}", metaData.getWorkflowId());
            containerEventOutbound = getContainerEventOutboundFromMetaData(metaData);

            log.info("Processing Outbound DDB : {}-{}", containerEventOutbound.getHashKey(), containerEventOutbound.getSortKey());
            gisOutboundGenerator.createAndSendSingleTransaction(containerEventOutbound);
            logEvent(metaData, sqsMessage.getBody(), containerEventOutbound, true, null);
        } catch (Exception e) {
            log.error("Failed Outbound SQS Processor", e);
            logEvent(metaData, sqsMessage.getBody(), containerEventOutbound, false, e);
            throw new ProcessingException(e);
        }
    }

    private ContainerEventOutbound getContainerEventOutboundFromMetaData(MetaData metaData) {
        Map<String, String> projections = metaData.getProjections();
        String ceOutboundJson = (projections != null)
                ? projections.getOrDefault(CONTAINER_EVENT_OUTBOUND_OBJECT, null)
                : null;
        ContainerEventOutbound containerEventOutbound = Json.fromJsonString(ceOutboundJson, ContainerEventOutbound.class);
        if (containerEventOutbound == null) {
            throw new IllegalArgumentException("MetaData is missing Container Event Outbound in projections");
        }
        return containerEventOutbound;
    }


    private void logEvent(MetaData metaData, String content, ContainerEventOutbound containerEventOutbound, boolean status, Exception failure) {
        Map<String, String> tokens =  new HashMap<>();
        if (containerEventOutbound != null) {
            tokens.put(ProcessingConstants.CE_DYNAMO_ID, containerEventOutbound.getInboundContainerEventId());
            tokens.put(ProcessingConstants.CE_OUT_DYNAMO_ID, containerEventOutbound.getHashKey() + ":" + containerEventOutbound.getSortKey());
        }
        eventLogger.logEvent(metaData, content, COMPONENT, status, tokens, failure);
    }
}
