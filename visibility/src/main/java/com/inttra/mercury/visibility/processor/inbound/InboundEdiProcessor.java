package com.inttra.mercury.visibility.processor.inbound;

import com.amazonaws.services.sqs.model.Message;
import com.google.inject.Inject;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.messaging.util.Json;
import com.inttra.mercury.visibility.config.SQSConfig;
import com.inttra.mercury.visibility.config.ThreadPoolConfig;
import com.inttra.mercury.visibility.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.processor.inbound.mapper.InboundMapperFactory;
import com.inttra.mercury.visibility.processor.inbound.mapper.InboundToSubmissionMapper;
import com.inttra.mercury.visibility.processor.inbound.model.EdiContainerEvent;
import com.inttra.mercury.visibility.processor.inbound.sqs.SqsMessageHandler;
import com.inttra.mercury.visibility.service.ContainerEventService;
import com.inttra.mercury.visibility.service.S3WorkspaceService;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.Optional;

@Slf4j
public class InboundEdiProcessor extends SqsMessageHandler {
    private final S3WorkspaceService s3WorkspaceService;
    private final InboundMapperFactory ediMapperFactory;
    private final ContainerEventService containerEventService;

    @Inject
    public InboundEdiProcessor(SQSClient sqsClient,
                               SQSConfig sqsConfig,
                               ThreadPoolConfig threadPoolConfig,
                               S3WorkspaceService s3WorkspaceService,
                               InboundMapperFactory ediMapperFactory,
                               ContainerEventService containerEventService) {
        super(sqsClient, sqsConfig, threadPoolConfig);
        this.s3WorkspaceService = s3WorkspaceService;
        this.ediMapperFactory = ediMapperFactory;
        this.containerEventService = containerEventService;
    }

    @Override
    public void process(Message message) throws Exception {
        String workflowId = null;
        final MetaData metaData = Json.fromJsonString(message.getBody(), MetaData.class);
        workflowId = metaData.getWorkflowId();
        log.info("Processing workflowId : {}", workflowId);

        // Get Content (from s3)
        EdiContainerEvent ediContainerEvent = getEdiContainerEvent(metaData);

        // Convert EDI message to Canonical version
        ContainerEventSubmission containerEventSubmission = getContainerEventSubmission( ediContainerEvent );

        // Validate and save
        ContainerEvent containerEvent = containerEventService.validateAndPersist(containerEventSubmission);

        log.info("Successfully persisted container event. Id: {}", containerEvent.getHashKey());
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

}

