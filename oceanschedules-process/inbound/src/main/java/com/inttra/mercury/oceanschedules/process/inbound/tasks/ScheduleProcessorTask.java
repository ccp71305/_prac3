package com.inttra.mercury.oceanschedules.process.inbound.tasks;

import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableMap;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.log.MDC_TAG;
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
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.MDC;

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
    private final static String PICKUP_FILENAME = "pickupFileName";
    private final static String INTERCHANGE_ID = "interchangeControlReferenceNumber";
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
        for (Message message : messages) {
            MetaData metaData = null;
            String runId;
            String bucketName;
            String ediId = null;
            String interchangeId;
            Event startRunEvent = null;
            boolean result = false;
            String processDate = ZonedDateTime.now(ZoneId.of("UTC")).format(ObjectMapperUtil.UTC_DATE_FORMATTER);
            String processDateTime = ZonedDateTime.now(ZoneId.of("UTC")).format(ObjectMapperUtil.UTC_DATE_TIME_FORMATTER).replaceAll("[ \\-:\\.]","");
            try {
                metaData = getMetaData(message);
                String rootWorkflowId = getRootWorkflowId(metaData);
                MDC.put(MDC_TAG.ID.getValue(), rootWorkflowId);
                log.info("Processing message: {}", ObjectMapperUtil.removeLineBreaks(message.toString()));

                runId = UUID.randomUUID().toString();
                startRunEvent = publishStartRunEvent(metaData, message, runId);

                Map<String, String> projections = getProjections(metaData);
                bucketName = getBucketName(metaData);
                ediId = getEdiId(projections);
                interchangeId = getInterchangeId(projections);
                String envelopeCode = getEnvelopeCode(projections);
                String fileName = getFileName(metaData, projections);
                String pickupFilename = getPickupFilename(projections);
                informationLogger.startReport(pickupFilename.replaceAll("\\.", "_").concat("_").concat(processDateTime).concat(".rpt"));

                String s3Content = getS3FileContent(bucketName, fileName);
                List<CanonicalSchedule> canonicalSchedules = inboundScheduleGenerator.getValidCanonicalSchedules(processDate, s3Content, envelopeCode, interchangeId);
                portPairGenerator.createAndSavePortPairs(processDate, canonicalSchedules);
                log.info("SUCCESSFULLY PROCESSED MESSAGE");
                result = true;
            } catch (Exception ex) {
                log.error("FAILED TO PROCESS MESSAGE due to exception: {}", ObjectMapperUtil.removeLineBreaks(ex));
                exceptionEventHandler.handle(new ExceptionEvent(message, ex.getMessage()));
            } finally {
                String s3LogFile = closeReportAndGetS3LogFilename(ediId, processDate);
                if (metaData != null && startRunEvent != null) {
                    publishCloseRunEvent(metaData, startRunEvent, result, s3LogFile);
                }
                MDC.put(MDC_TAG.ID.getValue(), "");
            }
        }
    }

    private MetaData getMetaData(Message message) throws IOException, NullPointerException {
        if (Strings.isNullOrEmpty(message.getBody())) {
            throw new NullPointerException("Message Body is null or has no content");
        }
        return OBJECT_MAPPER.readValue(message.getBody(), MetaData.class);
    }

    private String getEnvelopeCode(Map<String, String> projections) {
        String formatId = projections.getOrDefault(FORMAT_ID, null);
        if (Strings.isNullOrEmpty(formatId)) {
            throw new NullPointerException("Format ID not found in Projections");
        }
        log.debug("formatId = {}", formatId);
        Optional<Format> formatOptional = formatServiceImpl.findFormat(formatId);
        String envelopeCode = null;
        if (formatOptional.isPresent()) {
            envelopeCode = formatOptional.get().getEnvelopeCode();
        }
        if (Strings.isNullOrEmpty(envelopeCode)) {
            throw new NullPointerException(String.format("Could nto find envelope code from Format ID %s", formatId));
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
                                      final Boolean result,
                                      String s3LogFile) {

        String status;
        if (result) {
            status = SUCCESS;
        } else {
            status = FAILURE;
        }
        final Map<String, String> tokens = new ImmutableMap.Builder<String, String>()
                .put("osProcess", INBOUND_PROCESS)
                .put("osComponent", INBOUND)
                .put("processResultS3Location", s3LogFile)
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
        if (projections.containsKey(EDI_ID) && !Strings.isNullOrEmpty(projections.get(EDI_ID))) {
            return logPath + S3WorkspaceService.S3_PATH_DELIMITER + projections.get(EDI_ID);
        }
        return logPath;
    }

    private String getRootWorkflowId(MetaData metaData) {
        String rootWorkFlowId = metaData.getRootWorkflowId();
        if (Strings.isNullOrEmpty(rootWorkFlowId)) {
            throw new NullPointerException("Root Work Flow Id was not found in Metadata");
        }
        return rootWorkFlowId;
    }

    private Map<String, String> getProjections(MetaData metaData) {
        Map<String, String> projections = metaData.getProjections();
        if (projections == null || projections.isEmpty()) {
            throw new NullPointerException("No Projections found in Metadata");
        }
        return projections;
    }

    private String getBucketName(MetaData metaData) {
        String bucket = metaData.getBucket();
        if (Strings.isNullOrEmpty(bucket)) {
            throw new NullPointerException("Bucket not found in Metadata");
        }
        return bucket;
    }

    private String getFileName(MetaData metaData, Map<String, String> projections) {
        String fileName;
        if (metaData.getExitStatus().equalsIgnoreCase(FAILURE)) {
            fileName = projections.getOrDefault(CANONICAL_JSON, null);
        } else {
            fileName = metaData.getFileName();
        }
        if (Strings.isNullOrEmpty(fileName)) {
            throw new NullPointerException("Filename not found in Metadata");
        }
        return fileName;
    }

    private String getS3FileContent(String bucket, String filename) {
        String content = s3WorkspaceService.getContent(bucket, filename);
        if (Strings.isNullOrEmpty(content)) {
            throw new NullPointerException(String.format("S3 file %s/%s has no content", bucket, filename));
        }
        return content;
    }

    private String getPickupFilename(Map<String, String> projections) {
        String fileName = projections.getOrDefault(PICKUP_FILENAME, null);
        if (Strings.isNullOrEmpty(fileName)) {
            throw new NullPointerException("Could not find FTP file name or it is empty");
        }
        return fileName;
    }

    private String getEdiId(Map<String, String> projections) {
        String ediId = projections.getOrDefault(EDI_ID, null);
        if (Strings.isNullOrEmpty(ediId)) {
            throw new NullPointerException("Could not find EDI ID or it is empty");
        }
        return ediId;
    }

    private String getInterchangeId(Map<String, String> projections) {
        String interchangeId = projections.getOrDefault(INTERCHANGE_ID, null);
        if (Strings.isNullOrEmpty(interchangeId)) {
            throw new NullPointerException("Could not find Interchange ID or it is empty");
        }
        return interchangeId;
    }

    private String closeReportAndGetS3LogFilename(String ediId, String processDate) {
        String s3Bucket = config.getS3WorkspaceBucket();
        String s3LogFolder = config.getS3LogPath() + S3WorkspaceService.S3_PATH_DELIMITER +
                             processDate + S3WorkspaceService.S3_PATH_DELIMITER + ediId;
        String s3LogFile;
        try {
            s3LogFile = informationLogger.closeReportAndSaveToS3(s3Bucket, s3LogFolder);
        } catch (IOException e) {
            log.warn("Failure while closing error report: ", ObjectMapperUtil.removeLineBreaks(e));
            s3LogFile = "ERROR - REPORT FILE NOT AVAILABLE";
        }
        return s3LogFile;
    }
}
