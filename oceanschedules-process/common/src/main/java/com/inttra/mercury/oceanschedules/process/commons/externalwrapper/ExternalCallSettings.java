package com.inttra.mercury.oceanschedules.process.commons.externalwrapper;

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

    public String getTargetName() {
        return String.format("%s#%s", hystrixGroupKey, hystrixCommandKey);
    }
}
