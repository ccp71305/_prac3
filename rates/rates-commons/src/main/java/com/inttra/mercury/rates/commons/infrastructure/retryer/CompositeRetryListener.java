package com.inttra.mercury.rates.commons.infrastructure.retryer;

import com.github.rholder.retry.Attempt;
import com.github.rholder.retry.RetryListener;

public class CompositeRetryListener implements RetryListener {
    private final RetryListener[] listeners;

    public CompositeRetryListener(RetryListener... listeners) {
        this.listeners = listeners;
    }

    @Override
    public <V> void onRetry(Attempt<V> attempt) {
        for (RetryListener listener : listeners) {
            listener.onRetry(attempt);
        }
    }
}
