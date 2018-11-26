package com.inttra.mercury.rates.commons.infrastructure.retryer;

import com.github.rholder.retry.Attempt;
import com.github.rholder.retry.RetryListener;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class LoggingRetryListener implements RetryListener {
    private final String errorMessage;

    public LoggingRetryListener(String errorMessage) {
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
