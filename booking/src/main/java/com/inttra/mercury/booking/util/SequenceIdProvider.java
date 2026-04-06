package com.inttra.mercury.booking.util;

import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

@Singleton
@Slf4j
public class SequenceIdProvider {
    private static final long INCREMENT_RANGE = 1000L;
    private static final int MAX_RETRIES = 10;
    private static final long SEED_VALUE = 2 * 1000 * 1000 * 1000L;

    private SequenceIdDao sequenceIdDao;
    private int retry = 0;
    private long currentValue;
    private long upperBound;

    @Inject
    public SequenceIdProvider(SequenceIdDao sequenceIdDao) {
        this.sequenceIdDao = sequenceIdDao;
        this.currentValue = nextLowerBound();
        this.upperBound = currentValue + INCREMENT_RANGE - 1L;
    }

    synchronized String nextSequenceId() {
        if (currentValue >= upperBound) {
            currentValue = nextLowerBound();
            upperBound = currentValue + INCREMENT_RANGE - 1L;
            log.info("Upper bound is set to {}", upperBound);
        } else {
            currentValue += 1;
        }
        return String.valueOf(currentValue);
    }

    private Long nextLowerBound() {
        List<SequenceId> existingIds = new ArrayList<>(sequenceIdDao.findAllWithReadConsistency());
        SequenceId sequenceId = new SequenceId();
        sequenceId.setKeyId("SequenceId");
        sequenceId.setId(SEED_VALUE);

        if (!existingIds.isEmpty()) {
            if (existingIds.size() > 1) {
                log.error("SequenceId generation failed!");
                throw new RuntimeException("More than one sequence range found!");
            }
            sequenceId = existingIds.get(0);
        }
        sequenceId.setId(sequenceId.getId() + INCREMENT_RANGE);
        try {
            sequenceIdDao.save(sequenceId);
            log.info("Saved sequence Range: " + sequenceId);
            retry = 0;
        } catch (ConditionalCheckFailedException ccfe) {
            if (retry < MAX_RETRIES) {
                retry++;
                log.info("Retrying :  " + retry);
                return nextLowerBound();
            } else {
                throw ConditionalCheckFailedException.builder().message("Failed to generate sequence Id after 10 re-tries!").build();
            }
        }
        return sequenceId.getId();
    }

}
