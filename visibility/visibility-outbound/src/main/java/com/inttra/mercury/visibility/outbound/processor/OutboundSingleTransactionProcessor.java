package com.inttra.mercury.visibility.outbound.processor;

import com.amazonaws.services.sqs.model.Message;
import com.google.inject.Inject;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.messaging.util.Json;
import com.inttra.mercury.messaging.util.RandomGenerator;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundDao;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.common.processor.StatusEventProcessor;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.common.processor.sqs.SqsMessageHandler;
import com.inttra.mercury.visibility.outbound.config.OutboundProcessorConfig;
import com.inttra.mercury.visibility.outbound.config.SqsProcessConfig;
import com.inttra.mercury.visibility.outbound.processor.gis.GISOutboundGenerator;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
public class OutboundSingleTransactionProcessor implements StatusEventProcessor<Message> {
    public static final String COMPONENT = "visibility-outbound";

    private final OutboundProcessorConfig config;
    private final SqsMessageHandler sqsMessageHandler;
    private final GISOutboundGenerator gisOutboundGenerator;

    @Inject
    public OutboundSingleTransactionProcessor(SQSClient sqsClient,
                                              OutboundProcessorConfig config,
                                              GISOutboundGenerator gisOutboundGenerator) {
        this.config = config;
        SqsProcessConfig sqsProcessConfig = config.getSingleTransactionSqsProcessConfig();
        this.sqsMessageHandler = new SqsMessageHandler(sqsClient, sqsProcessConfig.getSqsConfig(), sqsProcessConfig.getSqsThreadPoolConfig(), this::process);
        this.gisOutboundGenerator = gisOutboundGenerator;
    }

    @Override
    public void start()  {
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
        ContainerEventOutbound containerEventOutbound = null;
        try {
            containerEventOutbound = Json.fromJsonString(sqsMessage.getBody(), ContainerEventOutbound.class);
            log.info("Processing Container Event Outbound: {}-{}", containerEventOutbound.getHashKey(), containerEventOutbound.getSortKey() );
            gisOutboundGenerator.createAndSendSingleTransaction(containerEventOutbound, sqsMessage);
        } catch (Exception e) {
            log.error("Failed Outbound SQS Processor", e);
            throw new ProcessingException(e);
        }
    }
}
