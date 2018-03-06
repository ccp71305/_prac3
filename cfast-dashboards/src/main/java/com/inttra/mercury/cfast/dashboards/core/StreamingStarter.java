package com.inttra.mercury.cfast.dashboards.core;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.cfast.dashboards.input.TableReader;
import io.dropwizard.lifecycle.Managed;
import io.dropwizard.setup.Environment;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ExecutorService;

@Singleton
@Slf4j
public class StreamingStarter implements Managed {
    private final ExecutorService streamProcessingExecutor;
    private final Reactor reactor;
    private final TableReader contractTableReader;
    private final TableReader supplyTableReader;
    private final TableReader typedEntityReader;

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
    public void start() throws Exception {
        streamProcessingExecutor.submit(reactor);
        streamProcessingExecutor.submit(contractTableReader);
        streamProcessingExecutor.submit(supplyTableReader);
        streamProcessingExecutor.submit(typedEntityReader);
    }

    @Override
    public void stop() throws Exception {
    }
}
