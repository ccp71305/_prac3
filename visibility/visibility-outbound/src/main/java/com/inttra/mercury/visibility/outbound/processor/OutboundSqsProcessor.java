package com.inttra.mercury.visibility.outbound.processor;

import com.amazonaws.services.sqs.model.Message;
import com.google.inject.Inject;
import com.inttra.mercury.messaging.logging.ErrorHelper;
import com.inttra.mercury.messaging.logging.EventLogger;
import com.inttra.mercury.messaging.model.Annotations;
import com.inttra.mercury.messaging.model.Event;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.messaging.util.Json;
import com.inttra.mercury.messaging.util.RandomGenerator;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.processor.StatusEventProcessor;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.common.processor.sqs.SqsMessageHandler;
import com.inttra.mercury.visibility.outbound.config.OutboundProcessorConfig;
import com.inttra.mercury.visibility.outbound.processor.gis.GISOutboundGenerator;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Map;

import static com.inttra.mercury.visibility.common.processor.ProcessingConstants.CONTAINER_EVENT_OUTBOUND_OBJECT;

@Slf4j
public class OutboundSqsProcessor implements StatusEventProcessor<Message> {
    public static final String COMPONENT = "visibility-outbound";
    private final OutboundProcessorConfig config;
    private final SqsMessageHandler sqsMessageHandler;
    private final GISOutboundGenerator gisOutboundGenerator;
    private final EventLogger eventLogger;
    private final RandomGenerator randomGenerator;

    @Inject
    public OutboundSqsProcessor(SQSClient sqsClient,
                                OutboundProcessorConfig config,
                                GISOutboundGenerator gisOutboundGenerator,
                                EventLogger eventLogger,
                                RandomGenerator randomGenerator) {
        this.config = config;
        this.sqsMessageHandler = new SqsMessageHandler(sqsClient, config.getInboundSqsConfig(), config.getSqsThreadPoolConfig(), this::process);
        this.gisOutboundGenerator = gisOutboundGenerator;
        this.eventLogger = eventLogger;
        this.randomGenerator = randomGenerator;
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
        MetaData metaData = null;
        Event startRunEvent = null;
        boolean passed = false;
        ContainerEventOutbound containerEventOutbound = null;
        Exception failureCause = null;
        try {
            metaData = Json.fromJsonString(sqsMessage.getBody(), MetaData.class);
            log.debug("Processing workflowId : {}", metaData.getWorkflowId());
            startRunEvent = startRunEvent(metaData, sqsMessage);

            containerEventOutbound = getContainerEventOutboundFromMetaData(metaData);

            log.info("Processing Outbound DDB : {}-{}", containerEventOutbound.getHashKey(), containerEventOutbound.getSortKey());
            gisOutboundGenerator.createAndSendSingleTransaction(containerEventOutbound);
            passed = true;
        } catch (Exception e) {
            failureCause = e;
            log.error("Failed Outbound SQS Processor", e);
            throw new ProcessingException(e);
        } finally {
            if (metaData != null) {
                try {
                    Annotations annotations = (failureCause != null)
                            ? ErrorHelper.createAnnotations(failureCause, COMPONENT)
                            : null;
                    MetaData newMetaData = updateMetaData(metaData, passed);
                    publishCloseRunEvent(newMetaData, startRunEvent, passed, annotations);
                } catch (Exception e) {
                    log.error("Failed logging message to event tracker", e);
                }
            }
        }
    }

    private Event startRunEvent(MetaData metaData, Message sqsMessage) {
        String runId = randomGenerator.randomUUID();
        return eventLogger.logStartRunEvent(metaData, runId, sqsMessage.getBody(), COMPONENT);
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

    private MetaData updateMetaData(MetaData metaData,
                                    boolean status) {
        String exitStatus = (status) ? MetaData.EXIT_STATUS_SUCCESS : MetaData.EXIT_STATUS_FAILURE;
        return new MetaData.Builder(
                metaData.getWorkflowId(),
                metaData.getParentWorkflowId(),
                metaData.getRootWorkflowId(),
                metaData.getBucket(),
                metaData.getFileName(),
                COMPONENT,
                LocalDateTime.now())
                .setProjections(metaData.getProjections())
                .setExitStatus(exitStatus)
                .build();
    }

    private void publishCloseRunEvent(final MetaData metaData, final Event startRunEvent,
                                      boolean success, Annotations annotations) {
        eventLogger.logCloseRunEvent(
                metaData,
                startRunEvent,
                startRunEvent.getRunId(),
                metaData.toJsonString(),
                COMPONENT,
                success,
                Collections.emptyMap(),
                annotations);
    }
}
