package com.inttra.mercury.oceanschedules.process.commons.externalwrapper;

import com.github.rholder.retry.Attempt;
import com.github.rholder.retry.StopStrategy;

import java.util.List;


public class MixedStopStrategy implements StopStrategy {

    private final List<StopStrategy> stopStrategies;

    private MixedStopStrategy(List<StopStrategy> stopStrategies) {
        this.stopStrategies = stopStrategies;
    }

    public static MixedStopStrategy of(List<StopStrategy> stopStrategies) {
        return new MixedStopStrategy(stopStrategies);
    }


    @Override
    public boolean shouldStop(Attempt failedAttempt) {
        for (StopStrategy stopStrategy : stopStrategies) {
            if (stopStrategy.shouldStop(failedAttempt)) {
                return true;
            }
        }
        return false;
    }
}
