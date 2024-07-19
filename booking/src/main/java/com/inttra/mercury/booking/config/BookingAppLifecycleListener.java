package com.inttra.mercury.booking.config;


import io.dropwizard.core.setup.Environment;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.jetty.util.component.LifeCycle;
//import org.eclipse.jetty.util.component.LifeCycle;
//import org.eclipse.jetty.util.component.LifeCycle.Listener;

import java.util.List;
import java.util.Queue;
import java.util.concurrent.ExecutorService;

@Slf4j
public class BookingAppLifecycleListener implements LifeCycle.Listener {

    private Environment environment;
    private ExecutorService outboundExecutorService;
    private ExecutorService processorExecutorService;
    private Queue outboundWorkQueue;
    private Queue processorWorkQueue;

    public BookingAppLifecycleListener(Environment environment,
                                       ExecutorService outboundExecutorService,
                                       Queue outboundWorkQueue,
                                       ExecutorService processorExecutorService,
                                       Queue processorWorkQueue) {
        this.environment = environment;
        this.outboundExecutorService = outboundExecutorService;
        this.outboundWorkQueue = outboundWorkQueue;
        this.processorExecutorService = processorExecutorService;
        this.processorWorkQueue = processorWorkQueue;
    }

    @Override
    public void lifeCycleStarting(LifeCycle event) {
        log.info("Booking life cycle starting");
    }

    @Override
    public void lifeCycleStarted(LifeCycle event) {
        List<LifeCycle> l = environment.lifecycle().getManagedObjects();
        l.forEach(e -> log.info("{} is started: ", e, e.isStarted()));
        log.info("Booking life cycle started");
    }

    @Override
    public void lifeCycleFailure(LifeCycle event, Throwable cause) {
        log.error("Booking life cycle failure");
    }

    @Override
    public void lifeCycleStopping(LifeCycle event) {
        log.info("Booking life cycle stopping");
    }

    @Override
    public void lifeCycleStopped(LifeCycle event) {
        List<LifeCycle> l = environment.lifecycle().getManagedObjects();
        l.forEach(e -> log.info("{} is stopped: {}", e, e.isStopped()));
        int outboundQueueSize = outboundWorkQueue == null ? 0 : outboundWorkQueue.size();
        if (outboundExecutorService.isTerminated()) {
            log.info("Outbound queue size {}", outboundQueueSize);
            log.info("Outbound executor service is terminated successfully");
        } else {
            log.error("Outbound queue size {}", outboundQueueSize);
            log.error("Outbound executor service shut down is not completed");
        }
        int processorQueueSize = processorWorkQueue == null ? 0 : processorWorkQueue.size();
        if (processorExecutorService.isTerminated()) {
            log.info("Processor queue size {}", processorQueueSize);
            log.info("Processor executor service is terminated successfully");
        } else {
            log.error("Processor queue size {}", processorQueueSize);
            log.error("Processor executor service shut down is not completed");
        }
    }
}