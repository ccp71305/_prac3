package com.inttra.mercury.watermill.commons.sqs;

import io.dropwizard.lifecycle.Managed;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Slf4j
public class ListenerManager implements Managed {
    private final List<SQSListener> sqsListeners;
    private final DeadLetterService dlqService;

    public ListenerManager(List<SQSListener> sqsListeners, DeadLetterService dlqService) {
        this.sqsListeners = sqsListeners;
        this.dlqService = dlqService;
    }

    @Override
    public void start() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(sqsListeners.size());
        for (SQSListener sqsListener : sqsListeners) {
            executor.submit(sqsListener::startup);
        }
        ScheduledExecutorService scheduler =
                Executors.newScheduledThreadPool(1);
        scheduler.scheduleAtFixedRate(dlqService, 0, 30, TimeUnit.MINUTES);
        log.info("Started DeadLetterService");
    }

    @Override
    public void stop() throws Exception {
        for (SQSListener sqsListener : sqsListeners) {
            sqsListener.shutdown();
        }
    }
}