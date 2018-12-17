package com.inttra.mercury.rates.commons.infrastructure.retryer;

import com.amazonaws.SdkBaseException;
import com.github.rholder.retry.Retryer;
import com.github.rholder.retry.RetryerBuilder;
import com.github.rholder.retry.StopStrategies;
import com.github.rholder.retry.WaitStrategies;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

@Slf4j
@Singleton
public class RetryerFactory {
    private TokenInvalidatingRetryListener tokenInvalidaingListener;

    @Inject
    public RetryerFactory(TokenInvalidatingRetryListener tokenInvalidaingListener) {
        this.tokenInvalidaingListener = tokenInvalidaingListener;
    }

    public <T> Retryer<T> httpRetryer(String errorMessage,
                                      Predicate<Throwable> retryIfException) {
        return RetryerBuilder.<T>newBuilder()
                .retryIfExceptionOfType(IOException.class)
                .retryIfException(retryIfException::test)
                .retryIfRuntimeException()
                .retryIfResult(Objects::isNull)
                .withWaitStrategy(WaitStrategies.exponentialWait(200, 2, TimeUnit.SECONDS))
                .withStopStrategy(StopStrategies.stopAfterAttempt(3))
                .withRetryListener(new CompositeRetryListener(tokenInvalidaingListener, new LoggingRetryListener(errorMessage)))
                .build();
    }

    public static <T> Retryer<T> httpRetryer(String errorMessage) {
        return RetryerBuilder.<T>newBuilder()
                .retryIfExceptionOfType(IOException.class)
                .retryIfRuntimeException()
                .retryIfResult(Objects::isNull)
                .withWaitStrategy(WaitStrategies.exponentialWait(200, 2, TimeUnit.SECONDS))
                .withStopStrategy(StopStrategies.stopAfterAttempt(3))
                .withRetryListener(new LoggingRetryListener(errorMessage))
                .build();
    }

    public static <T> Retryer<T> sqsRetryer(String errorMessage) {
        RetryablePredicate retryablePredicate = new RetryablePredicate();
        return RetryerBuilder.<T>newBuilder()
                .retryIfException((Throwable ex) ->
                        ex instanceof SdkBaseException && retryablePredicate.test((SdkBaseException) ex))
                .withWaitStrategy(WaitStrategies.exponentialWait(200, 2, TimeUnit.SECONDS))
                .withStopStrategy(StopStrategies.stopAfterAttempt(5))
                .withRetryListener(new LoggingRetryListener(errorMessage))
                .build();
    }
}
