package com.inttra.mercury.rates.commons.infrastructure.retryer;

import com.amazonaws.SdkBaseException;

import java.io.IOException;
import java.util.function.Predicate;

import static com.amazonaws.retry.RetryUtils.isClockSkewError;
import static com.amazonaws.retry.RetryUtils.isRetryableServiceException;

public final class RetryablePredicate implements Predicate<SdkBaseException> {
    @Override
    public boolean test(SdkBaseException e) {
        return isRetryable(e);
    }

    public static boolean isRetryable(SdkBaseException e) {
        return isRetryableServiceException(e) ||
                isClockSkewError(e) ||
                IOException.class.isInstance(e.getCause());
    }
}
