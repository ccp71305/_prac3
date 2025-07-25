package com.inttra.mercury.visibility.inbound.processor;

import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughputExceededException;
import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonParseException;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.cache.local.WithLocalCache;
import com.inttra.mercury.messaging.logging.EventGenerator;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.networkservices.exception.NetworkServicesException;
import com.inttra.mercury.visibility.common.networkservices.subscription.SubscriptionService;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Customization;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.common.processor.StatusEventProcessor;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.common.processor.sqs.SqsMessageHandler;
import com.inttra.mercury.visibility.common.service.S3WorkspaceService;
import com.inttra.mercury.visibility.inbound.config.InboundProcessorConfig;
import com.inttra.mercury.visibility.inbound.processor.customTransformer.InboundTransformerFactory;
import com.inttra.mercury.visibility.inbound.processor.mapper.InboundMapperFactory;
import com.inttra.mercury.visibility.inbound.processor.mapper.InboundToSubmissionMapper;
import com.inttra.mercury.visibility.inbound.processor.model.EdiContainerEvent;
import com.inttra.mercury.visibility.inbound.service.ContainerEventService;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.WebApplicationException;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
public class InboundEdiProcessor implements StatusEventProcessor<Message> {
    public static final String COMPONENT = "visibility-inbound";
    private final S3WorkspaceService s3WorkspaceService;
    private final InboundMapperFactory ediMapperFactory;
    private final ContainerEventService containerEventService;
    private final EventLogHandler eventLogHandler;
    private final SqsMessageHandler sqsMessageHandler;
    private final InboundProcessorConfig config;
    private final InboundTransformerFactory inboundTransformerFactory;
    private final SubscriptionService subscriptionService;

    @Inject
    public InboundEdiProcessor(SQSClient sqsClient,
                               InboundProcessorConfig config,
                               S3WorkspaceService s3WorkspaceService,
                               InboundMapperFactory ediMapperFactory,
                               ContainerEventService containerEventService,
                               EventLogHandler eventLogHandler,
                               InboundTransformerFactory inboundTransformerFactory,
                               SubscriptionService subscriptionService) {
        this.config = config;
        this.sqsMessageHandler = new SqsMessageHandler(sqsClient, config.getInboundSqsConfig(), config.getThreadPoolConfig(),
                this::process);
        this.s3WorkspaceService = s3WorkspaceService;
        this.ediMapperFactory = ediMapperFactory;
        this.containerEventService = containerEventService;
        this.eventLogHandler = eventLogHandler;
        this.inboundTransformerFactory = inboundTransformerFactory;
        this.subscriptionService = subscriptionService;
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
        long start = System.nanoTime();
        MetaData metaData = null;
        ContainerEvent containerEvent = null;
        ContainerEventSubmission containerEventSubmission = null;
        try {
            metaData = JsonSupport.fromJson(sqsMessage.getBody(), MetaData.class);
            log.info("Processing SQS ID: {}, WorkflowId: {}", sqsMessage.getMessageId(), metaData.getWorkflowId());

            // Get Content (from s3)
            EdiContainerEvent ediContainerEvent = getEdiContainerEventFromS3(metaData.getBucket(), metaData.getFileName());

            // Apply any custom transformations
            applyCustomizations(metaData, ediContainerEvent);

            // Convert EDI message to Canonical version
            containerEventSubmission = createContainerEventSubmission(ediContainerEvent);

            // create container event (validate and create)
            containerEvent = containerEventService.validateAndPersist(containerEventSubmission, metaData);
            log.info("WorkflowId: {} -> Created CE ID: {}", metaData.getWorkflowId(), containerEvent.getHashKey());

            logEvent(metaData, sqsMessage.getBody(), createTokens(containerEvent, null), true, null);

        } catch (Exception e) {
            String message = (metaData != null)
                    ? String.format("RootWorkflowId %s, WorkflowId: %s", metaData.getRootWorkflowId(),
                    metaData.getWorkflowId())
                    : "Unknown workflow";

            // If provisioning error (ProvisionedThroughputExceededException)
            //      then don't copy to DLQ, don't delete SQS message - will be reprocessed automatically
            // If network service outage (NetworkServicesException)
            //      then don't copy to DLQ, don't delete SQS message - will be reprocessed automatically
            // If validation error (WebApplicationException) - will not be reprocessed
            //      then don't copy to DLQ, delete SQS message
            // Any other error - can be reprocessed by moving messages from DLQ
            //      then copy to DLQ, delete SQS message
            if (e instanceof ProvisionedThroughputExceededException ) {
                log.warn("{} - Provisioning error occurred. Sending back to SQS for retry - {}", message, e.getMessage());
                sqsMessageHandler.setDoNoSendToDlqKey(sqsMessage);
                sqsMessageHandler.setDoNotDelete(sqsMessage);
            } else if (e instanceof NetworkServicesException) {
                log.warn("{} - Network Service error occurred. Sending back to SQS for retry", message, e);
                sqsMessageHandler.setDoNoSendToDlqKey(sqsMessage);
                sqsMessageHandler.setDoNotDelete(sqsMessage);
            } else {
                if (e instanceof WebApplicationException) {
                    sqsMessageHandler.setDoNoSendToDlqKey(sqsMessage);
                    log.warn("{} - Failed business validations - {}",message, e.getMessage(), e);
                } else {
                    log.error("{} - Failed inbound EDI processing", message, e);
                }
                try {
                    logEvent(metaData, sqsMessage.getBody(), createTokens(containerEvent, containerEventSubmission), false, e);
                } catch (Exception logExp) {
                    log.error("Could not write event ", logExp);
                }
            }
            throw new ProcessingException(e);
        } finally {
            long end = System.nanoTime();
            String message = "Completed ";
            if (sqsMessage != null) {
                message += "SQS ID : " + sqsMessage.getMessageId();
            }
            if (metaData != null) {
                message += "Workflow ID : " + metaData.getWorkflowId();
            }
            if (containerEvent != null) {
                message += "Container Event ID : " + containerEvent.getHashKey();
            }
            log.info("{} - Duration: {} ms", message, String.format("%.2f", (end - start)/1000000.0));
        }
    }

