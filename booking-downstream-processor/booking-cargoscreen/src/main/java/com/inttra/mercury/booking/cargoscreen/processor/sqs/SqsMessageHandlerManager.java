package com.inttra.mercury.booking.cargoscreen.processor.sqs;

import io.dropwizard.lifecycle.Managed;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SqsMessageHandlerManager implements Managed {
    private final SqsMessageHandler sqsMessageHandler;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public SqsMessageHandlerManager(SqsMessageHandler sqsMessageHandler) {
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
