package com.inttra.mercury.oceanschedules.process.staging.tasks;

import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableMap;
import com.google.inject.Inject;
import com.inttra.mercury.log.MDC_TAG;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.exception.ExceptionEvent;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.exception.ExceptionEventHandler;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.EventLogger;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.model.Event;
import com.inttra.mercury.oceanschedules.process.common.listener.model.MetaData;
import com.inttra.mercury.oceanschedules.process.common.listener.model.SNSNotification;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.staging.config.OceanSchedulesLoaderConfig;

import java.io.IOException;
import java.time.LocalDate;
import java.util.HashMap;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.inttra.mercury.oceanschedules.process.staging.config.S3Config;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.MDC;

/**
 * Main task manager for processing a carrier's inbound OS staging data
 */
@Slf4j
public class OceanScheduleStagingProcessorTask {

    private final static ObjectMapper OBJECT_MAPPER = ObjectMapperUtil.getDefaultMapper();
    private final SQSClient sqsClient;
    private final OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig;
    private final StagedPortPairProcessor stagedPortPairProcessor;
    private final DeltaProcessor deltaProcessor;
    private final EventLogger eventLogger;
    private final ExceptionEventHandler exceptionEventHandler;
    private final static String SUCCESS = "success";
    private final static String FAILURE = "failure";
    private final static String CONTEXT_CODE = "contextCode";
    private final static String PUBLISH_SCHEDULE = "publishSchedule";
    private final static String SCAC = "scac";
    private final static String STAGING = "staging";
    private final static String STAGING_AND_LOADER_PROCESS = "stagingAndLoaderProcess";

    @Inject
    public OceanScheduleStagingProcessorTask(SQSClient sqsClient,
                                             OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig,
                                             StagedPortPairProcessor stagedPortPairProcessor,
                                             EventLogger eventLogger,
                                             ExceptionEventHandler exceptionEventHandler,
                                             DeltaProcessor deltaProcessor) {
        this.sqsClient = sqsClient;
        this.oceanSchedulesLoaderConfig = oceanSchedulesLoaderConfig;
        this.stagedPortPairProcessor = stagedPortPairProcessor;
        this.eventLogger = eventLogger;
        this.exceptionEventHandler = exceptionEventHandler;
        this.deltaProcessor = deltaProcessor;
    }

    public void process(List<Message> messages) {
        String messageId = null;
        String scac = null;
        String runId = null;
        String rootWorkflowId = null;
        MetaData metaData = null;
        MetaData initialMetaData = null;
        Message message = null;
        Event startRunEvent = null;
        boolean result = false;
        boolean workflowResult = true;
        Map<String, String> projections = new HashMap<>();
        String processDate = ObjectMapperUtil.LOCAL_DATE_FORMATTER.format(ZonedDateTime.now(ZoneId.of("UTC")));
        try {
            message = getMessage(messages);
            metaData = getMetaData(message);
            runId = UUID.randomUUID().toString();
            rootWorkflowId = UUID.randomUUID().toString();
            MDC.put(MDC_TAG.ID.getValue(), rootWorkflowId);
            if (metaData.getProjections() != null) {
                projections = metaData.getProjections();
                projections.put(CONTEXT_CODE, PUBLISH_SCHEDULE);
            } else {
                log.error("No Projections found in Metadata");
                throw new IllegalArgumentException("No Projections found in Metadata");
            }
            initialMetaData = buildInitialMetaData(rootWorkflowId, projections);
            startRunEvent = publishStartRunEvent(initialMetaData, message, runId);
            publishStartWorkflowEvent(initialMetaData, message, workflowResult);
            messageId = getMessageId(metaData);
            scac = getScac(projections, messageId);
            MDC.put(MDC_TAG.ID.getValue(), rootWorkflowId + ";" + scac);
            log.info("Published Start Event");
            stagedPortPairProcessor.process(scac, processDate);
            //deltaProcessor.process(scac, processDate);
            sendOsLoaderMessage(initialMetaData);
            result = true;
        } catch (Exception ex) {
            log.error("Failure due to exception: ", ex);
            exceptionEventHandler.handle(new ExceptionEvent(message, ex.getMessage()));
        } finally {
            if (metaData != null && startRunEvent != null) {
                publishCloseRunEvent(initialMetaData, message, startRunEvent, result, scac);
                log.info("Published Close Event");
            }
        }
    }

