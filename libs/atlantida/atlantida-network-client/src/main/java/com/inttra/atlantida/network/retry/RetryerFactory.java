package com.inttra.atlantida.network.retry;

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
    private TokenInvalidatingRetryListener tokenInvalidatingListener;

    @Inject
    public RetryerFactory(TokenInvalidatingRetryListener tokenInvalidatingListener) {
        this.tokenInvalidatingListener = tokenInvalidatingListener;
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
                .withRetryListener(new CompositeRetryListener(tokenInvalidatingListener, new LoggingRetryListener(errorMessage)))
                .build();
    }

    public <T> Retryer<T> httpRetryer(String errorMessage) {
        return httpRetryer(errorMessage, x -> false);
    }
}
