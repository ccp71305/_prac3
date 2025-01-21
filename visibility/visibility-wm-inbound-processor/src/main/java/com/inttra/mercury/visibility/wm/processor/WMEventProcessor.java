package com.inttra.mercury.visibility.wm.processor;

import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.inttra.mercury.messaging.logging.EventGenerator;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.networkservices.participant.ParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.common.processor.StatusEventProcessor;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.common.processor.sqs.SqsMessageHandler;
import com.inttra.mercury.visibility.common.service.S3WorkspaceService;
import com.inttra.mercury.visibility.inbound.processor.validator.ContainerEventValidator;
import com.inttra.mercury.visibility.wm.config.PremiumEventProvider;
import com.inttra.mercury.visibility.wm.config.VisibilityWMEventApplicationConfig;
import com.inttra.mercury.visibility.wm.config.WMEventProcessorConfig;
import lombok.extern.slf4j.Slf4j;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Slf4j
public class WMEventProcessor implements StatusEventProcessor<Message> {
    public static final String COMPONENT = "visibility-wm-inbound-processor";
    public static final String SHIPPEO = "SHIPPEO";
    private final ContainerEventValidator containerEventValidator;
    private final ContainerEventDao containerEventDao;
    private final EventLogHandler eventLogHandler;
    private final SqsMessageHandler sqsMessageHandler;
    private final WMEventProcessorConfig config;
    private final S3WorkspaceService s3WorkspaceService;
    private final ObjectMapper objectMapper;
    private final ParticipantService participantService;
    private final VisibilityWMEventApplicationConfig visibilityWMEventApplicationConfig;

    @Inject
    public WMEventProcessor(SQSClient sqsClient,
                            WMEventProcessorConfig config,
                            ContainerEventValidator containerEventValidator,
                            ContainerEventDao containerEventDao,
                            EventLogHandler eventLogHandler,
                            S3WorkspaceService s3WorkspaceService,
                            ObjectMapper objectMapper,
                            ParticipantService participantService, VisibilityWMEventApplicationConfig visibilityWMEventApplicationConfig) {
        this.config = config;
        this.objectMapper = objectMapper;
        this.participantService = participantService;
        this.visibilityWMEventApplicationConfig = visibilityWMEventApplicationConfig;
        this.sqsMessageHandler = new SqsMessageHandler(sqsClient, config.getInboundSqsConfig(), config.getThreadPoolConfig(), this::process);
        this.containerEventValidator = containerEventValidator;
        this.containerEventDao = containerEventDao;
        this.eventLogHandler = eventLogHandler;
        this.s3WorkspaceService = s3WorkspaceService;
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
        String pickupMessage = sqsMessage.getBody();
        MetaData metaData = JsonSupport.fromJson(pickupMessage, MetaData.class);
        Map<String, String>  tokens = new HashMap<>();
        boolean processStatusSuccess = false;
        Exception exception = null;
        try {
            String bucketName = metaData.getBucket();
            String fileName = metaData.getFileName();
            String payload = s3WorkspaceService.getContent(bucketName, fileName, StandardCharsets.UTF_8);
            ContainerEventSubmission containerEventSubmission = objectMapper.readValue(payload, ContainerEventSubmission.class);
            if (SHIPPEO.equals(containerEventSubmission.getProvider()) && containerEventSubmission.getRecipients() != null
                    &&!containerEventSubmission.getRecipients().isEmpty()) {
                Optional<String> agencyId = containerEventSubmission.getRecipients().stream().findFirst();
                Optional<PremiumEventProvider> premiumEventProvider = visibilityWMEventApplicationConfig.getPremiumEventProviders().stream().filter(provider -> SHIPPEO.equals(provider.getName())).findFirst();
                if (premiumEventProvider.isPresent()) {
                    Optional<NetworkParticipant> participant = participantService.resolveInboundAliasByOwnerId(Integer.parseInt(premiumEventProvider.get().getOwnerNetworkParticipateId()), agencyId.orElse(""));
                    participant.ifPresent(value -> containerEventSubmission.setRecipients(Collections.singleton(value.getInttraCompanyId())));
                }
            }
            ContainerEvent containerEvent = containerEventValidator.validate(containerEventSubmission);
            tokens = ProcessingConstants.buildContainerEventTokens(containerEvent);
            containerEvent.setMetaData(metaData);
            containerEvent = containerEventDao.save(containerEvent);
            tokens.putIfAbsent("containerEventId", containerEvent.getHashKey());
            processStatusSuccess = true;
        } catch (Exception e) {
            log.error("Failed to process SQS Message {}", sqsMessage, e);
            exception = e;
        }finally {
            logEvent( metaData, pickupMessage, tokens, processStatusSuccess,  exception);
        }
    }

    private void logEvent(MetaData metaData, String content, Map<String, String>  tokens, boolean status, Exception exception) {
        tokens = Objects.requireNonNullElse(tokens, new HashMap<>());
        tokens.put(EventGenerator.PICK_UP_QUEUE, config.getInboundSqsConfig().getUrl());
        eventLogHandler.logEvent(metaData, content, COMPONENT, status, tokens, exception);
    }
}


