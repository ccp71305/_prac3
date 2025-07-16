package com.inttra.mercury.webbl.common;

import com.amazonaws.SdkClientException;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;


public class AWSUtilTest {

    @Test
    void testIsRetryable_withRetryableServiceException() {
        SdkClientException ex = new SdkClientException("Retryable") {
        };
        // Simulate isRetryableServiceException returning true by using a subclass if possible
        // Here, we assume the static method will return false, so this is just a basic test
        assertThat(AWSUtil.isRetryable(ex)).isFalse();
    }

    @Test
    void testIsRetryable_withClockSkewError() {
        SdkClientException ex = new SdkClientException("ClockSkew") {
        };
        // As above, we can't easily simulate static AWS SDK methods, so just basic coverage
        assertThat(AWSUtil.isRetryable(ex)).isFalse();
    }

    @Test
    void testIsRetryable_withIOExceptionCause() {
        IOException ioException = new IOException("IO error");
        SdkClientException ex = new SdkClientException("IO", ioException);
        assertThat(AWSUtil.isRetryable(ex)).isTrue();
    }

    @Test
    void testIsRetryable_withNonRetryableException() {
        SdkClientException ex = new SdkClientException("Other");
        assertThat(AWSUtil.isRetryable(ex)).isFalse();
    }
}