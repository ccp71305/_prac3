package com.inttra.mercury.booking.util;

import com.google.inject.Inject;
import com.google.inject.Singleton;

import java.util.Timer;
import java.util.TimerTask;

@Singleton
public class TaskIdTimer {
    private TaskIdCheck taskIdCheck;

    @Inject
    public TaskIdTimer(TaskIdCheck taskIdCheck) {
        this.taskIdCheck = taskIdCheck;
        startTimer();
    }

    Timer timer = new Timer();
    TimerTask timerTask = new TimerTask() {
        @Override
        public void run() {
            taskIdCheck.setTaskId();
        }
    };
    public void startTimer() {
        // 5 minutes repetition
        timer.scheduleAtFixedRate(timerTask, 0, 1000*30);
    }
}
