package com.inttra.mercury.visibility.externalwrapper;

import lombok.Builder;
import lombok.Getter;


@Builder
@Getter
public class ExternalCallSettings {
    private final String hystrixCommandKey;
    private final String hystrixGroupKey;
    private final Class<? extends Throwable>[] retryableExceptions;
    private final int maxAttempts;
    private final int executionTimeout;
    private final boolean recoverable;
    private final Class<? extends Throwable>[] ignorableExceptions;

    public String getTargetName() {
        return String.format("%s#%s", hystrixGroupKey, hystrixCommandKey);
    }
}
