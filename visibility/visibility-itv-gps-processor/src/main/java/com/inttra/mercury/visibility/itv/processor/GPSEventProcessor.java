package com.inttra.mercury.visibility.itv.processor;

import com.amazonaws.services.sqs.model.Message;
import com.google.inject.Inject;
import com.inttra.mercury.messaging.logging.EventGenerator;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.messaging.util.Json;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.model.containerEvent.Reference;
import com.inttra.mercury.visibility.common.model.containerEvent.ReferenceType;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.common.processor.StatusEventProcessor;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.common.processor.sqs.SqsMessageHandler;
import com.inttra.mercury.visibility.inbound.processor.validator.ContainerEventValidator;
import com.inttra.mercury.visibility.itv.config.GPSEventProcessorConfig;
import com.inttra.mercury.visibility.itv.processor.model.ITVEvent;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Slf4j
public class GPSEventProcessor implements StatusEventProcessor<Message> {
    public static final String COMPONENT = "visibility-inbound-itv-gps";
    private final ContainerEventValidator containerEventValidator;
    private final ContainerEventDao containerEventDao;
    private final ITVGPSEventMapper itvgpsEventMapper;
    private final EventLogHandler eventLogHandler;
    private final SqsMessageHandler sqsMessageHandler;
    private final GPSEventProcessorConfig config;

    @Inject
    public GPSEventProcessor(SQSClient sqsClient,
                             GPSEventProcessorConfig config,
                             ContainerEventValidator containerEventValidator,
                             ContainerEventDao containerEventDao,
                             EventLogHandler eventLogHandler,
                             ITVGPSEventMapper itvgpsEventMapper) {
        this.config = config;
        this.sqsMessageHandler = new SqsMessageHandler(sqsClient, config.getInboundSqsConfig(), config.getThreadPoolConfig(), this::process);
        this.containerEventValidator = containerEventValidator;
        this.containerEventDao = containerEventDao;
        this.eventLogHandler = eventLogHandler;
        this.itvgpsEventMapper = itvgpsEventMapper;
    }

    @Override
    public void start() {
        sqsMessageHandler.start();
    }

    @Override
    public void stop()  {
        sqsMessageHandler.stop();
    }

    @Override
    public boolean isEnabled() {
        return this.config.isEnabled();
    }

    @Override
    public void process(Message sqsMessage) throws ProcessingException {
        ITVEvent itvEvent = null;
        MetaData metaData = null;
        ContainerEvent containerEvent = null;
        ContainerEventSubmission containerEventSubmission = null;

        try {
            metaData = createMetadata();
            itvEvent = Json.fromJsonString(sqsMessage.getBody(), ITVEvent.class);
            log.info("ITV Message Id: {}", itvEvent.getMessageId());

            // Convert EDI message to Canonical version
            containerEventSubmission = itvgpsEventMapper.map(itvEvent);

            // create container event (validate and create)
            containerEvent = containerEventValidator.validate(containerEventSubmission);
            containerEvent = saveContainerEvent(containerEvent);

            logEvent(metaData, sqsMessage.getBody(), createTokens(containerEvent, null), true, null);
        } catch (Exception e) {
            log.error("Failed inbound EDI processing", e);
            try {
                logEvent(metaData, sqsMessage.getBody(), createTokens(containerEvent, containerEventSubmission), false, e);
            } catch (Exception logExp) {
                log.error("Could not write event ", logExp);
            }
            throw new ProcessingException(e);
        }
    }

    private ContainerEvent saveContainerEvent(ContainerEvent containerEvent) {
        String scacCode = containerEvent.getEnrichedProperties().getCarrierNetworkParticipant().getScacCode();
        String bkNumber = containerEvent.getContainerEventSubmission().getReferences()
                .stream()
                .filter(ref -> ReferenceType.CarrierBookingReference == ref.getReferenceType())
                .findFirst()
                .map(Reference::getReferenceValue)
                .orElse("NoBookingNumber");
        String containerNumber = containerEvent.getContainerEventSubmission().getEquipmentDetails().getEquipmentReference();

        String primaryKey = ContainerEvent.PRIMARY_KEY_PREFIX + scacCode + "-" + bkNumber + "-" + containerNumber;
        containerEvent.setHashKey(primaryKey);
        return containerEventDao.save(containerEvent);
    }

    private Map<String, String> createTokens(ContainerEvent containerEvent, ContainerEventSubmission containerEventSubmission) {
        if (containerEvent != null) {
            return ProcessingConstants.buildContainerEventTokens(containerEvent);
        } else if (containerEventSubmission != null) {
            return ProcessingConstants.buildContainerEventSubmissionTokens(containerEventSubmission);
        } else {
            return new HashMap<>();
        }
    }

    private void logEvent(MetaData metaData, String content, Map<String, String>  tokens, boolean status, Exception exception) {
        tokens = Objects.requireNonNullElse(tokens, new HashMap<>());
        tokens.put(EventGenerator.PICK_UP_QUEUE, config.getInboundSqsConfig().getUrl());
        eventLogHandler.logEvent(metaData, content, COMPONENT, status, tokens, exception);
    }

    private MetaData createMetadata() {
        String rootWorkflowId = UUID.randomUUID().toString();
        Map<String, String> projections = new HashMap<>();

        return new MetaData.Builder(
                rootWorkflowId,
                rootWorkflowId,
                rootWorkflowId,
                null,
                null,
                COMPONENT,
                LocalDateTime.now(Clock.systemUTC()))
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .setProjections(projections)
                .build();
    }

}


