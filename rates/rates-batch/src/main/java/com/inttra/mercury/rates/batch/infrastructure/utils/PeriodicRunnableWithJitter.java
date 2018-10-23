package com.inttra.mercury.rates.batch.infrastructure.utils;

import java.util.Random;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class PeriodicRunnableWithJitter implements Runnable {
    private final ScheduledExecutorService scheduledExecutorService;
    private final Runnable runnable;
    private final ExecutionDelayCalculator executionDelayCalculator;

    public PeriodicRunnableWithJitter(
            ScheduledExecutorService scheduledExecutorService,
            Runnable runnable,
            int periodInSeconds,
            int maxJitterInSeconds) {
        this.scheduledExecutorService = scheduledExecutorService;
        this.runnable = runnable;
        this.executionDelayCalculator = new ExecutionDelayCalculator(Random::new, periodInSeconds, maxJitterInSeconds);
    }

    @Override
    public void run() {
        try {
            runnable.run();
        } finally {
            schedule();
        }
    }

    public void schedule() {
        long executionDelayInSeconds = executionDelayCalculator.calculateDelayInSeconds();
        scheduledExecutorService.schedule(this, executionDelayInSeconds, TimeUnit.SECONDS);
    }
}
