package com.inttra.mercury.booking.bridge.config;


import com.inttra.mercury.booking.bridge.mq.MQService;
import io.dropwizard.core.setup.Environment;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.jetty.util.component.LifeCycle;

import java.util.List;
import java.util.Queue;
import java.util.concurrent.ExecutorService;

@Slf4j
public class BookingBridgeAppLifecycleListener implements LifeCycle.Listener {

    private Environment environment;
    private ExecutorService processorExecutorService;
    private Queue processorWorkQueue;
    private MQService mqService;

    public BookingBridgeAppLifecycleListener(Environment environment,
                                             ExecutorService processorExecutorService,
                                             Queue processorWorkQueue,
                                             MQService mqService) {
        this.environment = environment;
        this.processorExecutorService = processorExecutorService;
        this.processorWorkQueue = processorWorkQueue;
        this.mqService = mqService;
    }

    @Override
    public void lifeCycleStarting(LifeCycle event) {
        log.info("Booking Bridge life cycle starting");
    }

    @Override
    public void lifeCycleStarted(LifeCycle event) {
        List<LifeCycle> l = environment.lifecycle().getManagedObjects();
        l.forEach(e -> log.info("{} is started: ", e, e.isStarted()));
        log.info("Booking Bridge life cycle started");
    }

    @Override
    public void lifeCycleFailure(LifeCycle event, Throwable cause) {
        log.error("Booking Bridge life cycle failure");
    }

    @Override
    public void lifeCycleStopping(LifeCycle event) {
        log.info("Booking Bridge life cycle stopping");
    }

    @Override
    public void lifeCycleStopped(LifeCycle event) {
        List<LifeCycle> l = environment.lifecycle().getManagedObjects();
        l.forEach(e -> log.info("{} is stopped: {}", e, e.isStopped()));
        int processorQueueSize = processorWorkQueue == null ? 0 : processorWorkQueue.size();
        if (processorExecutorService.isTerminated()) {
            log.info("Processor queue size {}", processorQueueSize);
            log.info("Processor executor service is terminated successfully");
        } else {
            log.error("Processor queue size {}", processorQueueSize);
            log.error("Processor executor service shut down is not completed");
        }

        if(mqService != null){
            try {
                mqService.close();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }
}