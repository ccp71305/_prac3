package com.inttra.mercury.cfast.dashboards.core;

public class CompoundRunnable implements Runnable {
    private final Runnable[] runnables;

    public CompoundRunnable(Runnable... runnables) {
        this.runnables = runnables;
    }

    @Override
    public void run() {
        for (Runnable runnable : runnables) {
            runnable.run();
        }
    }
}