package com.inttra.mercury.oceanschedules.process.inbound.tasks;

import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableMap;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.exception.ExceptionEvent;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.exception.ExceptionEventHandler;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.EventLogger;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.model.Event;
import com.inttra.mercury.oceanschedules.process.common.listener.model.MetaData;
import com.inttra.mercury.oceanschedules.process.common.networkservices.format.FormatServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.format.model.Format;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.inbound.config.OceanSchedulesInboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.inbound.mappers.InboundScheduleGenerator;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.common.model.PortPairSchedule;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.exception.ExceptionUtils;

import java.io.IOException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;


/**
 * Processes the message, gets the file from S3 and maps it to Canonical Schedule Object POJO
 */
@Singleton
@Slf4j
public class ScheduleProcessorTask {

    protected final static ObjectMapper OBJECT_MAPPER = ObjectMapperUtil.getDefaultMapper();
    private final OceanSchedulesInboundProcessorConfiguration config;
    private final InboundScheduleGenerator inboundScheduleGenerator;
    private final PortPairGenerator portPairGenerator;
    private final FormatServiceImpl formatServiceImpl;
    private final ExceptionEventHandler exceptionEventHandler;
    private final EventLogger eventLogger;
    private final S3WorkspaceService s3WorkspaceService;
    private final InformationLogger informationLogger;
    private final static String SUCCESS = "success";
    private final static String FAILURE = "failure";
    private final static String FORMAT_ID = "formatId";
    private final static String EDI_ID = "ediId";
    private final static String CANONICAL_JSON = "canonicalJson";
    private final static String INBOUND = "inbound";
    private final static String INBOUND_PROCESS = "inboundProcess";

    @Inject
    public ScheduleProcessorTask(ExceptionEventHandler exceptionEventHandler,
                                 S3WorkspaceService s3WorkspaceService,
                                 InboundScheduleGenerator inboundScheduleGenerator,
                                 PortPairGenerator portPairGenerator,
                                 FormatServiceImpl formatServiceImpl,
                                 EventLogger eventLogger,
                                 OceanSchedulesInboundProcessorConfiguration config,
                                 InformationLogger informationLogger) {
        this.exceptionEventHandler = exceptionEventHandler;
        this.s3WorkspaceService = s3WorkspaceService;
        this.inboundScheduleGenerator = inboundScheduleGenerator;
        this.portPairGenerator = portPairGenerator;
        this.formatServiceImpl = formatServiceImpl;
        this.eventLogger = eventLogger;
        this.config = config;
        this.informationLogger = informationLogger;
    }

