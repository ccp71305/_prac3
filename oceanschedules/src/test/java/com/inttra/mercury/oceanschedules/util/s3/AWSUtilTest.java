package com.inttra.mercury.oceanschedules.util.s3;

import com.amazonaws.AmazonServiceException;
import com.inttra.mercury.oceanschedules.util.AWSUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AWSUtilTest {

    @Test
    public void testRecoverableError() {
        AmazonServiceException amazonServiceException = new AmazonServiceException("Mocked error");
        amazonServiceException.setStatusCode(429);
        boolean result = AWSUtil.isRetryable(amazonServiceException);
        assertTrue(result);
    }

    @Test
    public void testNonRecoverableError() {
        AmazonServiceException amazonServiceException = new AmazonServiceException("Mocked error");
        amazonServiceException.setStatusCode(1);

        boolean result = AWSUtil.isRetryable(amazonServiceException);
        assertFalse(result);
    }
}