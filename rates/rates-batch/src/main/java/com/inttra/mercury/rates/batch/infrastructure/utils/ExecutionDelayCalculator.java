package com.inttra.mercury.rates.batch.infrastructure.utils;

public class ExecutionDelayCalculator {
    private final RandomFactory randomFactory;
    private final int periodInSeconds;
    private final int maxJitterInSeconds;

    public ExecutionDelayCalculator(RandomFactory randomFactory, int periodInSeconds, int maxJitterInSeconds) {
        this.randomFactory = randomFactory;
        this.periodInSeconds = periodInSeconds;
        this.maxJitterInSeconds = maxJitterInSeconds;
    }

    public long calculateDelayInSeconds() {
        double weight = randomFactory.createRandom().nextDouble(); // between 0 and 1
        double updatedWeight = 2 * weight - 1; // between -1 and 1

        double executionDelay = periodInSeconds + maxJitterInSeconds * updatedWeight;
        return Math.round(executionDelay);
    }
}
