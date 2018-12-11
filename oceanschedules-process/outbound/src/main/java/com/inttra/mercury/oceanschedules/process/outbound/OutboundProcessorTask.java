package com.inttra.mercury.oceanschedules.process.outbound;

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
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.common.listener.model.SNSNotification;
import com.inttra.mercury.oceanschedules.process.outbound.config.OceanSchedulesOutboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.outbound.formatter.DataFormatter;
import com.inttra.mercury.oceanschedules.process.outbound.service.ExportService;

import java.io.IOException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;

/**
 * Process Outbound requests from Outbound SQS
 */
@Slf4j
public class OutboundProcessorTask {

    protected final static ObjectMapper OBJECT_MAPPER = ObjectMapperUtil.getDefaultMapper();

    private final ExportService exportService;
    private final static String SCAC = "scac";
    private final static String PROCESS_DATE = "processDate";
    private final static String INTTRA_COMPANY_ID = "inttraCompanyIds";
    private final S3WorkspaceService s3WorkspaceService;
    private final OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration;
    private final static String BACK_SLASH = "/";
    private final ExceptionEventHandler exceptionEventHandler;
    private final EventLogger eventLogger;
    private final static String OUTBOUND_COMPONENT = "Os-Outbound";
    private final static String SUCCESS = "success";
    private final static String FAILURE = "failure";
    private final static String OUTBOUND = "Outbound";
    private final InformationLogger informationLogger;

    @Inject
    public OutboundProcessorTask(ExportService oceanSchedulesOutboundProcess,
                                 S3WorkspaceService s3WorkspaceService,
                                 OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration,
                                 ExceptionEventHandler exceptionEventHandler,
                                 EventLogger eventLogger,
                                 InformationLogger informationLogger) {
        this.exportService = oceanSchedulesOutboundProcess;
        this.s3WorkspaceService = s3WorkspaceService;
        this.oceanSchedulesOutboundProcessorConfiguration = oceanSchedulesOutboundProcessorConfiguration;
        this.exceptionEventHandler = exceptionEventHandler;
        this.eventLogger = eventLogger;
        this.informationLogger = informationLogger;
    }

    /**
     * Generates an outbound list of schedules per carrier, for all customers
     * subscribed to OS outbound.
     * SQS Message contains a required SCAC code identifying a carrier
     * Optional fields are:<br>
     * <LI>1. A list of customers containing one or more INTTRA Company IDs (or Network Participant ID)
     * <LI>2. A processing date identifying a specific date to use
     * <BR>Default behavior is to generate output files for all customers, for the most recent carrier data
     *
     * @param messages - List of SQS Messages, each containing an individual carrier
     */
    public void process(List<Message> messages) {
        for (Message message : messages) {
            String scac = null;
            String runId = null;
            MetaData metaData = null;
            Event startRunEvent = null;
            boolean result = false;
            try {
                metaData = getMetaData(message);
                MDC.put(MDC_TAG.ID.getValue(), metaData.getRootWorkflowId());
                informationLogger.addInfoLog(String.format("Processing message: %s", message));
                Map<String, String> projections = extractProjections(metaData);
                scac = extractScac(projections);
                MDC.put(MDC_TAG.ID.getValue(), metaData.getRootWorkflowId() + ";" + scac);
                Set<String> inttraCompanyIds = DataFormatter.extractCommaSeparatedValueFromMap(projections, INTTRA_COMPANY_ID);
                String processDate = extractProcessDate(projections, scac);
                runId = UUID.randomUUID().toString();
                startRunEvent = publishStartRunEvent(metaData, message, runId);
                informationLogger.addInfoLog(String.format("Published Start Event with RunID: %s", runId));
                boolean deltaExists = checkDeltaExists(scac);
                exportService.exportCarrierScheduleData(scac, inttraCompanyIds, processDate, deltaExists);
                result = true;
            } catch (Exception ex) {
                informationLogger.addErrorLog(String.format("Failure due to %s", ex));
                exceptionEventHandler.handle(new ExceptionEvent(message, ex.getMessage()));
            } finally {
                if (metaData != null && startRunEvent != null) {
                    informationLogger.addInfoLog(String.format("Published Close Event with RunID: %s", runId));
                    String bucket = oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3OutputBucket();
                    String folder = oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3LogPath() +
                                    BACK_SLASH +
                                    scac +
                                    BACK_SLASH +
                                    ZonedDateTime.now(ZoneId.of("UTC")).toLocalDate().toString();
                    String key = informationLogger.saveToS3(bucket, folder, true);
                    log.info("Log file written - " + key);
                    publishCloseRunEvent(metaData, message, startRunEvent, result, scac, key);
                }
            }
        }
    }

