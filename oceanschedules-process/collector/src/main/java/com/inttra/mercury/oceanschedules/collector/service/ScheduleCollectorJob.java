package com.inttra.mercury.oceanschedules.collector.service;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.collector.config.OceanSchedulesCollectorConfig;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Slf4j
public class ScheduleCollectorJob {
    private final ScheduleCollectorProcessor processor;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private final OceanSchedulesCollectorConfig configuration;
    @Inject
    public ScheduleCollectorJob(ScheduleCollectorProcessor processor,OceanSchedulesCollectorConfig configuration) {
        this.processor = processor;
        this.configuration = configuration;
    }

    public void start() {
        scheduler.scheduleAtFixedRate(() -> {
            try {
                MDC.put("ID",configuration.getExternalServiceDefinition().getName());
                log.info("Starting ScheduleCollectorJob");
                processor.process();
            } catch (Exception e) {
                log.error("Exception in ScheduleCollectorJob", e);
            }
            log.info("ScheduleCollectorJob waiting for next run in {} minutes",configuration.getExternalServiceDefinition().getJobIntervalMinutes());
        }, 0, configuration.getExternalServiceDefinition().getJobIntervalMinutes(), TimeUnit.MINUTES);
    }

    public void stop() {
        scheduler.shutdown();
    }
}