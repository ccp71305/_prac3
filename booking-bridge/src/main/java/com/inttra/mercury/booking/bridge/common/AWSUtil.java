package com.inttra.mercury.booking.bridge.common;

import com.amazonaws.SdkClientException;

import java.io.IOException;

import static com.amazonaws.retry.RetryUtils.isClockSkewError;
import static com.amazonaws.retry.RetryUtils.isRetryableServiceException;

/**
 *
 */
public class AWSUtil {

    public static boolean isRetryable(SdkClientException ex) {
        return isRetryableServiceException(ex) ||
                isClockSkewError(ex) ||
                IOException.class.isInstance(ex.getCause());
    }
}
