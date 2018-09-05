package com.inttra.mercury.oceanschedules.process.staging.config;

import com.inttra.mercury.oceanschedules.process.staging.ModelHelper;
import mockit.integration.junit4.JMockit;
import static org.junit.Assert.assertEquals;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(JMockit.class)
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
