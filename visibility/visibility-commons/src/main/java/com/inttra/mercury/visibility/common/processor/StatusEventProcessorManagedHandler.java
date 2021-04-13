package com.inttra.mercury.visibility.common.processor;


import io.dropwizard.lifecycle.Managed;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class StatusEventProcessorManagedHandler implements Managed {
    private final StatusEventProcessor<?> processor;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public StatusEventProcessorManagedHandler(StatusEventProcessor<?> processor) {
        this.processor = processor;
    }

    @Override
    public void start() throws Exception {
        executor.submit(processor::start);
    }

    @Override
    public void stop() throws Exception {
        processor.stop();
        executor.shutdown();
    }
}
