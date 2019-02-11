package com.inttra.mercury.booking.util;

import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import java.util.UUID;

@Singleton
public class SequenceIdGenerator {
    private static final int MAX_RETRIES = 10;
    private int counter = 0;
    private SequenceIdDao sequenceIdDao;
    private static final Logger logger = LoggerFactory.getLogger(SequenceIdGenerator.class);
    private static final long SEED_VALUE = 2 * 1000 * 1000 * 1000L;

    @Getter
    private static final long INCREMENT_RANGE = 1000L;

    @Getter
    private long nextSequence;

    private Timer timer = new Timer();
    private TimerTask timerTask = new TimerTask() {
        @Override
        public void run() {
            generateSequenceId();
        }
    };

    @Inject
    public SequenceIdGenerator (SequenceIdDao sequenceIdDao) {
        this.sequenceIdDao = sequenceIdDao;
        this.nextSequence = generateSequenceId();
        startScheduler();
    }

    public Long generateSequenceId() {
        List<SequenceId> existingIds = new ArrayList<>(sequenceIdDao.findAllWithReadConsistency());
        SequenceId sequenceId = new SequenceId();
        sequenceId.setKeyId(UUID.randomUUID().toString());
        sequenceId.setId(SEED_VALUE);

        if (!existingIds.isEmpty()) {
            if (existingIds.size() > 1) {
                logger.error("SequenceId generation failed!");
                return null;
            }
            sequenceId = existingIds.get(0);
        }
        String key = sequenceId.getKeyId();
        this.nextSequence = sequenceId.getId() + INCREMENT_RANGE;
        Long version = sequenceId.getVersion();

        try {
            sequenceIdDao.save(new SequenceId(key, this.nextSequence, version));
        } catch (ConditionalCheckFailedException ccfe) {
            if (counter < MAX_RETRIES) {
                counter++;
                generateSequenceId();
            } else {
                throw  new ConditionalCheckFailedException("Failed to generate sequence Id after 10 re-tries!");
            }
        }
        return nextSequence;
    }

    private void startScheduler() {
        // 1 hr delay for first time and get new range every 1 hr after that
        timer.scheduleAtFixedRate(timerTask, 1000*60*60, 1000*60*60);
    }

}
