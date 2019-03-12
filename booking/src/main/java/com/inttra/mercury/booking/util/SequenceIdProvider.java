package com.inttra.mercury.booking.util;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

@Singleton
@Slf4j
public class SequenceIdProvider {
    private UpperBoundGenerator upperBoundGenerator;
    private long currentValue;
    private long upperBound;

    @Inject
    public SequenceIdProvider(UpperBoundGenerator upperBoundGenerator) {
        this.upperBoundGenerator = upperBoundGenerator;
        this.currentValue = upperBoundGenerator.increaseUpperBound();
        this.upperBound = currentValue + UpperBoundGenerator.INCREMENT_RANGE - 1L;
    }

    synchronized String nextSequenceId() {
        if (currentValue >= upperBound) {
            currentValue = upperBoundGenerator.increaseUpperBound();
            upperBound = currentValue + UpperBoundGenerator.INCREMENT_RANGE - 1L;
            log.info("Upper bound is set to {}", upperBound);
        }
        currentValue += 1;
        return String.valueOf(currentValue);
    }

}
