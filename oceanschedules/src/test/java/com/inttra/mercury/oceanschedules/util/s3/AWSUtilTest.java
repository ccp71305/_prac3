package com.inttra.mercury.oceanschedules.util.s3;

import com.amazonaws.AmazonServiceException;
import com.inttra.mercury.oceanschedules.util.AWSUtil;
import mockit.integration.junit4.JMockit;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(JMockit.class)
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