package com.inttra.mercury.booking.bridge.config;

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

    private Environment environment;

    @SuppressWarnings({"rawtypes", "unchecked"})
    @Override
    protected void configure() {

        SynchronousQueue processorWorkQueue = new SynchronousQueue<>();
        ExecutorService processorExecutor = environment.lifecycle().executorService("processor")
                .minThreads(8)
                .maxThreads(8)
                .keepAliveTime(Duration.seconds(0))
                .workQueue(processorWorkQueue)
                .shutdownTime(Duration.seconds(30))
                .rejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy())
                .build();
        bind(Queue.class).annotatedWith(Names.named("processor")).toInstance(processorWorkQueue);
        bind(ExecutorService.class).annotatedWith(Names.named("processor")).toInstance(processorExecutor);
    }

}
