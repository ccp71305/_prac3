package com.inttra.mercury.booking.util;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.Getter;

import java.util.concurrent.atomic.AtomicLong;

@Singleton
public class SequenceIdProvider {
    private SequenceIdGenerator sequenceIdGenerator;
    private AtomicLong currentValue;
    private long upperBound;

    @Inject
    public SequenceIdProvider(SequenceIdGenerator sequenceIdGenerator) {
        this.sequenceIdGenerator = sequenceIdGenerator;
        this.currentValue = new AtomicLong(sequenceIdGenerator.generateSequenceId());
        this.upperBound = currentValue.get() + SequenceIdGenerator.getINCREMENT_RANGE() - 1L;
    }

    String getSequenceId() {

        if (currentValue.get() == upperBound) {
            updateRange();
        }
        return String.valueOf(currentValue.incrementAndGet());
    }

    private synchronized void updateRange() {
        if (currentValue.get() == upperBound) {
            currentValue.set(sequenceIdGenerator.generateSequenceId());
            upperBound = currentValue.get() + SequenceIdGenerator.getINCREMENT_RANGE() - 1L;
        }
    }

}
