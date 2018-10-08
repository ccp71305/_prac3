package com.inttra.mercury.rates.commons.infrastructure.retryer;

import com.amazonaws.SdkBaseException;
import com.github.rholder.retry.Attempt;
import com.github.rholder.retry.RetryListener;
import com.github.rholder.retry.Retryer;
import com.github.rholder.retry.RetryerBuilder;
import com.github.rholder.retry.StopStrategies;
import com.github.rholder.retry.WaitStrategies;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

@Slf4j
public final class RetryerFactory {

    public static <T> Retryer<T> httpRetryer(String errorMessage, Predicate<Throwable> retryIfException) {
        return RetryerBuilder.<T>newBuilder()
                .retryIfExceptionOfType(IOException.class)
                .retryIfException(retryIfException::test)
                .retryIfRuntimeException()
                .retryIfResult(Objects::isNull)
                .withWaitStrategy(WaitStrategies.exponentialWait(200, 2, TimeUnit.SECONDS))
                .withStopStrategy(StopStrategies.stopAfterAttempt(3))
                .withRetryListener(new LoggingListener(errorMessage))
                .build();
    }

    public static <T> Retryer<T> httpRetryer(String errorMessage) {
        return httpRetryer(errorMessage, (throwable) -> false);

    }

    public static <T> Retryer<T> sqsRetryer(String errorMessage) {
        RetryablePredicate retryablePredicate = new RetryablePredicate();
        return RetryerBuilder.<T>newBuilder()
                .retryIfException((Throwable ex) ->
                        ex instanceof SdkBaseException && retryablePredicate.test((SdkBaseException) ex))
                .withWaitStrategy(WaitStrategies.exponentialWait(200, 2, TimeUnit.SECONDS))
                .withStopStrategy(StopStrategies.stopAfterAttempt(5))
                .withRetryListener(new LoggingListener(errorMessage))
                .build();
    }

    private static class LoggingListener implements RetryListener {
        private final String errorMessage;

        LoggingListener(String errorMessage) {
            this.errorMessage = errorMessage;
        }

        @Override
        public <V> void onRetry(Attempt<V> attempt) {
            if (attempt.getAttemptNumber() > 1) {
                log.info("Attempt {} with delay {}", attempt.getAttemptNumber(), attempt.getDelaySinceFirstAttempt());
            }
            if (attempt.hasException()) {
                log.error(errorMessage, attempt.getExceptionCause());
            }
        }
    }
}
