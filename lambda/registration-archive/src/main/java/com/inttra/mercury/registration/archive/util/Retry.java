package com.inttra.mercury.registration.archive.util;

import lombok.extern.slf4j.Slf4j;

import java.util.function.Function;

/**
 * Execute a function, retrying up to a specific number of times if an
 * exception is raised, pausing for 2**N seconds between failed executions.
 */

@Slf4j
public class Retry<T, U> implements Function<T, U> {

    private int maxRetries;

    private Function<T, U> func;

    public Retry(int maxRetries, Function<T, U> func) {
        this.maxRetries = maxRetries;
        this.func = func;
    }

    @Override
    public U apply(T t) {
        Exception lastException = null;
        for (int i = 0; i < maxRetries; i++) {
            try {
                return func.apply(t);
            }
            catch (Exception e) {
                long backoff = (long)Math.pow(2, i) * 1000L;
                try {
                    log.error(String.format("Caught exception, retrying in %d ms: %s", backoff, e.getMessage()), e);
                    lastException = e;
                    Thread.sleep(backoff);
                }
                catch (InterruptedException ie) {
                    log.info("Interrupted, resuming");
                }
            }
        }
        throw new IllegalStateException(String.format("Failed to execute after %d retries, giving up", maxRetries), lastException);
    }
}
