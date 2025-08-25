package com.inttra.mercury.oceanschedules.collector.client.throttling;

import com.inttra.mercury.oceanschedules.collector.config.ThrottlingConfig;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
public class TokenBucket {

    private final AtomicInteger tokenCount;
    private final TimeUnit timeUnit;
    private final int interval;
    private final ThrottlingConfig throttlingConfig;
    private ScheduledExecutorService refillExecutor;


    public TokenBucket(ThrottlingConfig throttlingConfig) {
        this.throttlingConfig = throttlingConfig;
        tokenCount = new AtomicInteger(throttlingConfig.getTokenCount());
        this.timeUnit = TimeUnit.valueOf(throttlingConfig.getTimeUnit());
        this.interval = throttlingConfig.getInterval();
        this.startRefillThread(this);
    }


    public void startRefillThread(TokenBucket tokenBucket) {
        log.info("Starting Token Refill Thread for service with config {}", throttlingConfig);
        refillExecutor = Executors.newScheduledThreadPool(1);
        refillExecutor.scheduleAtFixedRate(new Runnable() {
            public void run() {
                tokenBucket.refillTokens(throttlingConfig.getTokenCount());
            }
        }, interval, interval, timeUnit);

    }

    public void stopRefillThread() {
        if (refillExecutor != null && !refillExecutor.isShutdown()) {
            log.info("Stopping Token  Refill Thread for service with config {}", throttlingConfig);
            refillExecutor.shutdown();
        }
    }

    synchronized public boolean acquireLock() {
        if (tokenCount.get() >= 1) {
            tokenCount.getAndDecrement();
            return true;
        } else {
            try {
                Thread.sleep(75);
                return acquireLock();
            } catch (InterruptedException e) {
                log.error("Interrupted while waiting for token", e);
            }
        }
        return false;
    }

    public void refillTokens(int tokenCount) {
        this.tokenCount.set(tokenCount);

    }

}
