package com.inttra.mercury.oceanschedules.process.loader.tasks;

import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableMap;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.exception.ExceptionEvent;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.exception.ExceptionEventHandler;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.EventLogger;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.model.Event;
import com.inttra.mercury.oceanschedules.process.common.listener.model.MetaData;
import com.inttra.mercury.oceanschedules.process.common.listener.model.Projection;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.loader.config.OceanSchedulesLoaderConfig;
import java.io.IOException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.inttra.mercury.oceanschedules.process.loader.config.S3Config;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.exception.ExceptionUtils;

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
    private final InformationLogger informationLogger;
    private final static String SUCCESS = "success";
    private final static String FAILURE = "failure";

    @Inject
    public OceanScheduleLoaderTask(OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig,
            TransshipmentAndUploadTask transshipmentAndUploadTask,
            ExceptionEventHandler exceptionEventHandler,
            EventLogger eventLogger,
            InformationLogger informationLogger) {
        this.oceanSchedulesLoaderConfig = oceanSchedulesLoaderConfig;
        this.transshipmentAndUploadTask = transshipmentAndUploadTask;
        this.eventLogger = eventLogger;
        this.informationLogger = informationLogger;
        this.exceptionEventHandler = exceptionEventHandler;
    }

    public void process(List<Message> messages) {
        if (messages != null && !messages.isEmpty()) {
            messages.forEach((message) -> {
                String messageId;
                String scac;
                String runId = null;
                MetaData metaData = null;
                Event startRunEvent = null;
                boolean result = false;
                String processDate = ZonedDateTime.now(ZoneId.of("UTC")).format(ObjectMapperUtil.UTC_DATE_FORMATTER);
                try {
                    metaData = getMetaData(message);
                    informationLogger.addInfoLog(String.format("Message received: %s", OBJECT_MAPPER.writeValueAsString(metaData)));
                    runId = UUID.randomUUID().toString();
                    startRunEvent = publishStartRunEvent(metaData, message, runId);
                    informationLogger.addInfoLog(String.format("Start Event - Loader Published with RunID: %s", runId));
                    messageId = getMessageId(metaData);
                    scac = getScac(metaData, messageId);
                    informationLogger.addInfoLog(String.format("Processing scac: %s", scac));
                    transshipmentAndUploadTask.process(scac);
                    result = true;

                } catch (Exception ex) {
                    informationLogger.addErrorLog(String.format("Exception processing OS loader due to exception: %s", ExceptionUtils.getStackTrace(ex)));
                    exceptionEventHandler.handle(new ExceptionEvent(message, ex.getMessage()));
                } finally {
                    if (metaData != null && startRunEvent != null) {
                        informationLogger.addInfoLog(String.format("Close Event - Loader Published with RunID: %s", runId));
                        S3Config s3Config = oceanSchedulesLoaderConfig.getS3Config();
                        String logPath = getLogPath(metaData, processDate, s3Config.getS3LogPath());
                        String key = informationLogger.saveToS3(s3Config.getS3WorkspaceBucket(), logPath, true);
                        publishCloseRunEvent(metaData, message, startRunEvent, result, key);
                    }
                }
            });
        }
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
            final boolean result,
            final String key) {
        String status;
        if (result) {
            status = SUCCESS;
        } else {
            status = FAILURE;
        }
        final Map<String, String> tokens = new ImmutableMap.Builder<String, String>().put("processResultS3Location", key).put("osLoaderStatus", status).build();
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

    private String getLogPath(MetaData metaData, String processDate, String logPath){
        Projection projection = metaData.getProjections();
        if (!Strings.isNullOrEmpty(processDate)) {
            logPath = logPath + S3WorkspaceService.S3_PATH_DELIMITER + processDate;
        }
        if (projection == null || Strings.isNullOrEmpty(projection.getScac())) {
            return logPath;
        }
        return logPath + S3WorkspaceService.S3_PATH_DELIMITER + projection.getScac();
    }
}
