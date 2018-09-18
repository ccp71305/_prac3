package com.inttra.mercury.oceanschedules.process.loader.tasks;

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
import com.inttra.mercury.oceanschedules.process.common.eventhandler.model.Event;
import com.inttra.mercury.oceanschedules.process.common.listener.model.MetaData;
import com.inttra.mercury.oceanschedules.process.common.listener.model.SNSNotification;
import com.inttra.mercury.oceanschedules.process.loader.config.OceanSchedulesLoaderConfig;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;

/**
 * Main task manager for processing a carrier's inbound OS staging data
 */
@Slf4j
public class OceanScheduleLoaderTask {

    private final static ObjectMapper OBJECT_MAPPER = ObjectMapperUtil.getDefaultMapper();
    private final OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig;
    private final TransshipmentAndUploadTask transshipmentAndUploadTask;
    private final ExceptionEventHandler exceptionEventHandler;
    private final EventLogger eventLogger;
    private final static String SUCCESS = "success";
    private final static String FAILURE = "failure";
    private final static String SCAC = "scac";
    private final static String LOADER = "loader";
    private final static String STAGING_AND_LOADER_PROCESS = "stagingAndLoaderProcess";
    private final static String CONTEXT_CODE = "contextCode";
    private final static String PUBLISH_SCHEDULE = "publishSchedule";

    @Inject
    public OceanScheduleLoaderTask(OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig,
                                   TransshipmentAndUploadTask transshipmentAndUploadTask,
                                   ExceptionEventHandler exceptionEventHandler,
                                   EventLogger eventLogger) {
        this.oceanSchedulesLoaderConfig = oceanSchedulesLoaderConfig;
        this.transshipmentAndUploadTask = transshipmentAndUploadTask;
        this.eventLogger = eventLogger;
        this.exceptionEventHandler = exceptionEventHandler;
    }

    public void process(List<Message> messages) {
        if (messages != null && !messages.isEmpty()) {
            for (Message sqsMessage : messages) {
                log.debug("Processing SQS message: {}", sqsMessage);
                String messageId;
                String scac = null;
                String runId = null;
                MetaData metaData = null;
                Event startRunEvent = null;
                boolean result = false;
                Map<String, String> projections;
                try {
                    metaData = getMetaData(sqsMessage);
                    String rootWorkflowId = getRootWorkflowId(metaData);
                    MDC.put(MDC_TAG.ID.getValue(), rootWorkflowId);

                    projections = getProjections(metaData);
                    messageId = getMessageId(metaData);
                    scac = getScac(projections, messageId);
                    MDC.put(MDC_TAG.ID.getValue(), rootWorkflowId + ";" + scac);

                    runId = UUID.randomUUID().toString();
                    startRunEvent = publishStartRunEvent(metaData, sqsMessage, runId);
                    log.info(String.format("Published Start Event with RunID: %s", runId));
                    transshipmentAndUploadTask.process(scac);
                    result = true;

                } catch (Exception ex) {
                    log.error("Failure due to exception: ", ex);
                    exceptionEventHandler.handle(new ExceptionEvent(sqsMessage, ex.getMessage()));
                } finally {
                    if (metaData != null && startRunEvent != null) {
                        publishCloseRunEvent(metaData, sqsMessage, startRunEvent, result, scac);
                        log.info(String.format("Published Close Event with RunID: %s", runId));
                    }
                }
            }
        }
    }

    private MetaData getMetaData(Message sqsMessage) throws IOException {
        String body = sqsMessage.getBody();
        if (Strings.isNullOrEmpty(body)) {
            throw new NullPointerException(String.format("Body content is null or missing from SQS Message. Could not process SQS message ID %s" , sqsMessage.getMessageId()));
        }
        SNSNotification snsNotification = OBJECT_MAPPER.readValue(body, SNSNotification.class);
        if (Strings.isNullOrEmpty(snsNotification.getMessage())) {
            throw new NullPointerException(String.format("No Metadata found in SNS message. Could not process SQS message ID %s" , sqsMessage.getMessageId()));
        }
        return OBJECT_MAPPER.readValue(snsNotification.getMessage(), MetaData.class);
    }

    private String getMessageId(MetaData metaData) {
        String messageId = metaData.getMessageId();
        if (Strings.isNullOrEmpty(messageId)) {
            throw new NullPointerException("MessageId was not provided in MetaData.");
        }
        return messageId;
    }

    private String getScac(Map<String, String> projections, String messageId) {
        String scac = projections.get(SCAC);
        if (Strings.isNullOrEmpty(scac)) {
            throw new IllegalArgumentException("SCAC code is missing from meta data for message " + messageId);
        }
        return scac;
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
                .put("osComponent", LOADER)
                .put("osLoaderStatus", status).build();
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

    private String getRootWorkflowId(MetaData metaData) {
        String rootWorkFlowId = metaData.getRootWorkflowId();
        if (Strings.isNullOrEmpty(rootWorkFlowId)) {
            throw new NullPointerException("Root Work Flow Id was not provided");
        }
        return rootWorkFlowId;
    }

    private Map<String, String>  getProjections(MetaData metaData) {
        Map<String, String> projections = metaData.getProjections();
        if (projections == null) {
            throw new IllegalArgumentException("No Projections found in Metadata");
        }
        if (!projections.containsKey(CONTEXT_CODE)) {
            projections.put(CONTEXT_CODE, PUBLISH_SCHEDULE);
        }
        return projections;
    }

}
