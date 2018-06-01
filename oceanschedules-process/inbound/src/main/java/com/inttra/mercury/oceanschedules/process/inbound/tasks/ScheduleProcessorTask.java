package com.inttra.mercury.oceanschedules.process.inbound.tasks;

import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableMap;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.exception.ExceptionEvent;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.exception.ExceptionEventHandler;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.EventLogger;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.EventPublisher;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.model.Event;
import com.inttra.mercury.oceanschedules.process.common.listener.model.MetaData;
import com.inttra.mercury.oceanschedules.process.common.networkservices.format.FormatServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.format.model.Format;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.inbound.config.OceanSchedulesInboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.inbound.mappers.JsonMapper;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.common.model.PortPairSchedule;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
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
    private final JsonMapper jsonMapper;
    private final PortPairGenerator portPairGenerator;
    private final FormatServiceImpl formatServiceImpl;
    private final PortPairPersister portPairPersister;
    private final ExceptionEventHandler exceptionEventHandler;
    private final EventLogger eventLogger;
    private final S3WorkspaceService s3WorkspaceService;

    @Inject
    public ScheduleProcessorTask(ExceptionEventHandler exceptionEventHandler,
                                 S3WorkspaceService s3WorkspaceService,
                                 JsonMapper jsonMapper,
                                 PortPairGenerator portPairGenerator,
                                 FormatServiceImpl formatServiceImpl,
                                 PortPairPersister portPairPersister,
                                 EventLogger eventLogger,
                                 OceanSchedulesInboundProcessorConfiguration config) {
        this.exceptionEventHandler = exceptionEventHandler;
        this.s3WorkspaceService = s3WorkspaceService;
        this.jsonMapper = jsonMapper;
        this.portPairGenerator = portPairGenerator;
        this.formatServiceImpl = formatServiceImpl;
        this.portPairPersister = portPairPersister;
        this.eventLogger = eventLogger;
        this.config = config;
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
            for (Message message : messages) {
                MetaData metaData = null;
                String runId = null;
                Event startRunEvent = null;
                String bucketName  = null;
                String fileName = null;
                String envelopeCode = null;
                boolean result = false;

                try {
                    metaData = getMetaData(message);

                    runId = UUID.randomUUID().toString();
                    startRunEvent = publishStartRunEvent(metaData, message, config.getAwsConfig().getInQueueUrl(), runId);

                    bucketName = metaData.getBucket();
                    fileName = metaData.getFileName();
                    envelopeCode = getEnvelopeCode(metaData.getProjections().getFormatId());
                    log.info("Processing file: {}", fileName);
                    String responseString = s3WorkspaceService.getContent(bucketName, fileName);
                    List<CanonicalSchedule> canonicalSchedules = jsonMapper.getCanonicalObject(responseString, envelopeCode);
                    if (canonicalSchedules != null) {
                        Map<String, List<PortPairSchedule>> portPairSchedulesByScacCode = portPairGenerator.createPortPairByScacCode(canonicalSchedules);
                        portPairPersister.savePortPairByScacCode(portPairSchedulesByScacCode);
                    }
                    log.info("Successfully processed file: {}", fileName);
                    result = true;
                } catch (Exception ex) {
                    log.error("Failed processing file: {}", fileName, ex);
                    exceptionEventHandler.handle(new ExceptionEvent(message, ex.getMessage()));
                } finally {
                    if (metaData != null && startRunEvent != null) {
                        publishCloseRunEvent(metaData, startRunEvent, result);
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
        String envelopeCode = null;
        Optional<Format> formatOptional = formatServiceImpl.findFormat(formatId);
        if (formatOptional.isPresent()) {
            envelopeCode = formatOptional.get().getEnvelopeCode();
        }
        return envelopeCode;
    }

    private Event publishStartRunEvent(final MetaData metaData, final Message message, final String queueUrl, final String runId) {
        return eventLogger.logStartRunEvent(
                metaData,
                runId,
                message.getBody(),
                queueUrl,
                config.getAwsConfig().getComponentName()
        );
    }

    private void publishCloseRunEvent(final MetaData metaData,
                                      final Event startRunEvent,
                                      final boolean result) {
        final Map<String, String> tokens = ImmutableMap.<String, String>builder()
                .build();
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

}
