package com.inttra.mercury.oceanschedulesloader.config;

import com.inttra.mercury.oceanschedulesloader.TestHelper;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class S3ConfigTest {
    private S3Config s3Config;
    @Before
    public void setUp() throws Exception {
        s3Config = TestHelper.getS3Config();
    }

    @Test
    public void testIsInvalidFalse() throws Exception {
        assertFalse("All required field are provided", s3Config.isInvalid());
    }

    @Test
    public void testIsInvalidTrue() throws Exception {
        s3Config.setS3CarrierExcludeObjectName("");
        assertTrue("Missing at least one field", s3Config.isInvalid());
    }
}