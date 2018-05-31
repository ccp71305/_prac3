package com.inttra.mercury.oceanschedules.process.staging.config;

import com.inttra.mercury.oceanschedules.process.staging.ModelHelper;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class AwsConfigTest {
    private AwsConfig config = new AwsConfig();

    @Test
    public void testSetOsLoaderQueueUrl() {
        String expectedValue = "osLoaderQueueUrl";
        assertEquals(expectedValue, ModelHelper.set(config, expectedValue, expectedValue));
    }
    @Test
    public void testGetOsLoaderQueueUrl() {
        String expectedValue = "osLoaderQueueUrl";
        assertEquals(expectedValue, ModelHelper.get(config, expectedValue, expectedValue));
    }

}