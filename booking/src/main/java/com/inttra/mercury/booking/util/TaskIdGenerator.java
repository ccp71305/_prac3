package com.inttra.mercury.booking.util;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.Getter;
import org.joda.time.DateTime;

import java.util.List;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;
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
    // dateTime value would be used to calculate TTL (in seconds)
        Long l = System.currentTimeMillis() / 1000L;
        System.out.println(l);
        uniqueIdDao.save(new UniqueId(randomId, System.currentTimeMillis()/1000L));
        //System.out.println(randomId);
    }

    private void startScheduler() {
        // 1 day delay for first time and 1 day repetition after that
        timer.scheduleAtFixedRate(timerTask, 1000*60*60*24, 1000*60*60*24);
    }
}