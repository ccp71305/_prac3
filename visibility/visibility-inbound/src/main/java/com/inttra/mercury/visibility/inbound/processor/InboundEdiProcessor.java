package com.inttra.mercury.visibility.inbound.processor;

import com.amazonaws.services.sqs.model.Message;
import com.google.inject.Inject;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.messaging.util.Json;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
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
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Slf4j
public class InboundEdiProcessor implements StatusEventProcessor<Message> {
    public static final String COMPONENT = "visibility-inbound";
    private final S3WorkspaceService s3WorkspaceService;
    private final InboundMapperFactory ediMapperFactory;
    private final ContainerEventService containerEventService;
    private final EventLogHandler eventLogger;
    private final SqsMessageHandler sqsMessageHandler;
    private final InboundProcessorConfig config;

    @Inject
    public InboundEdiProcessor(SQSClient sqsClient,
                               InboundProcessorConfig config,
                               S3WorkspaceService s3WorkspaceService,
                               InboundMapperFactory ediMapperFactory,
                               ContainerEventService containerEventService,
                               EventLogHandler eventLogger) {
        this.config = config;
        this.sqsMessageHandler = new SqsMessageHandler(sqsClient, config.getInboundSqsConfig(), config.getThreadPoolConfig(), this::process);
        this.s3WorkspaceService = s3WorkspaceService;
        this.ediMapperFactory = ediMapperFactory;
        this.containerEventService = containerEventService;
        this.eventLogger = eventLogger;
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
        ContainerEvent containerEvent = null;
        try {
            metaData = Json.fromJsonString(sqsMessage.getBody(), MetaData.class);
            log.info("Processing workflowId : {}", metaData.getWorkflowId());

            // Get Content (from s3)
            EdiContainerEvent ediContainerEvent = getEdiContainerEvent(metaData);

            // Convert EDI message to Canonical version
            ContainerEventSubmission containerEventSubmission = getContainerEventSubmission(ediContainerEvent);

            // Validate and save
            containerEvent = containerEventService.validateAndPersist(containerEventSubmission);

            log.info("Successfully persisted container event. Id: {}", containerEvent.getHashKey());
            logEvent(metaData, sqsMessage.getBody(), containerEvent, true, null);
        } catch (Exception e) {
            log.error("Failed inbound EDI processing", e);
            logEvent(metaData, sqsMessage.getBody(), containerEvent, false, e);
            throw new ProcessingException(e);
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

    private void logEvent(MetaData metaData, String content, ContainerEvent containerEvent, boolean status, Exception failure) {
        Map<String, String> tokens =  new HashMap<>();
        if (containerEvent != null) {
           tokens.put(ProcessingConstants.CE_DYNAMO_ID, containerEvent.getHashKey());
        }
        eventLogger.logEvent(metaData, content, COMPONENT, status, tokens, failure);
    }
}

