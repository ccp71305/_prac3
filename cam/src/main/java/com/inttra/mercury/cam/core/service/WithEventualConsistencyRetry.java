package com.inttra.mercury.cam.core.service;

import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.github.rholder.retry.Attempt;
import com.github.rholder.retry.RetryException;
import com.github.rholder.retry.RetryListener;
import com.github.rholder.retry.Retryer;
import com.github.rholder.retry.RetryerBuilder;
import com.github.rholder.retry.StopStrategies;
import com.github.rholder.retry.WaitStrategies;
import com.inttra.mercury.cam.core.exceptions.StaleDataException;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

@Slf4j
public class WithEventualConsistencyRetry<S> {

    private final Retryer<S> retryer = RetryerBuilder.<S>newBuilder()
            .retryIfExceptionOfType(StaleDataException.class)
            .retryIfExceptionOfType(ConditionalCheckFailedException.class)
            .withWaitStrategy(WaitStrategies.fibonacciWait(1000, 5, TimeUnit.SECONDS))
            .withStopStrategy(StopStrategies.stopAfterDelay(10, TimeUnit.SECONDS))
            .withRetryListener(new RetryListener() {
                @Override
                public <V> void onRetry(Attempt<V> attempt) {
                    if (attempt.hasException()) {
                        log.error("Conditional check of version has failed. Delay: " + attempt.getDelaySinceFirstAttempt(), attempt.getExceptionCause());
                    }
                }
            })
            .build();

    public S doWithRetry(Callable<S> section) {
        try {
            return retryer.call(section);
        } catch (RetryException e) {
            log.error("Unable to proceed after several attempts.", e);
            throw new EventualConsistencyRetryerException(e);
        } catch (ExecutionException e) {
            log.error("Exception during retry execution.", e);
            throw new EventualConsistencyRetryerException(e);
        }
    }

    public static class EventualConsistencyRetryerException extends RuntimeException {
        EventualConsistencyRetryerException(Throwable cause) {
            super(cause);
        }
    }
}
