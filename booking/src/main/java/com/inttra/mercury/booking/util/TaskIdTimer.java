package com.inttra.mercury.booking.util;

import com.google.inject.Inject;
import com.google.inject.Singleton;

import java.util.Timer;
import java.util.TimerTask;

@Singleton
public class TaskIdTimer {
    int milliSecondsPassed = 0;
    private TaskIdCheck taskIdCheck;

    @Inject
    public TaskIdTimer(TaskIdCheck taskIdCheck) {
        this.taskIdCheck = taskIdCheck;
    }

    Timer timer = new Timer();
    TimerTask timerTask = new TimerTask() {
        @Override
        public void run() {
            taskIdCheck.setTaskId();
            milliSecondsPassed++;
            System.out.println("Minutes Passed" + milliSecondsPassed/60000);
        }
    };
    public void startTimer() {
        // 5 minutes repetition
        timer.scheduleAtFixedRate(timerTask, 1, 300000);
    }
}
