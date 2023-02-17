package com.inttra.mercury.booking.util;

import lombok.extern.slf4j.Slf4j;

import java.util.Random;
@Slf4j
public class CappedExponentialBackOff {
    private static Random random;

    static {
        random = new Random();
    }

    public static void backoffWithJitter(int attempts, int maxRetries, int maxDelay, int baseDelay) {
        if (attempts != maxRetries) {
            final double backoff = Math.pow(2, attempts);
            final long delay = (long) Math.min(maxDelay, random.nextInt(1000) + baseDelay * backoff);
            log.info("Sleeping for {} milleseconds, retry attempt is {}", delay, attempts+1);
            try {
                Thread.sleep(delay);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("Interrupted Exception caught during backoff with jitter");
            }
        }
    }

    public static void backoffWithNoJitter(int attempts, int maxRetries, int maxDelay, int baseDelay) {
        if (attempts != maxRetries) {
            final double backoff = Math.pow(2, attempts);
            final long delay = (long) Math.min(maxDelay, baseDelay * backoff);
            log.info("Sleeping for {} milleseconds, retry attempt is {}", delay, attempts+1);
            try {
                Thread.sleep(delay);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("Interrupted Exception caught during backoff with no jitter");
            }
        }
    }
}
