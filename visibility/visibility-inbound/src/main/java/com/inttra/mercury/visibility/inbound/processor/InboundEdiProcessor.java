package com.inttra.mercury.visibility.inbound.processor;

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
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.processor.StatusEventProcessor;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.common.processor.sqs.SqsMessageHandler;
import com.inttra.mercury.visibility.common.service.S3WorkspaceService;
import com.inttra.mercury.visibility.inbound.config.InboundProcessorConfig;
import com.inttra.mercury.visibility.inbound.processor.mapper.InboundMapperFactory;
import com.inttra.mercury.visibility.inbound.processor.mapper.InboundToSubmissionMapper;
import com.inttra.mercury.visibility.inbound.processor.model.EdiContainerEvent;
import com.inttra.mercury.visibility.inbound.service.ContainerEventService;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static com.inttra.mercury.visibility.common.processor.ProcessingConstants.DYNAMO_ID;

@Slf4j
public class InboundEdiProcessor implements StatusEventProcessor<Message> {
    public static final String COMPONENT = "visibility-inbound";
    private final S3WorkspaceService s3WorkspaceService;
    private final InboundMapperFactory ediMapperFactory;
    private final ContainerEventService containerEventService;
    private final EventLogger eventLogger;
    private final RandomGenerator randomGenerator;
    private final SqsMessageHandler sqsMessageHandler;
    private final InboundProcessorConfig config;

    @Inject
    public InboundEdiProcessor(SQSClient sqsClient,
                               InboundProcessorConfig config,
                               S3WorkspaceService s3WorkspaceService,
                               InboundMapperFactory ediMapperFactory,
                               ContainerEventService containerEventService,
                               EventLogger eventLogger,
                               RandomGenerator randomGenerator) {
        this.config = config;
        this.sqsMessageHandler = new SqsMessageHandler(sqsClient, config.getInboundSqsConfig(), config.getThreadPoolConfig(), this::process);
        this.s3WorkspaceService = s3WorkspaceService;
        this.ediMapperFactory = ediMapperFactory;
        this.containerEventService = containerEventService;
        this.eventLogger = eventLogger;
        this.randomGenerator = randomGenerator;
    }

    @Override
    public void start() {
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
        ContainerEvent containerEvent = null;
        Exception failureCause = null;
        try {
            metaData = Json.fromJsonString(sqsMessage.getBody(), MetaData.class);
            log.info("Processing workflowId : {}", metaData.getWorkflowId());
            startRunEvent = startRunEvent(metaData, sqsMessage);

            // Get Content (from s3)
            EdiContainerEvent ediContainerEvent = getEdiContainerEvent(metaData);

            // Convert EDI message to Canonical version
            ContainerEventSubmission containerEventSubmission = getContainerEventSubmission(ediContainerEvent);

            // Validate and save
            containerEvent = containerEventService.validateAndPersist(containerEventSubmission);

            log.info("Successfully persisted container event. Id: {}", containerEvent.getHashKey());
            passed = true;
        } catch (Exception e) {
            log.error("Failed inbound EDI processing", e);
            failureCause = e;
            throw new ProcessingException(e);
        } finally {
            if (metaData != null) {
                try {
                    Map<String, String> newProperties = (containerEvent != null)
                            ? Map.of(DYNAMO_ID, containerEvent.getHashKey())
                            : null;
                    Annotations annotations = (failureCause != null)
                            ? ErrorHelper.createAnnotations(failureCause, COMPONENT)
                            : null;
                    MetaData newMetaData = updateMetaData(metaData, passed, newProperties);
                    publishCloseRunEvent(newMetaData, startRunEvent, passed, newProperties, annotations);
                } catch (Exception e) {
                    log.error("Failed logging message to event tracker", e);
                }
            }
        }
    }

    private EdiContainerEvent getEdiContainerEvent(MetaData metaData)  throws IOException {
        String ediAsJson = s3WorkspaceService.getEncodedContent(metaData.getBucket(), metaData.getFileName());
        return Json.fromJsonString(ediAsJson, EdiContainerEvent.class);
    }

    private ContainerEventSubmission getContainerEventSubmission(EdiContainerEvent ediContainerEvent)  throws IOException , ProcessingException{
        InboundToSubmissionMapper mapper = ediMapperFactory.getMapper(ediContainerEvent.getDataSourceType());
        if (mapper == null) {
            throw new ProcessingException(String.format("Could not find an appropriate mapper for EDI Data Source %s", ediContainerEvent.getDataSourceType()));
        }
        Optional<ContainerEventSubmission>  containerEventSubmission = mapper.map(ediContainerEvent);
        return containerEventSubmission.orElseThrow(() -> new ProcessingException(String.format("Could not convert inbound EDI to Canonical Container Event: %s", ediContainerEvent)));
    }

    private Event startRunEvent(MetaData metaData, Message sqsMessage) {
        String runId = randomGenerator.randomUUID();
        return eventLogger.logStartRunEvent(metaData, runId, sqsMessage.getBody(), COMPONENT);
    }

    private MetaData updateMetaData(MetaData metaData,
                                    boolean status,
                                    Map<String, String> additionalProperties) {
        String exitStatus = (status) ? MetaData.EXIT_STATUS_SUCCESS : MetaData.EXIT_STATUS_FAILURE;
        Map<String, String> projections = new HashMap<>(metaData.getProjections());
        if (additionalProperties != null && additionalProperties.size() > 0) {
            projections.putAll(additionalProperties);
        }
        return new MetaData.Builder(
                metaData.getWorkflowId(),
                metaData.getParentWorkflowId(),
                metaData.getRootWorkflowId(),
                metaData.getBucket(),
                metaData.getFileName(),
                COMPONENT,
                LocalDateTime.now())
                .setProjections(projections)
                .setExitStatus(exitStatus)
                .build();
    }

    private void publishCloseRunEvent(final MetaData metaData, final Event startRunEvent,
                                      boolean success, final Map<String, String> tokens,
                                      Annotations annotations) {
        eventLogger.logCloseRunEvent(
                metaData,
                startRunEvent,
                startRunEvent.getRunId(),
                metaData.toJsonString(),
                COMPONENT,
                success,
                tokens,
                annotations);
    }
}

