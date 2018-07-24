package com.inttra.mercury.booking.util;

import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.Getter;
import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Singleton
public class TaskIdGenerator {
    private UniqueIdDao uniqueIdDao;
    private static final Logger logger = LoggerFactory.getLogger(TaskIdGenerator.class);

    @Getter
    private  Long randomId = 1L;

    Timer timer = new Timer();

    TimerTask timerTask = new TimerTask() {
        @Override
        public void run() {
            generateTaskId();
        }
    };

    @Inject
    public TaskIdGenerator(UniqueIdDao uniqueIdDao) {
        this.uniqueIdDao = uniqueIdDao;
        generateTaskId();
        startScheduler();
    }

    private void generateTaskId() {
        List<Long> ids = uniqueIdDao.findAllWithReadConsistency().stream()
                .map(UniqueId::getId)
                .collect(Collectors.toList());

        while(ids.contains(randomId)) {
            Random random = new Random();
            // 511 is max and 1 is min. 511 is the largest 9 bits binary number
            randomId = random.nextInt(511) + 1L;
        }
        OffsetDateTime now  = OffsetDateTime.now();
        try {
            uniqueIdDao.saveIfNotExist(new UniqueId(randomId, now, calcExpiresOn(now)));
        } catch (ConditionalCheckFailedException ccfe) {
            logger.warn("Id already exists, generating new ID.");
            generateTaskId();
        }
    }

    private void startScheduler() {
        // 1 day delay for first time and 1 day repetition after that
        timer.scheduleAtFixedRate(timerTask, 1000*60*60*24, 1000*60*60*24);
    }

    /**
     * Compute a 25 hr day expiry date from the given instant.
     */
    private static final Date calcExpiresOn(OffsetDateTime offsetDateTime) {
        return Date.from(offsetDateTime.plusHours(25).toInstant());
    }
}