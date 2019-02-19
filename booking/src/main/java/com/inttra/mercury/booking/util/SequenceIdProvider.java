package com.inttra.mercury.booking.util;

import com.google.inject.Inject;

import java.util.concurrent.atomic.AtomicLong;

public class SequenceIdProvider {
    private AtomicLong counter = new AtomicLong(0);
    private SequenceIdGenerator sequenceIdGenerator;
    private Long startValue;
    // exit counter loop 1 iteration before range expires
    private final long COUNTER_UPPERBOUND = SequenceIdGenerator.getINCREMENT_RANGE() - 1L;

    @Inject
    public SequenceIdProvider(SequenceIdGenerator sequenceIdGenerator) {
        this.sequenceIdGenerator = sequenceIdGenerator;
        this.startValue = sequenceIdGenerator.getNextSequence();
    }

    public String getSequenceId() {
        long c = counter.updateAndGet(x -> {
            if (x == COUNTER_UPPERBOUND) {
                sequenceIdGenerator.generateSequenceId();
                startValue = sequenceIdGenerator.getNextSequence();
                return 0L;
            } else {
                return x + 1;
            }
        });
        return String.valueOf(startValue + c);
    }
}
