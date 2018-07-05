package com.inttra.mercury.cam.core;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ExceptionLoggedRunnable implements Runnable {
    private final Runnable runnable;

    public ExceptionLoggedRunnable(Runnable runnable) {
        this.runnable = runnable;
    }

    @Override
    public void run() {
        try {
            runnable.run();
        } catch (Throwable e) {
            log.error("Async call finished with exception", e);
            throw e;
        }
    }
}
