package com.inttra.mercury.visibility.processor.inbound;

import com.google.inject.Inject;
import com.inttra.mercury.visibility.processor.inbound.sqs.SqsMessageHandler;
import io.dropwizard.lifecycle.Managed;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class InboundSqsMessageHandlerManager implements Managed {
    private final SqsMessageHandler sqsMessageHandler;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Inject
    public InboundSqsMessageHandlerManager(SqsMessageHandler sqsMessageHandler) {
        this.sqsMessageHandler = sqsMessageHandler;
    }

    @Override
    public void start() throws Exception {
        executor.submit(sqsMessageHandler::start);
    }

    @Override
    public void stop() throws Exception {
        sqsMessageHandler.stop();
        executor.shutdown();
    }

}
