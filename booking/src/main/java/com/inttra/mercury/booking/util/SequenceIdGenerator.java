package com.inttra.mercury.booking.util;

import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Singleton
public class SequenceIdGenerator {
    private static final int MAX_RETRIES = 10;
    private int retry = 0;
    private SequenceIdDao sequenceIdDao;
    private static final Logger logger = LoggerFactory.getLogger(SequenceIdGenerator.class);
    private static final long SEED_VALUE = 2 * 1000 * 1000 * 1000L;

    @Getter
    private static final long INCREMENT_RANGE = 1000L;

    //@Getter
    //private long nextSequence;

    @Inject
    public SequenceIdGenerator (SequenceIdDao sequenceIdDao) {
        this.sequenceIdDao = sequenceIdDao;
        //this.nextSequence = generateSequenceId();
    }

    synchronized Long generateSequenceId() {
        List<SequenceId> existingIds = new ArrayList<>(sequenceIdDao.findAllWithReadConsistency());
        SequenceId sequenceId = new SequenceId();
        sequenceId.setKeyId("SequenceId");
        sequenceId.setId(SEED_VALUE);

        if (!existingIds.isEmpty()) {
            if (existingIds.size() > 1) {
                logger.error("SequenceId generation failed!");
                throw new RuntimeException("More than one sequence range found!");
            }
            sequenceId = existingIds.get(0);
        }
        sequenceId.setId(sequenceId.getId() + INCREMENT_RANGE);
        try {
            sequenceIdDao.save(sequenceId);
            logger.info("Saved sequence Range: " + sequenceId);
            retry = 0;
        } catch (ConditionalCheckFailedException ccfe) {
            if (retry < MAX_RETRIES) {
                retry++;
                logger.info("Retrying :  " + retry);
                generateSequenceId();
            } else {
                retry = 0;
                throw  new ConditionalCheckFailedException("Failed to generate sequence Id after 10 re-tries!");
            }
        }
        return sequenceId.getId();
    }

}
