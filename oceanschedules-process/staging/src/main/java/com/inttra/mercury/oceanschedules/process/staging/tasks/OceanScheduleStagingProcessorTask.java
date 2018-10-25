package com.inttra.mercury.oceanschedules.process.staging.tasks;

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
import com.inttra.mercury.oceanschedules.process.common.eventhandler.model.Event;
import com.inttra.mercury.oceanschedules.process.common.listener.model.MetaData;
import com.inttra.mercury.oceanschedules.process.common.listener.model.SNSNotification;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import com.inttra.mercury.oceanschedules.process.common.networkservices.messageRegister.MessageRegisterService;
import com.inttra.mercury.oceanschedules.process.common.networkservices.osprocessmaintenance.OSMaintenanceService;
import com.inttra.mercury.oceanschedules.process.staging.config.OceanSchedulesLoaderConfig;

import java.io.IOException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;

/**
 * Main task manager for processing a carrier's inbound OS staging data
 */
@Slf4j
public class OceanScheduleStagingProcessorTask {

    private final static ObjectMapper OBJECT_MAPPER = ObjectMapperUtil.getDefaultMapper();
    private final OSMaintenanceService osMaintenanceService;
    private final OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig;
    private final StagedPortPairProcessor stagedPortPairProcessor;
    private final DeltaProcessor deltaProcessor;
    private final EventLogger eventLogger;
    private final ExceptionEventHandler exceptionEventHandler;
    private final MessageRegisterService messageRegisterService;
    private final static String SUCCESS = "success";
    private final static String FAILURE = "failure";
    private final static String CONTEXT_CODE = "contextCode";
    private final static String PUBLISH_SCHEDULE = "publishSchedule";
    private final static String SCAC = "scac";
    private final static String STAGING = "staging";
    private final static String STAGING_AND_LOADER_PROCESS = "stagingAndLoaderProcess";

    @Inject
    public OceanScheduleStagingProcessorTask(OSMaintenanceService osMaintenanceService,
                                             OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig,
                                             StagedPortPairProcessor stagedPortPairProcessor,
                                             EventLogger eventLogger,
                                             ExceptionEventHandler exceptionEventHandler,
                                             DeltaProcessor deltaProcessor,
                                             MessageRegisterService messageRegisterService) {
        this.osMaintenanceService = osMaintenanceService;
        this.oceanSchedulesLoaderConfig = oceanSchedulesLoaderConfig;
        this.stagedPortPairProcessor = stagedPortPairProcessor;
        this.eventLogger = eventLogger;
        this.exceptionEventHandler = exceptionEventHandler;
        this.deltaProcessor = deltaProcessor;
        this.messageRegisterService = messageRegisterService;
    }

    public void process(List<Message> messages) {
        for (Message sqsMessage : messages) {
            log.info("Processing SQS Message: {}", sqsMessage);
            String scac = null;
            MetaData metaData = null;
            Event startRunEvent = null;
            boolean result = false;
            boolean workflowResult = true;
            Map<String, String> projections;
            try {
                String runId = UUID.randomUUID().toString();
                metaData = getMetaData(sqsMessage);
                String rootWorkflowId = getRootWorkflowId(metaData);
                projections = metaData.getProjections();
                if (projections == null) {
                    log.error("No Projections found in Metadata");
                    throw new IllegalArgumentException("No Projections found in Metadata");
                }
                projections.put(CONTEXT_CODE, PUBLISH_SCHEDULE);
                scac = getScac(projections, rootWorkflowId);
                String processDate = ObjectMapperUtil.LOCAL_DATE_FORMATTER.format(ZonedDateTime.now(ZoneId.of("UTC")));
                MDC.put(MDC_TAG.ID.getValue(), rootWorkflowId + ";" + scac);
                if (canProcess(scac)) {
                    publishStartWorkflowEvent(metaData, sqsMessage, workflowResult);
                    startRunEvent = publishStartRunEvent(metaData, sqsMessage, runId);
                    log.info("Published Start Event");
                    stagedPortPairProcessor.process(scac, processDate);
                    deltaProcessor.process(scac, processDate);
                    sendOsLoaderMessage(scac, metaData);
                    sendOsOutboundMessage(scac, metaData);
                } else {
                    log.info("Another process is already processing SCAC Code {}. Ignoring this SQS message", scac);
                }
                result = true;
            } catch (Exception ex) {
                log.error("Failure due to exception: ", ex);
                exceptionEventHandler.handle(new ExceptionEvent(sqsMessage, ex.getMessage()));
            } finally {
                if (metaData != null && startRunEvent != null) {
                    publishCloseRunEvent(metaData, sqsMessage, startRunEvent, result, scac);
                    log.info("Published Close Event");
                }
                MDC.put(MDC_TAG.ID.getValue(), "");
            }
        }
    }

