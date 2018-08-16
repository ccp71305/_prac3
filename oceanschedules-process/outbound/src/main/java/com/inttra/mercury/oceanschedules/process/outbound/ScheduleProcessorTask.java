package com.inttra.mercury.oceanschedules.process.outbound;

import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.listener.model.MetaData;
import com.inttra.mercury.oceanschedules.process.outbound.formatter.DataFormatter;
import com.inttra.mercury.oceanschedules.process.outbound.service.ExportService;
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

    @Inject
    public ScheduleProcessorTask(ExportService oceanSchedulesOutboundProcess) {
        this.exportService = oceanSchedulesOutboundProcess;
    }

    public void process(List<Message> messages) {
        for (Message message : messages) {
            try {
                MetaData metaData = OBJECT_MAPPER.readValue(message.getBody(), MetaData.class);
                Map<String, String> projections = extractProjections(metaData);
                String scac = extractScac(projections);
                Set<String> inttraCompanyIds = DataFormatter.extractCommaSeparatedValueFromMap(projections, INTTRA_COMPANY_ID);
                String processDate = extractProcessDate(projections);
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

    private String extractProcessDate(Map<String, String> projections) {
        String processDate = null;
        if (projections.containsKey(PROCESS_DATE)) {
            processDate = projections.get(PROCESS_DATE);
        }
        return processDate;
    }
}
