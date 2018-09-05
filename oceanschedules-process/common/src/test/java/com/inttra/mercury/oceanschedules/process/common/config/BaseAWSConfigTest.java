package com.inttra.mercury.oceanschedules.process.common.config;


import mockit.Deencapsulation;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class BaseAWSConfigTest {
    private BaseAWSConfig config = new BaseAWSConfig();

    @Test
    public void testSetInQueueUrl() {
        String expectedValue = "inQueueUrl";
        assertEquals(expectedValue, set(config, expectedValue, expectedValue));
    }
    @Test
    public void testGetInQueueUrl() {
        String expectedValue = "inQueueUrl";
        assertEquals(expectedValue, get(config, expectedValue, expectedValue));
    }

    @Test
    public void testSetWaitTimeSeconds() {
        String fieldName = "waitTimeSeconds";
        Integer expectedValue = 1;
        assertEquals(expectedValue, set(config, fieldName, expectedValue));
    }
    @Test
    public void testGetWaitTimeSeconds() {
        String fieldName = "waitTimeSeconds";
        Integer expectedValue = 1;
        assertEquals(expectedValue, get(config, fieldName, expectedValue));
    }

    @Test
    public void testSetMaxNumberOfMessages() {
        String fieldName = "maxNumberOfMessages";
        Integer expectedValue = 1;
        assertEquals(expectedValue, set(config, fieldName, expectedValue));
    }
    @Test
    public void testGetMaxNumberOfMessages() {
        String fieldName = "maxNumberOfMessages";
        Integer expectedValue = 1;
        assertEquals(expectedValue, get(config, fieldName, expectedValue));
    }

    @Test
    public void testSetExitOnEmptyQueue() {
        String fieldName = "exitOnEmptyQueue";
        Boolean expectedValue = true;
        assertEquals(expectedValue, get(config, fieldName, expectedValue));
    }

    @Test
    public void testGetExitOnEmptyQueue() {
        String fieldName = "exitOnEmptyQueue";
        Boolean expectedValue = false;
        assertEquals(expectedValue, get(config, fieldName, expectedValue));
    }

    @Test
    public void testSetComponentName() {
        String expectedValue = "componentName";
        assertEquals(expectedValue, set(config, expectedValue, expectedValue));
    }
    @Test
    public void testGetComponentName() {
        String expectedValue = "componentName";
        assertEquals(expectedValue, get(config, expectedValue, expectedValue));
    }

    private Object get(Object testObject, String fieldName, Object expectedValue) {
        Deencapsulation.setField(testObject, fieldName, expectedValue);
        String getMethod = "get" + fieldName.substring(0,1).toUpperCase() + fieldName.substring(1);
        return Deencapsulation.invoke(testObject, getMethod);
    }

    private Object set(Object testObject, String fieldName, Object expectedValue) {
        String setMethod = "set" + fieldName.substring(0,1).toUpperCase() + fieldName.substring(1);
        Deencapsulation.invoke(testObject, setMethod, expectedValue);
        return Deencapsulation.getField(testObject, fieldName);
    }

}