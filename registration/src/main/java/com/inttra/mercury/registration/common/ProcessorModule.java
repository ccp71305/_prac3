package com.inttra.mercury.registration.common;

import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import io.dropwizard.setup.Environment;
import io.dropwizard.util.Duration;

import java.util.Queue;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;

public class ProcessorModule extends AbstractModule {

    public static final String NAME = "processor";

    private Environment environment;

    public ProcessorModule(Environment environment) {
        this.environment = environment;
    }

    /**
     * Configures a {@link Binder} via the exposed methods.
     */
    @Override
    protected void configure() {
        // Assume in worst case each record takes 10s to process, then within 30s it can process (30/10)*15 = 45 records
        // So choose any number smaller than 45 for the queue size should be safe to finish within 30s, here we choose 30.
        ArrayBlockingQueue outboundWorkQueue = new ArrayBlockingQueue<>(30);
        bind(Queue.class).annotatedWith(Names.named(NAME)).toInstance(outboundWorkQueue);
        ExecutorService processExecutor = environment.lifecycle().executorService(NAME)
                .minThreads(15)
                .maxThreads(15)
                .keepAliveTime(Duration.seconds(0))
                .workQueue(outboundWorkQueue)
                .shutdownTime(Duration.seconds(30))
                .rejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy())
                .build();
        bind(ExecutorService.class).annotatedWith(Names.named(NAME)).toInstance(processExecutor);
    }
}
