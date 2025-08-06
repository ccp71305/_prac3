package com.inttra.mercury.booking.common;

import com.amazonaws.SdkClientException;
import com.amazonaws.retry.RetryUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;

public class AWSUtilTest {
    
    @Test
    public void testIsRetryableWithRetryableServiceException() {
        try (MockedStatic<RetryUtils> retryUtils = mockStatic(RetryUtils.class)) {
            SdkClientException mockException = mock(SdkClientException.class);

            // Simulate the static method behavior
            retryUtils.when(() -> RetryUtils.isRetryableServiceException(mockException)).thenReturn(true);

            // Call the method under test
            boolean result = AWSUtil.isRetryable(mockException);

            // Verify the static method was called
            retryUtils.verify(() -> RetryUtils.isRetryableServiceException(mockException));

            // Assert the result
            Assertions.assertTrue(result);
        }
       
    }


    @Test
    public void testIsRetryableWithClockSkewError() {

        try (MockedStatic<RetryUtils> retryUtils = mockStatic(RetryUtils.class)) {
            SdkClientException mockException = mock(SdkClientException.class);

            // Simulate the static method behavior
            retryUtils.when(() -> RetryUtils.isRetryableServiceException(mockException)).thenReturn(false);
            retryUtils.when(() -> RetryUtils.isClockSkewError(mockException)).thenReturn(true);

            // Call the method under test
            boolean result = AWSUtil.isRetryable(mockException);

            // Verify the static method was called
            retryUtils.verify(() -> RetryUtils.isClockSkewError(mockException));

            // Assert the result
            Assertions.assertTrue(result);
        }
    }

    @Test
    public void testIsRetryableWithIOExceptionCause() {
        IOException ioException = new IOException("IO error");
        SdkClientException mockException = new SdkClientException("Wrapped exception", ioException);

        assertTrue(AWSUtil.isRetryable(mockException));
    }

    @Test
    public void testIsRetryableWithNonRetryableException() {

        try (MockedStatic<RetryUtils> retryUtils = mockStatic(RetryUtils.class)) {
            SdkClientException mockException = mock(SdkClientException.class);

            // Simulate the static method behavior
            retryUtils.when(() -> RetryUtils.isRetryableServiceException(mockException)).thenReturn(false);
            retryUtils.when(() -> RetryUtils.isClockSkewError(mockException)).thenReturn(false);

            // Call the method under test
            boolean result = AWSUtil.isRetryable(mockException);
            // Assert the result
            Assertions.assertFalse(result);
        }
    }
}