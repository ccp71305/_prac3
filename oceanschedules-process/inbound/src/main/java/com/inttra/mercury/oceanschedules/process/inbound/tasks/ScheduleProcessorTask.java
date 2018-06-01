package com.inttra.mercury.oceanschedules.process.inbound.tasks;

import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.exception.ExceptionEvent;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.exception.ExceptionEventHandler;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.EventLogger;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.EventPublisher;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.model.Event;
import com.inttra.mercury.oceanschedules.process.common.listener.model.MetaData;
import com.inttra.mercury.oceanschedules.process.common.networkservices.format.FormatServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.format.model.Format;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.inbound.mappers.JsonMapper;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.common.model.PortPairSchedule;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Processes the message, gets the file from S3 and maps it to Canonical Schedule Object POJO
 */
@Singleton
public class ScheduleProcessorTask {

    protected final static ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);

    private final S3WorkspaceService s3WorkspaceService;
    private final JsonMapper jsonMapper;
    private final PortPairGenerator portPairGenerator;
    private final FormatServiceImpl formatServiceImpl;
    private final PortPairPersister portPairPersister;
    private final ExceptionEventHandler exceptionEventHandler;
    private final EventLogger eventLogger;
    private final EventPublisher eventPublisher;
    private String runId = null;

    @Inject
    public ScheduleProcessorTask(ExceptionEventHandler exceptionEventHandler,
                                 S3WorkspaceService s3WorkspaceService,
                                 JsonMapper jsonMapper,
                                 PortPairGenerator portPairGenerator,
                                 FormatServiceImpl formatServiceImpl,
                                 PortPairPersister portPairPersister,
                                 EventLogger eventLogger,
                                 EventPublisher eventPublisher) {
        this.exceptionEventHandler = exceptionEventHandler;
        this.s3WorkspaceService = s3WorkspaceService;
        this.jsonMapper = jsonMapper;
        this.portPairGenerator = portPairGenerator;
        this.formatServiceImpl = formatServiceImpl;
        this.portPairPersister = portPairPersister;
        this.eventPublisher = eventPublisher;
        this.eventLogger = eventLogger;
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
            messages.forEach((Message message) -> {
                try {
                    MetaData metaData = OBJECT_MAPPER.readValue(message.getBody(), MetaData.class);
                    runId =  UUID.randomUUID().toString();

                    final Event startRunEvent = publishStartRunEvent(metaData, message, queueUrl);

                    String bucketName = metaData.getBucket();
                    String fileName = metaData.getFileName();
                    String envelopeCode = getEnvelopeCode(metaData.getProjections().getFormatId());
                    String responseString = s3WorkspaceService.getContent(bucketName, fileName);
                    List<CanonicalSchedule> canonicalSchedules = jsonMapper.getCanonicalObject(responseString, envelopeCode);
                    if (canonicalSchedules != null) {
                        Map<String, List<PortPairSchedule>> portPairSchedulesByScacCode = portPairGenerator.createPortPairByScacCode(canonicalSchedules);
                        portPairPersister.savePortPairByScacCode(portPairSchedulesByScacCode);
                    }
                } catch (Exception ex) {
                    /*
                     * TODO log error
                     */
                    exceptionEventHandler.handle(new ExceptionEvent(message, ex.getMessage()));
                }
            });
        }
    }

    private String getEnvelopeCode(String formatId) {
        String envelopeCode = null;
        Optional<Format> formatOptional = formatServiceImpl.findFormat(formatId);
        if (formatOptional.isPresent()) {
            envelopeCode = formatOptional.get().getEnvelopeCode();
        }
        return envelopeCode;
    }

    private Event publishStartRunEvent(final MetaData metaData, final Message message, final String queueUrl) {
        return eventLogger.logStartRunEvent(
                metaData,
                runId,
                message.getBody(),
                queueUrl,
                componentName
        );
    }
}
