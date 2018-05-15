package com.inttra.mercury.booking.util;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.Getter;
import org.joda.time.DateTime;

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
        List<Long> ids = uniqueIdDao.findAll().stream()
                .map(UniqueId::getId)
                .collect(Collectors.toList());

        while(ids.contains(randomId)) {
            Random random = new Random();
            randomId = random.nextInt(255) + 1L;
        }
        Long currentDateTime = System.currentTimeMillis()/1000L;
        uniqueIdDao.save(new UniqueId(randomId, currentDateTime, calcExpiresOn(currentDateTime)));
        //System.out.println(randomId);
    }

    private void startScheduler() {
        // 1 day delay for first time and 1 day repetition after that
        timer.scheduleAtFixedRate(timerTask, 1000*60*60*24, 1000*60*60*24);
    }

    /**
     * Compute a 400 day expiry date from the given instant.
     */
    private static final Long calcExpiresOn(Long currentDateTime) {
        Long expiresOn = currentDateTime + TimeUnit.DAYS.toSeconds(1);
        return expiresOn;
    }
}