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
public class TaskIdCheck {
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
    public TaskIdCheck(UniqueIdDao uniqueIdDao) {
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

        uniqueIdDao.save(new UniqueId(randomId, DateTime.now().toString()));
        System.out.println(randomId);
    }

    private void startScheduler() {
        // 30 sec delay for first time and 30 sec repetition after that
        timer.scheduleAtFixedRate(timerTask, 1000*30, 1000*30);
    }
}