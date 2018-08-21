package com.inttra.mercury.oceanschedules.process.outbound;

import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.listener.model.MetaData;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.outbound.config.OceanSchedulesOutboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.outbound.formatter.DataFormatter;
import com.inttra.mercury.oceanschedules.process.outbound.service.ExportService;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

import lombok.extern.slf4j.Slf4j;

/**
 *
 */
@Slf4j
public class ScheduleProcessorTask {

    protected final static ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);

    private final ExportService exportService;
    private final static String SCAC = "scac";
    private final static String PROCESS_DATE = "processDate";
    private final static String INTTRA_COMPANY_ID = "inttraCompanyIds";
    private final S3WorkspaceService s3WorkspaceService;
    private final OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration;
    private final static String BACK_SLASH = "/";

    @Inject
    public ScheduleProcessorTask(ExportService oceanSchedulesOutboundProcess,
                                 S3WorkspaceService s3WorkspaceService,
                                 OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration) {
        this.exportService = oceanSchedulesOutboundProcess;
        this.s3WorkspaceService = s3WorkspaceService;
        this.oceanSchedulesOutboundProcessorConfiguration = oceanSchedulesOutboundProcessorConfiguration;
    }

    public void process(List<Message> messages) {
        for (Message message : messages) {
            try {
                MetaData metaData = OBJECT_MAPPER.readValue(message.getBody(), MetaData.class);
                Map<String, String> projections = extractProjections(metaData);
                String scac = extractScac(projections);
                Set<String> inttraCompanyIds = DataFormatter.extractCommaSeparatedValueFromMap(projections, INTTRA_COMPANY_ID);
                String processDate = extractProcessDate(projections, scac);
                exportService.exportCarrierScheduleData(scac, inttraCompanyIds, processDate);
            } catch (Exception ex) {
                Logger.getLogger(ScheduleProcessorTask.class.getName()).log(Level.SEVERE, null, ex);
            }

        }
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
                log.info("No Subfolder found in location");
                return null;
            }
            Collections.sort(subFolders);
            String latestSubFolder = subFolders.get(subFolders.size() - 1);
            String[] subFolderSplit = latestSubFolder.split(BACK_SLASH);
            processDate = subFolderSplit[subFolderSplit.length - 1];
        }
        return processDate;
    }
}
