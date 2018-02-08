package com.inttra.mercury.oceanschedules.process.common;

import com.amazonaws.SdkClientException;

import java.io.IOException;

import static com.amazonaws.retry.RetryUtils.isClockSkewError;
import static com.amazonaws.retry.RetryUtils.isRetryableServiceException;
import static com.amazonaws.retry.RetryUtils.isThrottlingException;

/**
 *
 */
public class AWSUtil {

    public static boolean isRetryable(SdkClientException ex) {
        return isRetryableServiceException(ex) ||
                isThrottlingException(ex) ||
                isClockSkewError(ex) ||
                IOException.class.isInstance(ex.getCause());
    }
}
