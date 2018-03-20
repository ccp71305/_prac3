package com.inttra.mercury.cfast.dashboards.core;

import com.amazonaws.services.kinesis.clientlibrary.lib.worker.Worker;
import com.google.common.collect.ImmutableList;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import io.dropwizard.lifecycle.Managed;
import io.dropwizard.setup.Environment;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

@Singleton
@Slf4j
public class StreamingStarter implements Managed {
    private final ExecutorService streamProcessingExecutor;
    private final Reactor reactor;
    private final List<Runnable> tableReaders;
    private final List<Worker> streamWorkers;

    @Inject
    public StreamingStarter(Environment environment,
                            Reactor reactor,
                            @Named("streamProcessingExecutor") ExecutorService streamProcessingExecutor,

                            @Named("contractTableReader") Runnable contractTableReader,
                            @Named("supplyTableReader") Runnable supplyTableReader,
                            @Named("typedEntityTableReader") Runnable typedEntityReader,

                            @Named("contractStreamWorker") Worker contractStreamWorker,
                            @Named("supplyStreamWorker") Worker supplyStreamWorker,
                            @Named("typedEntityStreamWorker") Worker typedEntityStreamWorker) {

        this.streamProcessingExecutor = streamProcessingExecutor;
        this.reactor = reactor;
        this.tableReaders = ImmutableList.of(contractTableReader, supplyTableReader, typedEntityReader);
        this.streamWorkers = ImmutableList.of(contractStreamWorker, supplyStreamWorker, typedEntityStreamWorker);

        environment.lifecycle().manage(this);
    }

    @Override
    public void start() {
        streamProcessingExecutor.submit(reactor);

        tableReaders.stream()
                .map(streamProcessingExecutor::submit)
                .forEach(this::block);

        streamWorkers.forEach(streamProcessingExecutor::submit);
    }

    private void block(Future<?> future) {
        try {
            future.get();
        } catch (InterruptedException | ExecutionException e) {
            throw new StreamConsumerFailureException(e);
        }
    }

    @Override
    public void stop() {

    }
}