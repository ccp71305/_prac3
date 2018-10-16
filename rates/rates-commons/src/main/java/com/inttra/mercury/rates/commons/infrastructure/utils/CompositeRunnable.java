package com.inttra.mercury.rates.commons.infrastructure.utils;

public class CompositeRunnable implements Runnable {
    private final Runnable[] runnables;

    public CompositeRunnable(Runnable... runnables) {
        this.runnables = runnables;
    }

    @Override
    public void run() {
        for (Runnable runnable : runnables) {
            runnable.run();
        }
    }
}
