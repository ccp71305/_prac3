package com.inttra.mercury.oceanschedules.process.outbound;

import com.inttra.mercury.oceanschedules.process.outbound.service.ExportService;
import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.listener.model.MetaData;
import java.util.List;
import java.util.Map;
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

    private final ExportService oceanSchedulesOutboundProcess;

    @Inject
    public ScheduleProcessorTask(ExportService oceanSchedulesOutboundProcess) {
        this.oceanSchedulesOutboundProcess = oceanSchedulesOutboundProcess;
    }

    public void process(List<Message> messages) {
        for (Message message : messages) {
            try {
                MetaData metaData = OBJECT_MAPPER.readValue(message.getBody(), MetaData.class);
                Map<String, String> projections = extractProjections(metaData);
                String scac = extractScac(projections);
                List<String> inttraCompanyIds = extractInttraCompanyIds(projections);
                String processDate = extractProcessDate(projections);
                oceanSchedulesOutboundProcess.exportCarrierScheduleData(scac, inttraCompanyIds, processDate);
            } catch (Exception ex) {
                Logger.getLogger(ScheduleProcessorTask.class.getName()).log(Level.SEVERE, null, ex);
            }

        }
    }

    private List<String> extractInttraCompanyIds(Map<String, String> projections) {
        List<String> inttraCompanyIds = null;
        if (projections.containsKey("inttraCompanyIds")) {
            String commaSeparatedInttraCompanyIds = projections.get("inttraCompanyIds");
            if (!Strings.isNullOrEmpty(commaSeparatedInttraCompanyIds)) {
                inttraCompanyIds = Lists.newArrayList(commaSeparatedInttraCompanyIds.split(","));
            }
        }
        return inttraCompanyIds;
    }

    private String extractScac(Map<String, String> projections) {
        String scac = null;
        if (projections.containsKey("scac")) {
            scac = projections.get("scac");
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

    private String extractProcessDate(Map<String, String> projections) {
        String processDate = null;
        if(projections.containsKey("processDate")) {
            processDate = projections.get("processDate");
        }
        return processDate;
    }
}
