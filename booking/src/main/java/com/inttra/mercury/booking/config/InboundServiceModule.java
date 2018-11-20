package com.inttra.mercury.booking.config;

import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import com.inttra.mercury.booking.common.event.DummyEventPublisher;
import com.inttra.mercury.booking.common.event.EventPublisher;
import com.inttra.mercury.booking.common.event.SNSEventPublisher;
import com.inttra.mercury.booking.outbound.services.DummyOutboundService;
import com.inttra.mercury.booking.outbound.services.OutboundService;
import com.inttra.mercury.booking.outbound.services.OutboundServiceImpl;
import io.dropwizard.setup.Environment;
import io.dropwizard.util.Duration;
import lombok.AllArgsConstructor;

import java.util.Queue;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;

@AllArgsConstructor
public class InboundServiceModule extends AbstractModule {

    public static final String NAME = "outbound";

    private AppianWayConfig appianWayConfig;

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
