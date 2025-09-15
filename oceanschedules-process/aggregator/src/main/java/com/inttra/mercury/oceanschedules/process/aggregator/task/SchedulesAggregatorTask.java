package com.inttra.mercury.oceanschedules.process.aggregator.task;

import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableMap;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.aggregator.config.OceanSchedulesAggregatorConfig;
import com.inttra.mercury.oceanschedules.process.aggregator.service.ScheduleAggregatorService;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.exception.ExceptionEvent;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.exception.ExceptionEventHandler;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.EventLogger;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.model.Event;
import com.inttra.mercury.oceanschedules.process.common.listener.model.MetaData;
import com.inttra.mercury.oceanschedules.process.common.listener.model.SNSNotification;
import com.inttra.mercury.oceanschedules.process.common.networkservices.messageRegister.MessageRegisterService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.MDC;
import org.apache.logging.log4j.ThreadContext;

import java.io.IOException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.*;

@Slf4j
public class SchedulesAggregatorTask {

    private static final String SCAC = "scac";
    private final OceanSchedulesAggregatorConfig oceanSchedulesAggregatorConfig;
    private final MessageRegisterService messageRegisterService;
    private final ScheduleAggregatorService scheduleAggregatorService;
    private final ExceptionEventHandler exceptionEventHandler;
    private final EventLogger eventLogger;
    private final static String SUCCESS = "success";
    private final static String FAILURE = "failure";
    private static final ObjectMapper SNS_MESSAGE_MAPPER = ObjectMapperUtil.getDefaultMapper();


    /**
     * Constructs a new SchedulesAggregatorTask with the given configuration and maintenance service.
     *
     * @param oceanSchedulesAggregatorConfig the aggregator configuration
     */
    @Inject
    public SchedulesAggregatorTask(OceanSchedulesAggregatorConfig oceanSchedulesAggregatorConfig, MessageRegisterService messageRegisterService, EventLogger eventLogger, ScheduleAggregatorService scheduleAggregatorService, ExceptionEventHandler exceptionEventHandler) {
        this.oceanSchedulesAggregatorConfig = oceanSchedulesAggregatorConfig;
        this.messageRegisterService = messageRegisterService;
        this.eventLogger = eventLogger;
        this.scheduleAggregatorService = scheduleAggregatorService;
        this.exceptionEventHandler = exceptionEventHandler;
    }

    /**
     * Processes a list of SQS messages, handling each message individually.
     *
     * @param messages the list of SQS messages to process
     */
    public void process(List<Message> messages) {
        for (Message sqsMessage : messages) {
            MDC.put("messageId", sqsMessage.getMessageId());
            try {
                processMessage(sqsMessage);
            } catch (Exception e) {
                log.error("Failed to process message {}: {}", sqsMessage.getMessageId(), e.getMessage(), e);
            }
        }
    }

    /**
     * Processes a single SQS message, extracting metadata and triggering schedule aggregation.
     *
     * @param sqsMessage the SQS message to process
     */
    private void processMessage(Message sqsMessage) {
        log.info("Processing SQS Message: {}", sqsMessage);
        long startTime = System.currentTimeMillis();
        String messageId = sqsMessage.getMessageId();
        String scac = null;
        MetaData metaData = null;
        Event startRunEvent = null;
        boolean processSuccess = false;
        String processDate = ObjectMapperUtil.LOCAL_DATE_FORMATTER.format(ZonedDateTime.now(ZoneId.of("UTC")));
        boolean processedByThisInstance =false;
        try {
            String runId = UUID.randomUUID().toString();
            metaData = getMetaData(sqsMessage);
            String rootWorkflowId = getRootWorkflowId(metaData);
            Map<String, String> projections = metaData.getProjections();
            if (projections == null) {
                log.error("No Projections found in Metadata");
                throw new IllegalArgumentException("No Projections found in Metadata");
            }
            scac = getScac(projections, rootWorkflowId);

            if (Strings.isNullOrEmpty(scac)) {
                throw new IllegalArgumentException("SCAC code cannot be null or empty");
            }
            ThreadContext.put("scac", scac);
            /** Entire message register blocking is dependent on dynamodb TTL , which aws doesn't guarantee to be immediate.
             * So the block can remain for long even after success or failure run.  */
            if (canProcess(scac)) {
                processedByThisInstance =true;
                startRunEvent = publishStartRunEvent(metaData, sqsMessage, runId);

                scheduleAggregatorService.processSchedules(scac, processDate, metaData);
                log.info("Processing Completed for scac: {} for date: {} ", scac, processDate);
                processSuccess = true;

            } else {
                log.info("Another process is already processing SCAC Code {}. Ignoring this SQS message", scac);
            }

        } catch (Exception e) {
            processSuccess = false;
            log.error("Unexpected error processing message {}", messageId, e);
            log.error("Processing Failed for scac: {} for date: {} Exception {} ", scac, processDate, e.getMessage());
            try {
                exceptionEventHandler.handle(new ExceptionEvent(sqsMessage, e.getMessage()));
            }catch (Exception ex){
                log.error("Failed to handle exception event for message {}: {}", sqsMessage, ex.getMessage(), ex);
            }
        } finally {
            if (metaData != null && startRunEvent != null) {
                publishCloseRunEvent(metaData, sqsMessage, startRunEvent, processSuccess, scac);
                log.info("Published Close Event");
            }
            long endTime = System.currentTimeMillis();
            if(processedByThisInstance) {
                log.info("Aggregator process completed for scac {} processDate {} status {} time taken {} minutes", scac, processDate, processSuccess ? "SUCCESS" : "FAILURE", (endTime - startTime) / 60000);
            }else{
                log.info("Aggregator process skipped by this instance for scac by  {} processDate {} ", scac, processDate);
            }
            ThreadContext.clearAll();
        }
    }

