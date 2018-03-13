package com.inttra.mercury.cfast.dashboards.core;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.cfast.dashboards.input.TableReader;
import io.dropwizard.lifecycle.Managed;
import io.dropwizard.setup.Environment;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

@Singleton
@Slf4j
public class StreamingStarter implements Managed {
    public static final boolean WITH_INTERRUPTION = true;
    private final ExecutorService streamProcessingExecutor;
    private final Reactor reactor;
    private final TableReader contractTableReader;
    private final TableReader supplyTableReader;
    private final TableReader typedEntityReader;

    private Future<?> reactorFuture;
    private Future<?> contractReaderFuture;
    private Future<?> supplyReaderFuture;
    private Future<?> forecastAllocationReaderFuture;

    @Inject
    public StreamingStarter(Environment environment,
                            @Named("streamProcessingExecutor") ExecutorService streamProcessingExecutor,
                            Reactor reactor,
                            @Named("contractTableReader") TableReader contractTableReader,
                            @Named("supplyTableReader") TableReader supplyTableReader,
                            @Named("typedEntityTableReader") TableReader typedEntityReader) {
        this.streamProcessingExecutor = streamProcessingExecutor;
        this.reactor = reactor;
        this.contractTableReader = contractTableReader;
        this.supplyTableReader = supplyTableReader;
        this.typedEntityReader = typedEntityReader;
        environment.lifecycle().manage(this);
    }

    @Override
    public void start() {
        //starting event loop
        reactorFuture = streamProcessingExecutor.submit(reactor);

        //table readers
        contractReaderFuture = streamProcessingExecutor.submit(contractTableReader);
        supplyReaderFuture = streamProcessingExecutor.submit(supplyTableReader);
        forecastAllocationReaderFuture = streamProcessingExecutor.submit(typedEntityReader);
    }

    @Override
    public void stop() {
        //stop pushing events
        contractReaderFuture.cancel(WITH_INTERRUPTION);
        supplyReaderFuture.cancel(WITH_INTERRUPTION);
        forecastAllocationReaderFuture.cancel(WITH_INTERRUPTION);

        //stop the event loop
        reactorFuture.cancel(WITH_INTERRUPTION);
    }
}
