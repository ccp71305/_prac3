package com.inttra.mercury.oceanschedules.process.loader.tasks;

import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableMap;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.EventLogger;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.model.Event;
import com.inttra.mercury.oceanschedules.process.common.listener.model.MetaData;
import com.inttra.mercury.oceanschedules.process.common.listener.model.Projection;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.loader.config.OceanSchedulesLoaderConfig;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.RejectedExecutionException;

/**
 * Main task manager for processing a carrier's inbound OS staging data
 */
@Slf4j
public class OceanScheduleLoaderTask {
    private final static ObjectMapper OBJECT_MAPPER = ObjectMapperUtil.getDefaultMapper();
    private final S3WorkspaceService s3WorkspaceService;
    private final OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig;
    private final TransshipmentAndUploadTask transshipmentAndUploadTask;
    private final EventLogger eventLogger;

    @Inject
    public OceanScheduleLoaderTask(S3WorkspaceService s3WorkspaceService,
                                   OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig,
                                   TransshipmentAndUploadTask transshipmentAndUploadTask,
                                   EventLogger eventLogger) {
        this.s3WorkspaceService = s3WorkspaceService;
        this.oceanSchedulesLoaderConfig = oceanSchedulesLoaderConfig;
        this.transshipmentAndUploadTask = transshipmentAndUploadTask;
        this.eventLogger = eventLogger;
    }

    public void process(List<Message> messages) {
        String messageId = null;
        String scac = null;
        String runId = null;
        Message message = null;
        MetaData metaData = null;
        Event startRunEvent = null;
        boolean result = false;
        try {
            message = getMessage(messages);
            metaData = getMetaData(message);
            runId = UUID.randomUUID().toString();
            startRunEvent = publishStartRunEvent(metaData, message, runId);
            messageId = getMessageId(metaData);
            scac = getScac(metaData, messageId);
            transshipmentAndUploadTask.process(scac);
            result = true;

        } catch (Exception ex) {
            log.error("Exception processing OS loader", ex);
            throw new RejectedExecutionException(ex);
        } finally {
            if (metaData != null && startRunEvent != null) {
                publishCloseRunEvent(metaData, message, startRunEvent, result);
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
            throw new NullPointerException("Meta data content is null or missing. Could not process SQS message ID " + message.getMessageId());
        }
        return OBJECT_MAPPER.readValue(message.getBody(), MetaData.class);
    }

    private String getMessageId(MetaData metaData) {
        String messageId = metaData.getMessageId();
        if (Strings.isNullOrEmpty(messageId)) {
            throw new NullPointerException("MessageId was not provided in projections.");
        }
        return messageId;
    }


    private String getScac(MetaData metaData, String messageId) {
        Projection projections = metaData.getProjections();
        if (projections == null) {
            throw new NullPointerException("Projetion containing a SCAC code is missing from meta data for message " + messageId);
        }
        String scac = projections.getScac();
        if (Strings.isNullOrEmpty(scac)) {
            throw new NullPointerException("Projetion containing a SCAC code is missing from meta data for message " + messageId);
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
                                      final boolean result) {
        final Map<String, String> tokens = ImmutableMap.<String, String>builder()
                .build();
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
}
