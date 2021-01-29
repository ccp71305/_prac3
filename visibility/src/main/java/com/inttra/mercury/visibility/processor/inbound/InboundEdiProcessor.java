package com.inttra.mercury.visibility.processor.inbound;

import com.amazonaws.services.sqs.model.Message;
import com.google.inject.Inject;
import com.inttra.mercury.messaging.logging.EventLogger;
import com.inttra.mercury.messaging.model.Event;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.messaging.util.Json;
import com.inttra.mercury.messaging.util.RandomGenerator;
import com.inttra.mercury.visibility.config.SQSConfig;
import com.inttra.mercury.visibility.config.ThreadPoolConfig;
import com.inttra.mercury.visibility.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.processor.inbound.mapper.InboundMapperFactory;
import com.inttra.mercury.visibility.processor.inbound.mapper.InboundToSubmissionMapper;
import com.inttra.mercury.visibility.processor.inbound.model.EdiContainerEvent;
import com.inttra.mercury.visibility.processor.sqs.SqsMessageHandler;
import com.inttra.mercury.visibility.service.ContainerEventService;
import com.inttra.mercury.visibility.service.S3WorkspaceService;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Slf4j
public class InboundEdiProcessor extends SqsMessageHandler {
    public static final String COMPONENT = "visibility";
    public static final String DYNAMO_ID = "dynamoDdId";
    private final S3WorkspaceService s3WorkspaceService;
    private final InboundMapperFactory ediMapperFactory;
    private final ContainerEventService containerEventService;
    private final EventLogger eventLogger;
    private RandomGenerator randomGenerator;
    private Clock clock;

    @Inject
    public InboundEdiProcessor(SQSClient sqsClient,
                               SQSConfig sqsConfig,
                               ThreadPoolConfig threadPoolConfig,
                               S3WorkspaceService s3WorkspaceService,
                               InboundMapperFactory ediMapperFactory,
                               ContainerEventService containerEventService,
                               EventLogger eventLogger,
                               RandomGenerator randomGenerator,
                               Clock clock) {
        super(sqsClient, sqsConfig, threadPoolConfig);
        this.s3WorkspaceService = s3WorkspaceService;
        this.ediMapperFactory = ediMapperFactory;
        this.containerEventService = containerEventService;
        this.eventLogger = eventLogger;
        this.randomGenerator = randomGenerator;
        this.clock = clock;
    }

    @Override
    public void process(Message message) throws Exception {
        final MetaData metaData = Json.fromJsonString(message.getBody(), MetaData.class);
        final String workflowId = metaData.getWorkflowId();
        final String runId = randomGenerator.randomUUID();
        log.info("Processing workflowId : {}", workflowId);
        final Event startRunEvent = startRunEvent(metaData, message, runId);
        boolean passed = false;
        ContainerEvent containerEvent = null;
        try {

            // Get Content (from s3)
            EdiContainerEvent ediContainerEvent = getEdiContainerEvent(metaData);

            // Convert EDI message to Canonical version
            ContainerEventSubmission containerEventSubmission = getContainerEventSubmission(ediContainerEvent);

            // Validate and save
            containerEvent = containerEventService.validateAndPersist(containerEventSubmission);

            log.info("Successfully persisted container event. Id: {}", containerEvent.getHashKey());
            passed = true;
        } finally {
            MetaData newMetaData = updateMetaData(metaData, passed);
            publishCloseRunEvent(
                    newMetaData,
                    startRunEvent,
                    runId,
                    containerEvent,
                    passed);
        }

    }

    @Override
    public String getSqsUrl() {return getSqsConfig().getValidationUrl();}

    @Override
    public String getSqsDqlUrl() {return getSqsConfig().getValidationDlqUrl();}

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

    private Event startRunEvent(MetaData metaData, Message message, String runId) {
        return eventLogger.logStartRunEvent(metaData, runId, message.getBody(), COMPONENT);
    }

    private MetaData updateMetaData(MetaData mData, boolean status) {
        String exitStatus = (status) ? MetaData.EXIT_STATUS_SUCCESS : MetaData.EXIT_STATUS_FAILURE;
        Map<String, String> projections = new HashMap<>(mData.getProjections());
        return new MetaData.Builder(
                mData.getWorkflowId(),
                mData.getParentWorkflowId(),
                mData.getRootWorkflowId(),
                mData.getBucket(),
                mData.getFileName(),
                COMPONENT,
                LocalDateTime.now())
                .setProjections(projections)
                .setExitStatus(exitStatus)
                .build();
    }

    private void publishCloseRunEvent(
            final MetaData metaData,
            final Event startRunEvent,
            final String runId,
            ContainerEvent containerEvent,
            boolean success) {
        final Map<String, String> tokenMap = new HashMap<>();
        if (containerEvent != null) {
            tokenMap.put(DYNAMO_ID, containerEvent.getHashKey());
        }
        eventLogger.logCloseRunEvent(
                metaData,
                startRunEvent,
                runId,
                metaData.toJsonString(),
                COMPONENT,
                success,
                tokenMap);
    }
}

