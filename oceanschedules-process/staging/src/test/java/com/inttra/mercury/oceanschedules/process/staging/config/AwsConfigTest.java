package com.inttra.mercury.oceanschedules.process.staging.config;

import com.inttra.mercury.oceanschedules.process.staging.ModelHelper;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class AwsConfigTest {
    private AwsConfig config = new AwsConfig();

    @Test
    public void testSetInQueueUrl() {
        String expectedValue = "inQueueUrl";
        assertEquals(expectedValue, ModelHelper.set(config, expectedValue, expectedValue));
    }
    @Test
    public void testGetInQueueUrl() {
        String expectedValue = "inQueueUrl";
        assertEquals(expectedValue, ModelHelper.get(config, expectedValue, expectedValue));
    }

    @Test
    public void testSetWaitTimeSeconds() {
        String fieldName = "waitTimeSeconds";
        Integer expectedValue = 1;
        assertEquals(expectedValue, ModelHelper.set(config, fieldName, expectedValue));
    }
    @Test
    public void testGetWaitTimeSeconds() {
        String fieldName = "waitTimeSeconds";
        Integer expectedValue = 1;
        assertEquals(expectedValue, ModelHelper.get(config, fieldName, expectedValue));
    }

    @Test
    public void testSetMaxNumberOfMessages() {
        String fieldName = "maxNumberOfMessages";
        Integer expectedValue = 1;
        assertEquals(expectedValue, ModelHelper.set(config, fieldName, expectedValue));
    }
    @Test
    public void testGetMaxNumberOfMessages() {
        String fieldName = "maxNumberOfMessages";
        Integer expectedValue = 1;
        assertEquals(expectedValue, ModelHelper.get(config, fieldName, expectedValue));
    }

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

    @Test
    public void testSetExitOnEmptyQueue() {
        String fieldName = "exitOnEmptyQueue";
        Boolean expectedValue = false;
        assertEquals(expectedValue, ModelHelper.set(config, fieldName, expectedValue));
    }
    @Test
    public void testGetExitOnEmptyQueue() {
        String fieldName = "exitOnEmptyQueue";
        Boolean expectedValue = true;
        assertEquals(expectedValue, ModelHelper.get(config, fieldName, expectedValue));
    }
}