    /**
     * Converts inbound Ocean Schedules data into Port-Pairs
     * SQS Message contains a pointer to a JSON file
     * JSON File contains an Ocean Schedule Structure mapped
     * from Carrier source file (EDIFACT, ANSI, etc.)
     *
     * @param messages - List of SQS Messages, each pointing to a single file.
     */
    public void process(List<Message> messages) {
        if (!messages.isEmpty()) {
            log.debug("Processing {} messages", messages.size());
            for (Message message : messages) {
                log.debug("Processing message ID : {}", message.getMessageId());
                MetaData metaData = null;
                String runId = null;
                Event startRunEvent = null;
                String bucketName = null;
                String fileName = null;
                String envelopeCode = null;
                boolean result = false;

                String processDate = ZonedDateTime.now(ZoneId.of("UTC")).format(ObjectMapperUtil.UTC_DATE_FORMATTER);
                Map<String, String> projections = new HashMap<>();

                try {
                    metaData = getMetaData(message);
                    informationLogger.addInfoLog(String.format("Message received: %s", OBJECT_MAPPER.writeValueAsString(metaData)));
                    runId = UUID.randomUUID().toString();
                    startRunEvent = publishStartRunEvent(metaData, message, runId);
                    informationLogger.addInfoLog(String.format("Start Event - Inbound Published with RunID: %s", runId));
                    bucketName = metaData.getBucket();
                    if (metaData.getProjections() != null) {
                        projections = metaData.getProjections();
                    } else {
                        informationLogger.addErrorLog("No Projections found in Metadata");
                        throw new IllegalArgumentException("No Projections found in Metadata");
                    }
                    if (metaData.getExitStatus().equalsIgnoreCase(FAILURE)) {
                        if (projections.containsKey(CANONICAL_JSON)) {
                            fileName = projections.get(CANONICAL_JSON);
                        } else {
                            informationLogger.addErrorLog("Cannot Find file to process");
                            throw new IllegalArgumentException("Cannot Find file to process");
                        }
                    } else {
                        fileName = metaData.getFileName();
                    }
                    if (projections.containsKey(FORMAT_ID)) {
                        envelopeCode = getEnvelopeCode(projections.get(FORMAT_ID));
                    }
                    informationLogger.addInfoLog(String.format("Processing file: %s", fileName));
                    String responseString = s3WorkspaceService.getContent(bucketName, fileName);
                    List<CanonicalSchedule> canonicalSchedules = inboundScheduleGenerator.getCanonicalObject(responseString, envelopeCode);
                    portPairGenerator.createPortPairs(canonicalSchedules);
                    informationLogger.addInfoLog(String.format("Successfully processed file: %s", fileName));
                    result = true;
                } catch (Exception ex) {
                    informationLogger.addErrorLog(String.format("Failed processed file:%s, due to error \n%s", fileName, ExceptionUtils.getStackTrace(ex)));
                    exceptionEventHandler.handle(new ExceptionEvent(message, ex.getMessage()));
                } finally {
                    if (metaData != null && startRunEvent != null) {
                        informationLogger.addInfoLog(String.format("Close Event - Inbound Published with RunID: %s", runId));
                        String logPath = getLogPath(projections, processDate, config.getS3LogPath());
                        String key = informationLogger.saveToS3(config.getS3WorkspaceBucket(), logPath, true);
                        publishCloseRunEvent(metaData, startRunEvent, result, key);
                    }
                }
            }
        }
    }

    private MetaData getMetaData(Message message) throws IOException, NullPointerException {
        if (Strings.isNullOrEmpty(message.getBody())) {
            throw new NullPointerException("Message Body is null or has no content");
        }
        return OBJECT_MAPPER.readValue(message.getBody(), MetaData.class);
    }

    private String getEnvelopeCode(String formatId) {
        log.debug("formatId = {}", formatId);
        String envelopeCode = null;
        try {
            Optional<Format> formatOptional = formatServiceImpl.findFormat(formatId);
            if (formatOptional.isPresent()) {
                envelopeCode = formatOptional.get().getEnvelopeCode();
            }
        } catch (Exception e) {
            informationLogger.addErrorLog(String.format("Could not resolve format ID %s to envelopeCode", formatId));
            throw e;
        }
        return envelopeCode;
    }

    private Event publishStartRunEvent(final MetaData metaData, final Message message, final String runId) {
        return eventLogger.logStartRunEvent(
                metaData,
                runId,
                message.getBody(),
                config.getAwsConfig().getInQueueUrl(),
                config.getAwsConfig().getComponentName()
        );
    }

    private void publishCloseRunEvent(final MetaData metaData,
                                      final Event startRunEvent,
                                      final Boolean result, String key) {

        String status;
        if (result) {
            status = SUCCESS;
        } else {
            status = FAILURE;
        }
        final Map<String, String> tokens = new ImmutableMap.Builder<String, String>()
                .put("osProcess", INBOUND_PROCESS)
                .put("osComponent", INBOUND)
                .put("processResultS3Location", key)
                .put("osInboundStatus", status).build();
        eventLogger.logCloseRunEvent(
                metaData,
                startRunEvent,
                startRunEvent.getRunId(),
                ObjectMapperUtil.toJsonString(metaData),
                config.getAwsConfig().getComponentName(),
                result,
                tokens
        );
    }

    private String getLogPath(Map<String, String> projections, String processDate, String logPath) {
        if (!Strings.isNullOrEmpty(processDate)) {
            logPath = logPath + S3WorkspaceService.S3_PATH_DELIMITER + processDate;
        }
        if (projections.containsKey(EDI_ID)) {
            if (Strings.isNullOrEmpty(projections.get(EDI_ID))) {
                return logPath;
            } else {
                return logPath + S3WorkspaceService.S3_PATH_DELIMITER + projections.get(EDI_ID);
            }
        }
        return logPath;
    }
}