    private void publishCloseRunEvent(final MetaData metaData, final Message message, final Event startRunEvent, final boolean result, final String scac) {
        String status;
        if (result) {
            status = SUCCESS;
        } else {
            status = FAILURE;
        }
        final Map<String, String> tokens = new ImmutableMap.Builder<String, String>().put("scac", scac).put("osProcess", "aggregatorProcess").put("osComponent", "aggregator").put("osStagingStatus", status).build();
        eventLogger.logCloseRunEvent(metaData, startRunEvent, startRunEvent.getRunId(), message.getBody(), oceanSchedulesAggregatorConfig.getAwsConfig().getComponentName(), result, tokens);
    }

    private String buildMessageKey(String scac) {
        return "AGGREGATOR" + "-" + scac;
    }

    private boolean canProcess(String scac) {
        String messageKey = buildMessageKey(scac);
        return messageRegisterService.blockMessage(messageKey,60 * 60); // Block for 60 minutes
    }


    /**
     * Extracts MetaData from an SQS message.
     *
     * @param sqsMessage the SQS message
     * @return the extracted MetaData
     * @throws IOException if the message cannot be parsed
     */
    MetaData getMetaData(Message sqsMessage) throws IOException {
        String body = sqsMessage != null ? sqsMessage.getBody() : StringUtils.EMPTY;
        if (Strings.isNullOrEmpty(body)) {
            throw new IllegalArgumentException(String.format("Body content is null or missing from SQS Message. Could not process SQS message %s", sqsMessage));
        }
        SNSNotification snsNotification = SNS_MESSAGE_MAPPER.readValue(body, SNSNotification.class);
        if (Strings.isNullOrEmpty(snsNotification.getMessage())) {
            throw new IllegalArgumentException(String.format("No Metadata found in SNS message. Could not process SQS message %s", sqsMessage));
        }
        return SNS_MESSAGE_MAPPER.readValue(snsNotification.getMessage(), MetaData.class);
    }


    /**
     * Retrieves the root workflow ID from metadata.
     *
     * @param metaData the metadata object
     * @return the root workflow ID
     */
    private String getRootWorkflowId(MetaData metaData) {
        String rootWorkFlowId = metaData.getRootWorkflowId();
        if (Strings.isNullOrEmpty(rootWorkFlowId)) {
            throw new IllegalArgumentException("Root Work Flow Id was not provided");
        }
        log.info("rootWorkFlowId {}", rootWorkFlowId);
        return rootWorkFlowId;
    }

    /**
     * Retrieves the SCAC code from the provided projections map.
     *
     * @param projections    the map containing projection values, expected to include the SCAC code
     * @param rootWorkflowId the root workflow ID for error context
     * @return the SCAC code as a string
     * @throws IllegalArgumentException if the SCAC code is missing or empty
     */
    private String getScac(Map<String, String> projections, String rootWorkflowId) {
        String scac = projections != null ? projections.get(SCAC) : StringUtils.EMPTY;
        if (Strings.isNullOrEmpty(scac)) {
            throw new IllegalArgumentException("SCAC code is missing from meta data for root workflow id " + rootWorkflowId);
        }
        return scac;
    }


    private Event publishStartRunEvent(final MetaData metaData, final Message message, final String runId) {
        return eventLogger.logStartRunEvent(metaData, runId, message.getBody(), oceanSchedulesAggregatorConfig.getAwsConfig().getInQueueUrl(), oceanSchedulesAggregatorConfig.getAwsConfig().getComponentName());
    }


}