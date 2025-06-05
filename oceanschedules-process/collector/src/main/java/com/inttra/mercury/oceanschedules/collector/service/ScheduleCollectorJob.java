package com.inttra.mercury.oceanschedules.collector.service;

import com.google.inject.Inject;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Slf4j
public class ScheduleCollectorJob {
    private final ScheduleCollectorProcessor processor;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    @Inject
    public ScheduleCollectorJob(ScheduleCollectorProcessor processor) {
        this.processor = processor;
    }

    public void start() {
        scheduler.scheduleAtFixedRate(() -> {
            try {
                log.info("Starting ScheduleCollectorJob");
                processor.process();
            } catch (Exception e) {
                log.error("Exception in ScheduleCollectorJob", e);
            }
            log.info("ScheduleCollectorJob waiting for next run in 10 minutes");
        }, 0, 10, TimeUnit.MINUTES);
    }

    public void stop() {
        scheduler.shutdown();
    }
}