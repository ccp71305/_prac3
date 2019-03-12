package com.inttra.mercury.booking.util;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

@Singleton
@Slf4j
public class SequenceIdProvider {
    private LowerBoundGenerator lowerBoundGenerator;
    private long currentValue;
    private long upperBound;

    @Inject
    public SequenceIdProvider(LowerBoundGenerator lowerBoundGenerator) {
        this.lowerBoundGenerator = lowerBoundGenerator;
        this.currentValue = lowerBoundGenerator.increaseLowerBound();
        this.upperBound = currentValue + LowerBoundGenerator.INCREMENT_RANGE - 1L;
    }

    synchronized String nextSequenceId() {
        if (currentValue >= upperBound) {
            currentValue = lowerBoundGenerator.increaseLowerBound();
            upperBound = currentValue + LowerBoundGenerator.INCREMENT_RANGE - 1L;
            log.info("Upper bound is set to {}", upperBound);
        }
        currentValue += 1;
        return String.valueOf(currentValue);
    }

}
