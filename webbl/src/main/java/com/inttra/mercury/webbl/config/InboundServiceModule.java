package com.inttra.mercury.webbl.config;

import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import io.dropwizard.core.setup.Environment;
import io.dropwizard.util.Duration;
import lombok.AllArgsConstructor;

import java.util.Queue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;

@AllArgsConstructor
public class InboundServiceModule extends AbstractModule {
    public static final String ZIP_PROCESSOR = "zipProcessor";

    public static final String PDF_PROCESSOR = "pdfProcessor";

    private Environment environment;

    @SuppressWarnings({"rawtypes", "unchecked"})
    @Override
    protected void configure() {
        createAndBindProcessor(ZIP_PROCESSOR);
        createAndBindProcessor(PDF_PROCESSOR);
    }

    private void createAndBindProcessor(String name) {
        SynchronousQueue workerQueue = new SynchronousQueue<>();
        ExecutorService processorExecutor = environment.lifecycle().executorService(name)
                .minThreads(8)
                .maxThreads(8)
                .keepAliveTime(Duration.seconds(0))
                .workQueue(workerQueue)
                .shutdownTime(Duration.seconds(30))
                .rejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy())
                .build();
        bind(Queue.class).annotatedWith(Names.named(name)).toInstance(workerQueue);
        bind(ExecutorService.class).annotatedWith(Names.named(name)).toInstance(processorExecutor);
    }
}
