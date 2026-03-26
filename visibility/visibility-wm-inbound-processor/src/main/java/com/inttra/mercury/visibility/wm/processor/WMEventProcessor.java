package com.inttra.mercury.visibility.wm.processor;

import com.amazonaws.services.sqs.model.Message;
import com.google.inject.Inject;
import com.inttra.mercury.messaging.logging.EventGenerator;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.common.processor.StatusEventProcessor;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.common.processor.sqs.SqsMessageHandler;
import com.inttra.mercury.visibility.common.service.S3WorkspaceService;
import com.inttra.mercury.visibility.wm.config.WMEventProcessorConfig;
import com.inttra.mercury.visibility.wm.model.InvalidEventCodeException;
import com.inttra.mercury.visibility.wm.model.WatermillMessageType;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class WMEventProcessor implements StatusEventProcessor<Message> {
    public static final String EMPTY_STR = "";
    public static final String CARGOWISE_PAYLOAD = "cargowisePayload";
    private final String componentName;
    private final EventLogHandler eventLogHandler;
    private final SqsMessageHandler sqsMessageHandler;
    private final WMEventProcessorConfig config;
    private final S3WorkspaceService s3WorkspaceService;
    private final Map<WatermillMessageType, MessageTypeProcessor> processorMap;

    @Inject
    public WMEventProcessor(SQSClient sqsClient,
                            WMEventProcessorConfig config,
                            EventLogHandler eventLogHandler,
                            S3WorkspaceService s3WorkspaceService,
                            Set<MessageTypeProcessor> messageTypeProcessors) {
        this.componentName = config.getComponentName();
        this.config = config;
        this.eventLogHandler = eventLogHandler;
        this.s3WorkspaceService = s3WorkspaceService;
        this.sqsMessageHandler = new SqsMessageHandler(sqsClient, config.getInboundSqsConfig(), config.getThreadPoolConfig(), this::process);

        // Build a map of message type to processor
        this.processorMap = messageTypeProcessors.stream()
                .collect(Collectors.toMap(MessageTypeProcessor::getMessageType, processor -> processor));

        log.info("Initialized WMEventProcessor with {} message type processors: {}",
                processorMap.size(),
                processorMap.keySet().stream().map(WatermillMessageType::getDescription).collect(Collectors.joining(", ")));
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
        Map<String, String> tokens = new HashMap<>();
        boolean processStatusSuccess = false;
        Exception exception = null;
        String payload = null;
        try {
            String bucketName = metaData.getBucket();
            String fileName = metaData.getFileName();
            String messageTypeStr = metaData.getProjections().getOrDefault("messageType",
                    WatermillMessageType.SHIPPEO_CONTAINER_EVENT.getDescription());
            payload = s3WorkspaceService.getContent(bucketName, fileName, StandardCharsets.UTF_8);

            // Find the message type
            WatermillMessageType messageType = findMessageType(messageTypeStr);

            // Get the appropriate processor
            MessageTypeProcessor processor = processorMap.get(messageType);
            if (processor == null) {
                throw new ProcessingException(String.format("No processor found for message type: %s", messageTypeStr));
            }

            log.info("Processing message with type: {} using processor: {}", messageTypeStr, processor.getClass().getSimpleName());

            // Delegate to the specific processor
            tokens = processor.transformAndProcess(payload, metaData);
            processStatusSuccess = true;

        } catch (InvalidEventCodeException iee)  {
            log.error("Ignoring the event as code is unknown or not mapped {}", iee.getEventCode(), iee);
            exception = iee;
            tokens.put(ProcessingConstants.STATUS_EVENT_CODE, StringUtils.defaultIfEmpty(iee.getEventCode(), EMPTY_STR));
            tokens.put(CARGOWISE_PAYLOAD, payload);
        }
        catch (Exception e) {
            log.error("Failed to process SQS Message {}", sqsMessage, e);
            exception = e;
        } finally {
            logEvent(metaData, pickupMessage, tokens, processStatusSuccess, exception);
        }
    }

    /**
     * Find the WatermillMessageType from the string representation
     */
    private WatermillMessageType findMessageType(String messageTypeStr) {
        for (WatermillMessageType type : WatermillMessageType.values()) {
            if (type.getDescription().equals(messageTypeStr)) {
                return type;
            }
        }
        log.warn("Unknown message type: {}, defaulting to SHIPPEO_CONTAINER_EVENT", messageTypeStr);
        return WatermillMessageType.SHIPPEO_CONTAINER_EVENT;
    }

    private void logEvent(MetaData metaData, String content, Map<String, String>  tokens, boolean status, Exception exception) {
        tokens = Objects.requireNonNullElse(tokens, new HashMap<>());
        tokens.put(EventGenerator.PICK_UP_QUEUE, config.getInboundSqsConfig().getUrl());
        eventLogHandler.logEvent(metaData, content, componentName, status, tokens, exception);
    }
}


