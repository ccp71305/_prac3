package com.inttra.mercury.booking.util;

import com.google.inject.Inject;
import com.google.inject.Singleton;

import java.util.concurrent.atomic.AtomicLong;

@Singleton
public class SequenceIdProvider {
    private SequenceIdGenerator sequenceIdGenerator;
    private AtomicLong currentValue;
    // exit counter loop 1 iteration before range expires
    private long upperBound;

    @Inject
    public SequenceIdProvider(SequenceIdGenerator sequenceIdGenerator) {
        this.sequenceIdGenerator = sequenceIdGenerator;
        this.currentValue = new AtomicLong(sequenceIdGenerator.generateSequenceId());
        this.upperBound = currentValue.get() + SequenceIdGenerator.getINCREMENT_RANGE() - 1L;
    }

    public String getSequenceId() {

        if (currentValue.get() == upperBound) {
            System.out.println("calling update Range" + upperBound);
            updateRange();
        }
        return String.valueOf(currentValue.incrementAndGet());
    }

    private synchronized void updateRange() {
        if (currentValue.get() == upperBound) {
            System.out.println("inside  update Range" + upperBound);
            currentValue.set(sequenceIdGenerator.generateSequenceId());
            upperBound = currentValue.get() + SequenceIdGenerator.getINCREMENT_RANGE() - 1L;
        }
    }

}
