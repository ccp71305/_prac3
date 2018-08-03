package com.inttra.mercury.oceanschedules.process.outbound;

import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.outbound.config.OceanSchedulesOutboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.outbound.preference.model.ScheduleExportRequest;
import java.io.IOException;
import java.util.List;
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

    private final OceanSchedulesOutboundProcess oceanSchedulesOutboundProcess;
    private final OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration;


    @Inject
    public ScheduleProcessorTask(OceanSchedulesOutboundProcess oceanSchedulesOutboundProcess,
                                 OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration) {
        this.oceanSchedulesOutboundProcess = oceanSchedulesOutboundProcess;
        this.oceanSchedulesOutboundProcessorConfiguration = oceanSchedulesOutboundProcessorConfiguration;
    }

    public void process(List<Message> messages) {
        for (Message message : messages) {
            try {
                ScheduleExportRequest exportRequest = OBJECT_MAPPER.readValue(message.getBody(), ScheduleExportRequest.class);
                oceanSchedulesOutboundProcess.loadOsData("scac");
            } catch (IOException ex) {
                Logger.getLogger(ScheduleProcessorTask.class.getName()).log(Level.SEVERE, null, ex);
            }

        }
    }
}
