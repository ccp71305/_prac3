package com.inttra.mercury.booking.cargoscreen.processor;

import io.dropwizard.lifecycle.Managed;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CargoScreenProcessorManagedHandler implements Managed {
    private final Processor<?> processor;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public CargoScreenProcessorManagedHandler(Processor<?> processor) {
        this.processor = processor;
    }

    @Override
    public void start() {
        executor.submit(processor::start);
    }

    @Override
    public void stop() {
        processor.stop();
        executor.shutdown();
    }
}
