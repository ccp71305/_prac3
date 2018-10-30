package com.inttra.mercury.rates.commons.infrastructure.utils;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ExceptionSwallowingRunnable implements Runnable {
    private final Runnable runnable;

    public ExceptionSwallowingRunnable(Runnable runnable) {
        this.runnable = runnable;
    }

    @Override
    public void run() {
        try {
            runnable.run();
        } catch (Exception ex) {
            log.error("Exception occurred in runnable. Not throwing it any further.", ex);
        }
    }
}