    private MetaData getMetaData(Message sqsMessage) throws IOException {
        String body = sqsMessage.getBody();
        if (Strings.isNullOrEmpty(body)) {
            throw new NullPointerException(String.format("Body content is null or missing from SQS Message. Could not process SQS message ID %s" , sqsMessage.getMessageId()));
        }
        SNSNotification snsNotification = OBJECT_MAPPER.readValue(body, SNSNotification.class);
        if (Strings.isNullOrEmpty(snsNotification.getMessage())) {
            throw new NullPointerException(String.format("No Metadata found in SNS message. Could not process SQS message ID %s" , sqsMessage.getMessageId()));
        }
        return OBJECT_MAPPER.readValue(snsNotification.getMessage(), MetaData.class);
    }

    private String getMessageId(MetaData metaData) {
        String messageId = metaData.getMessageId();
        if (Strings.isNullOrEmpty(messageId)) {
            throw new NullPointerException("MessageId was not provided in MetaData.");
        }
        return messageId;
    }

    private String getScac(Map<String, String> projections, String rootWorkflowId) {
        String scac = projections.get(SCAC);
        if (Strings.isNullOrEmpty(scac)) {
            throw new IllegalArgumentException("SCAC code is missing from meta data for root workflow id " + rootWorkflowId);
        }
        return scac;
    }

    private void sendOsLoaderMessage(String scac, MetaData stagingMetaData) {
        osMaintenanceService.startOceanScheduleLoaderProcess(stagingMetaData);
        log.info("Submitted message to OS Loader for scac {}", scac);
    }

    private void sendOsOutboundMessage(String scac, MetaData stagingMetaData) {
        osMaintenanceService.startOceanScheduleOutboundProcess(stagingMetaData);
        log.info("Submitted message to OS Outbound for scac {}", scac);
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
                                      final String scac) {
        String status;
        if (result) {
            status = SUCCESS;
        } else {
            status = FAILURE;
        }
        final Map<String, String> tokens = new ImmutableMap.Builder<String, String>()
                .put("scac", scac)
                .put("osProcess", STAGING_AND_LOADER_PROCESS)
                .put("osComponent", STAGING)
                .put("osStagingStatus", status).build();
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

    private void publishStartWorkflowEvent(final MetaData metaData, final Message message, final boolean result) {
        eventLogger.logStartWorkflowEvent(
                metaData,
                message.getBody(),
                oceanSchedulesLoaderConfig.getAwsConfig().getComponentName(),
                result
        );
    }

    private MetaData buildInitialMetaData(final String rootWorkflowId, final Map<String, String> projections) {
        return new MetaData(
                UUID.randomUUID().toString(),
                rootWorkflowId,
                rootWorkflowId,
                rootWorkflowId,
                null,
                null,
                null,
                projections
        );
    }

    private String buildMessageKey(String scac) {
        return STAGING + "-" + scac;
    }

    private boolean canProcess(String scac) {
        String messageKey = buildMessageKey(scac);
        return messageRegisterService.blockMessage(messageKey);
    }

    private String getRootWorkflowId(MetaData metaData) {
        String rootWorkFlowId = metaData.getRootWorkflowId();
        if (Strings.isNullOrEmpty(rootWorkFlowId)) {
            throw new NullPointerException("Root Work Flow Id was not provided");
        }
        return rootWorkFlowId;
    }
}
