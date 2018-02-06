package com.inttra.mercury.oceanschedules.process.commons.externalwrapper;

import com.github.rholder.retry.Attempt;
import com.github.rholder.retry.RetryListener;
import com.github.rholder.retry.Retryer;
import com.github.rholder.retry.RetryerBuilder;
import com.github.rholder.retry.StopStrategies;
import com.github.rholder.retry.StopStrategy;
import com.github.rholder.retry.WaitStrategies;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static com.inttra.mercury.oceanschedules.process.commons.externalwrapper.Throwables.unwrap;

@Slf4j
public class ExternalCallWrapperFactory<T> {

    public ExternalCallWrapper<T> createRetryer(ExternalCallSettings settings) {
        final RetryListener listener = createRetryListener(settings.getTargetName());

        RetryerBuilder<T> retryerBuilder = RetryerBuilder.<T>newBuilder()
                .withWaitStrategy(WaitStrategies.exponentialWait(100, Integer.MAX_VALUE, TimeUnit.MILLISECONDS))
                .withStopStrategy(prepareStopStrategy(settings.getMaxAttempts(), settings.getExecutionTimeout()))
                .withRetryListener(listener);

        retryerBuilder.retryIfException(throwable -> isRetryable(settings.getRetryableExceptions(), throwable));

        Retryer<T> retryer = retryerBuilder.build();
        return new ExternalCallWrapper<>(retryer, settings);
    }

    private boolean isRetryable(Class<? extends Throwable>[] retryableExceptions, Throwable throwable) {
        Throwable cause = unwrap(throwable);
        return Arrays.stream(retryableExceptions).anyMatch((retryable) -> retryable.isInstance(cause));
    }

    private MixedStopStrategy prepareStopStrategy(Integer maxAttempts, Integer executionTimeout) {
        List<StopStrategy> stopStrategies = new ArrayList<>();

        if (maxAttempts > 0) {
            stopStrategies.add(StopStrategies.stopAfterAttempt(maxAttempts));
        }
        if (executionTimeout > 0) {
            stopStrategies.add(StopStrategies.stopAfterDelay(executionTimeout, TimeUnit.MILLISECONDS));
        }

        return MixedStopStrategy.of(stopStrategies);
    }

    private RetryListener createRetryListener(String targetName) {
        return new RetryListener() {
            @Override
            public <V> void onRetry(Attempt<V> attempt) {
                if (attempt.hasException()) {
                    log.error(String.format("Failed calling %s, attempt #%s", targetName, attempt.getAttemptNumber()), attempt.getExceptionCause());
                }
            }
        };
    }
}
