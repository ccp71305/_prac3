package com.inttra.mercury.cfast.dashboards.core;

import com.amazonaws.services.kinesis.clientlibrary.lib.worker.Worker;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import io.dropwizard.lifecycle.Managed;
import io.dropwizard.setup.Environment;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

import static com.inttra.mercury.cfast.dashboards.config.StreamWorkersModule.STREAM_PROCESSING_EXECUTOR;
import static java.util.Arrays.asList;

@Singleton
@Slf4j
public class StreamingStarter implements Managed {
    private final ExecutorService streamProcessingExecutor;
    private final Reactor reactor;
    private final List<Runnable> runnables;

    private List<Future> asyncProcesses;

    @Inject
    public StreamingStarter(Environment environment,
                            Reactor reactor,
                            @Named(STREAM_PROCESSING_EXECUTOR) ExecutorService streamProcessingExecutor,

                            @Named("contractTableReader") Runnable contractTableReader,
                            @Named("supplyTableReader") Runnable supplyTableReader,
                            @Named("typedEntityTableReader") Runnable typedEntityReader,

                            @Named("contractStreamWorker") Worker contractStreamWorker,
                            @Named("supplyStreamWorker") Worker supplyStreamWorker,
                            @Named("typedEntityStreamWorker") Worker typedEntityStreamWorker) {

        this.streamProcessingExecutor = streamProcessingExecutor;
        this.reactor = reactor;
        this.runnables = asList(
                new CompoundRunnable(contractTableReader, contractStreamWorker),
                new CompoundRunnable(supplyTableReader, supplyStreamWorker),
                new CompoundRunnable(typedEntityReader, typedEntityStreamWorker)
        );

        environment.lifecycle().manage(this);
    }

    @Override
    public void start() {
        asyncProcesses = new ArrayList<>();
        asyncProcesses.add(streamProcessingExecutor.submit(reactor));
        runnables.forEach(runnable -> asyncProcesses.add(streamProcessingExecutor.submit(runnable)));
    }

    @Override
    public void stop() {

    }

    public List<Future> getAsyncProcesses() {
        return asyncProcesses;
    }
}