    private MetaData getMetaData(Message message) throws IOException {
        if (Strings.isNullOrEmpty(message.getBody())) {
            throw new IllegalArgumentException("No Message Body found");
        }
        SNSNotification snsNotification = OBJECT_MAPPER.readValue(message.getBody(), SNSNotification.class);
        if (Strings.isNullOrEmpty(snsNotification.getMessage())) {
            throw new IllegalArgumentException("No Metadata found in message");
        }
        return OBJECT_MAPPER.readValue(snsNotification.getMessage(), MetaData.class);
    }

    private String extractScac(Map<String, String> projections) {
        String scac = null;
        if (projections.containsKey(SCAC)) {
            scac = projections.get(SCAC);
        }
        return scac;
    }

    private Map<String, String> extractProjections(MetaData metaData) {
        if (metaData == null) {
            throw new IllegalArgumentException("No MetaData found");
        }
        Map<String, String> projections = metaData.getProjections();
        if (projections == null) {
            throw new IllegalArgumentException("No Projections found in Metadata");
        }
        return projections;
    }

    private String extractProcessDate(Map<String, String> projections, String scac) {
        String processDate = null;
        if (projections.containsKey(PROCESS_DATE)) {
            processDate = projections.get(PROCESS_DATE);
        } else {
            String bucket = oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3Bucket();
            String folder = oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3InputPath() + BACK_SLASH + scac;
            List<String> subFolders = s3WorkspaceService.listSubFolders(bucket, folder);
            if (subFolders == null || subFolders.size() < 1) {
                informationLogger.addInfoLog("No Subfolder found in location");
                return null;
            }
            processDate = getLatestProcessDate(subFolders);
        }
        return processDate;
    }

    private boolean checkDeltaExists(String scac) {
        String processDate = ZonedDateTime.now(ZoneId.of("UTC")).toLocalDate().toString();
        String bucket = oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3Bucket();
        String folder = oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3DeltaPath() + BACK_SLASH + scac;
        List<String> subFolders = s3WorkspaceService.listSubFolders(bucket, folder);
        if (subFolders == null || subFolders.size() < 1) {
            informationLogger.addInfoLog("No Delta found in location");
            return false;
        }
        String processDeltaDate = getLatestProcessDate(subFolders);
        if (!processDeltaDate.equalsIgnoreCase(processDate)) {
            return false;
        }
        return true;
    }

    private String getLatestProcessDate(List<String> subFolders) {
        Collections.sort(subFolders);
        String latestSubFolder = subFolders.get(subFolders.size() - 1);
        String[] subFolderSplit = latestSubFolder.split(BACK_SLASH);
        String processDate = subFolderSplit[subFolderSplit.length - 1];
        return processDate;
    }

    private Event publishStartRunEvent(final MetaData metaData, final Message message, final String runId) {
        return eventLogger.logStartRunEvent(
                metaData,
                runId,
                message.getBody(),
                oceanSchedulesOutboundProcessorConfiguration.getInQueueUrl(),
                OUTBOUND_COMPONENT
        );
    }

    private void publishCloseRunEvent(final MetaData metaData,
                                      final Message message,
                                      final Event startRunEvent,
                                      final boolean result,
                                      final String scac,
                                      final String key) {
        String status;
        if (result) {
            status = SUCCESS;
        } else {
            status = FAILURE;
        }
        final Map<String, String> tokens = new ImmutableMap.Builder<String, String>()
                .put("scac", scac)
                .put("osComponent", OUTBOUND)
                .put("osOutboundStatus", status)
                .put("osOutboundLogPath", key).build();
        eventLogger.logCloseRunEvent(
                metaData,
                startRunEvent,
                startRunEvent.getRunId(),
                message.getBody(),
                OUTBOUND_COMPONENT,
                result,
                tokens
        );
    }
}