    private Message getMessage(List<Message> messages) {
        if (messages == null || messages.size() == 0) {
            throw new NullPointerException("List of messages from SQS " + oceanSchedulesLoaderConfig.getAwsConfig().getInQueueUrl() + " is null or empty");
        }
        Message message = messages.get(0);
        if (message == null) {
            throw new NullPointerException("First message from SQS " + oceanSchedulesLoaderConfig.getAwsConfig().getInQueueUrl() + " is null ");
        }
        return message;
    }

    private MetaData getMetaData(Message message) throws IOException {
        String body = message.getBody();
        if (Strings.isNullOrEmpty(body)) {
            throw new NullPointerException("Body content is null or missing. Could not process SQS message ID " + message.getMessageId());
        }
        return OBJECT_MAPPER.readValue(body, MetaData.class);
        //SNSNotification snsNotification = OBJECT_MAPPER.readValue(body, SNSNotification.class);
        //if (Strings.isNullOrEmpty(snsNotification.getMessage())) {
        //    throw new NullPointerException("No Metadata found in message. Could not process SQS message ID " + message.getMessageId());
        //}
        //return OBJECT_MAPPER.readValue(snsNotification.getMessage(), MetaData.class);
    }

    private String getMessageId(MetaData metaData) {
        String messageId = metaData.getMessageId();
        if (Strings.isNullOrEmpty(messageId)) {
            throw new NullPointerException("MessageId was not provided in projections.");
        }
        return messageId;
    }

    private String getScac(Map<String, String> projections, String messageId) {
        if (projections.containsKey(SCAC)) {
            String scac = projections.get(SCAC);
            if (Strings.isNullOrEmpty(scac)) {
                throw new IllegalArgumentException("SCAC code is missing from meta data for message " + messageId);
            }
            return scac;
        }
        throw new IllegalArgumentException("SCAC code is missing from meta data for message " + messageId);
    }

    private void sendOsLoaderMessage(MetaData stagingMetaData) throws IOException {
        String content = OBJECT_MAPPER.writeValueAsString(stagingMetaData);
        sqsClient.sendMessage(oceanSchedulesLoaderConfig.getAwsConfig().getOsLoaderQueueUrl(), content);
        log.info("Submitted message to OS Loader");
    }

    private Event publishStartRunEvent(final MetaData metaData, final Message message, final String runId) {
        return eventLogger.logStartRunEvent(
                metaData,
                runId,
                message.getBody(),
                oceanSchedulesLoaderConfig.getAwsConfig().getInQueueUrl(),
                oceanSchedulesLoaderConfig.getAwsConfig().getComponentName()
        );
    }

    private void publishCloseRunEvent(final MetaData metaData,
                                      final Message message,
                                      final Event startRunEvent,
                                      final boolean result,
                                      final String scac) {
        String status;
        if (result) {
            status = SUCCESS;
        } else {
            status = FAILURE;
        }
        final Map<String, String> tokens = new ImmutableMap.Builder<String, String>()
                .put("scac", scac)
                .put("osProcess", STAGING_AND_LOADER_PROCESS)
                .put("osComponent", STAGING)
                .put("osStagingStatus", status).build();
        eventLogger.logCloseRunEvent(
                metaData,
                startRunEvent,
                startRunEvent.getRunId(),
                message.getBody(),
                oceanSchedulesLoaderConfig.getAwsConfig().getComponentName(),
                result,
                tokens
        );
    }

    private void publishStartWorkflowEvent(final MetaData metaData, final Message message, final boolean result) {
        eventLogger.logStartWorkflowEvent(
                metaData,
                message.getBody(),
                oceanSchedulesLoaderConfig.getAwsConfig().getComponentName(),
                result
        );
    }

    private MetaData buildInitialMetaData(final String rootWorkflowId, final Map<String, String> projections) {
        return new MetaData(
                UUID.randomUUID().toString(),
                rootWorkflowId,
                rootWorkflowId,
                rootWorkflowId,
                null,
                null,
                null,
                projections
        );
    }

}
