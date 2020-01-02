package com.inttra.mercury.shippinginstruction.lambda;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Function;

/**
 * Execute a function, retrying up to a specific number of times if an
 * exception is raised, pausing for 2**N seconds between failed executions.
 */
public class Retry<T, U> implements Function<T, U> {

    static Logger logger = LoggerFactory.getLogger(Retry.class);

    private int maxRetries;

    private Function<T, U> func;

    public Retry(int maxRetries, Function<T, U> func) {
        this.maxRetries = maxRetries;
        this.func = func;
    }

    @Override
    public U apply(T t) {
        for (int i = 0; i < maxRetries; i++) {
            try {
                return func.apply(t);
            } catch (Exception e) {
                long backoff = (long) Math.pow(2, i) * 1000L;
                try {
                    logger.error(String.format("Caught exception, retrying in %d ms: %s", backoff, e.getMessage()), e);
                    Thread.sleep(backoff);
                } catch (InterruptedException ie) {
                    logger.info("Interrupted, resuming");
                }
            }
        }
        throw new IllegalStateException(String.format("Failed to execute after %d retries, giving up", maxRetries));
    }
}
