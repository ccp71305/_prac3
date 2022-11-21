package com.inttra.mercury.oceanschedules.collector.service;

import com.amazonaws.services.sqs.model.Message;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.collector.client.external.OceanSchedulesMapper;
import com.inttra.mercury.oceanschedules.collector.config.OceanSchedulesCollectorConfig;
import com.inttra.mercury.oceanschedules.process.common.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import com.inttra.mercury.oceanschedules.process.common.model.PortPair;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.ProcessingException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Slf4j
@Singleton
public class ScheduleCollectorProcessor {
    private final Map<String, OceanSchedulesMapper> oceanSchedulesMappers;
    private final SQSClient sqsClient;
    private final String outboundSqsUrl;

    @Inject
    public ScheduleCollectorProcessor(Set<OceanSchedulesMapper> externalOceanSchedulesClients,
                                      SQSClient sqsClient,
                                      OceanSchedulesCollectorConfig configuration) {
        this.oceanSchedulesMappers = new HashMap<>();
        externalOceanSchedulesClients.forEach(externalOceanSchedulesClient -> {
            externalOceanSchedulesClient.getScacCodes().forEach(scac -> oceanSchedulesMappers.put(scac.toUpperCase(), externalOceanSchedulesClient));
        });
        this.sqsClient = sqsClient;
        this.outboundSqsUrl = configuration.getScheduleCollectorConfig().getOutboundScheduleSqs().getUrl();
    }

    public void process(Message sqsMessage) throws ProcessingException {
        PortPair portPair = null;
        try {
            portPair = ObjectMapperUtil.fromJsonString(sqsMessage.getBody(), PortPair.class);
            log.info("Processing SQS ID: {}, Port Pair[ scac:{}, load:{}, destination:{} ]",
                    sqsMessage.getMessageId(),
                    portPair.getScac(),
                    portPair.getLoadPortUnCode(),
                    portPair.getDestinationPortUnCode());

            // Apply any custom transformations
            OceanSchedulesMapper mapper = oceanSchedulesMappers.get(portPair.getScac().toUpperCase());
            Set<InttraSchedule> schedules = (mapper != null) ? mapper.getSchedules(portPair) : Collections.emptySet() ;
            log.info("Processing SQS ID: {}, Port Pair[ scac:{}, load:{}, destination:{} ], found {} schedules",
                    sqsMessage.getMessageId(),
                    portPair.getScac(),
                    portPair.getLoadPortUnCode(),
                    portPair.getDestinationPortUnCode(),
                    schedules.size());

            schedules.forEach(this::sendToOutboundSqs);
        } catch (Exception e) {
            String message = (portPair != null)
                    ? String.format("Port Pair: %s", portPair)
                    : "Unknown Port Pair. SQS Body: " + sqsMessage.getBody();

            // If provisioning error, then don't copy to DLQ, don't delete SQS message - will be reprocessed
            // If validation error, then don't copy to DLQ, delete SQS message
            // Any other error, then  copy to DLQ, delete SQS message
            log.error("{} - Failed processing", message, e);
            throw new ProcessingException(e);
        }
    }

    private void sendToOutboundSqs(InttraSchedule inttraSchedule) {
        String sqsMessageBody = ObjectMapperUtil.toJsonString(inttraSchedule);
        sqsClient.sendMessage(outboundSqsUrl, sqsMessageBody);
    }
}
