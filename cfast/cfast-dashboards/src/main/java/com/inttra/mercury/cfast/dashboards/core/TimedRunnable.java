package com.inttra.mercury.cfast.dashboards.core;

import com.codahale.metrics.Timer;

public class TimedRunnable implements Runnable {
    private final Runnable runnable;
    private final Timer timer;

    public TimedRunnable(Runnable runnable, Timer timer) {
        this.runnable = runnable;
        this.timer = timer;
    }

    @Override
    public void run() {
        final Timer.Context context = timer.time();
        try {
            runnable.run();
        } finally {
            context.stop();
        }
    }
}
