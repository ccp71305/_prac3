package com.inttra.mercury.visibility.outbound.processor;

import com.amazonaws.services.sqs.model.Message;
import com.google.inject.Inject;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.messaging.util.Json;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.processor.StatusEventProcessor;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.common.processor.sqs.SqsMessageHandler;
import com.inttra.mercury.visibility.outbound.config.OutboundProcessorConfig;
import com.inttra.mercury.visibility.outbound.processor.gis.GISOutboundGenerator;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class OutboundSqsProcessor implements StatusEventProcessor<Message> {

    private final OutboundProcessorConfig config;
    private final SqsMessageHandler sqsMessageHandler;
    private final GISOutboundGenerator gisOutboundGenerator;

    @Inject
    public OutboundSqsProcessor(SQSClient sqsClient,
                                OutboundProcessorConfig config,
                                GISOutboundGenerator gisOutboundGenerator) {
        this.config = config;
        this.sqsMessageHandler = new SqsMessageHandler(sqsClient, config.getInboundSqsConfig(), config.getSqsThreadPoolConfig(), this::process);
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
        try {
            ContainerEventOutbound containerEventOutbound = Json.fromJsonString(sqsMessage.getBody(), ContainerEventOutbound.class);
            log.info("Processing Outbound DDB : {}-{}", containerEventOutbound.getHashKey(), containerEventOutbound.getSortKey());
            gisOutboundGenerator.createAndSendSingleTransaction(containerEventOutbound);
        } catch (Exception e) {
            log.error("Failed Outbound SQS Processor", e);
            throw new ProcessingException(e);
        }
    }

}