    private void applyCustomizations(MetaData metaData, EdiContainerEvent ediContainerEvent) {
        if (metaData.getProjections() != null) {
            List<Customization> transformers = getCustomization(
                    metaData.getProjections().get(ProcessingConstants.EDI_ID),
                    metaData.getProjections().get(ProcessingConstants.INTEGRATION_PROFILE_FORMAT_ID));
            transformers.forEach(transformer -> inboundTransformerFactory.getTransformer(transformer.getName()).customize(ediContainerEvent));
        }
    }

    private ContainerEventSubmission createContainerEventSubmission(EdiContainerEvent ediContainerEvent)  throws IOException , ProcessingException{
        InboundToSubmissionMapper mapper = ediMapperFactory.getMapper(ediContainerEvent.getDataSourceType());
        if (mapper == null) {
            throw new ProcessingException(String.format("Could not find an appropriate mapper for EDI Data Source %s", ediContainerEvent.getDataSourceType()));
        }
        Optional<ContainerEventSubmission>  containerEventSubmission = mapper.map(ediContainerEvent);
        return containerEventSubmission.orElseThrow(() -> new ProcessingException(String.format("Could not convert inbound EDI to Canonical Container Event: %s", ediContainerEvent)));
    }

    private Map<String, String> createTokens(ContainerEvent containerEvent, ContainerEventSubmission containerEventSubmission) {
        if (containerEvent != null) {
            return ProcessingConstants.buildContainerEventTokens(containerEvent);
        } else if (containerEventSubmission != null) {
            return ProcessingConstants.buildContainerEventSubmissionTokens(containerEventSubmission);
        } else {
            return new HashMap<>();
        }
    }

    private void logEvent(MetaData metaData, String content, Map<String, String>  tokens, boolean status, Exception exception) {
        tokens = Objects.requireNonNullElse(tokens, new HashMap<>());
        tokens.put(EventGenerator.PICK_UP_QUEUE, config.getInboundSqsConfig().getUrl());
        eventLogHandler.logEvent(metaData, content, COMPONENT, status, tokens, exception);
    }

    private EdiContainerEvent getEdiContainerEventFromS3(String bucket, String key) throws IOException {
        if (Strings.isNullOrEmpty(bucket)) {
            throw new IOException("Missing S3 Bucket");
        } else if (Strings.isNullOrEmpty(key)) {
            throw new IOException("Missing S3 Key");
        }
        String ediAsJson = s3WorkspaceService.getEncodedContent(bucket, key);
        EdiContainerEvent containerEvent;
        try {
            containerEvent = JsonSupport.fromJson(ediAsJson, EdiContainerEvent.class);
        } catch (Exception e) {
            if (e.getCause() instanceof JacksonException) {
                log.error("Failed to parse EDI JSON from S3 Bucket: {}, Key: {}", bucket, key, e);
                throw new WebApplicationException("Invalid Input File, Failed to transform EDI to INTTRA canonical", e);
            } else {
                throw e;
            }
        }
        return containerEvent;
    }

    @WithLocalCache(cacheName = "CE_SUBSCRIPTION_CUSTOMIZATIONS_CACHE", maximumSize = 500, expireAfterWriteInMinutes = 30, enableMetrics = true)
    private List<Customization> getCustomization(String ediId, String ipfId) {
        if (!Strings.isNullOrEmpty(ipfId) && !Strings.isNullOrEmpty(ediId)) {
            List<Subscription> subscriptions = subscriptionService.getSubscriptionsByEdiId(ediId);
            return subscriptions.stream()
                    // Find subscription with matching IPF ID
                    .filter(subscription -> {
                        return subscription.getEDIActions()
                                .stream()
                                .filter(action -> {
                                    return ipfId.equalsIgnoreCase(action.getRefId());
                                })
                                .findAny()
                                .orElse(null) != null;
                    })

                    // Find customizations
                    .filter(subscription -> subscription.getCustomizations() != null)

                    // Get list of custom transformers
                    .flatMap(subscription -> {
                        return subscription.getCustomizations().stream();
                    })

                    // Get active customizations only
                    .filter(Customization::isEnabled)

                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

}

