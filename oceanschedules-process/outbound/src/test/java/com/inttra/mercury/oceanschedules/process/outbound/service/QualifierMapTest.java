package com.inttra.mercury.oceanschedules.process.outbound.service;

import mockit.integration.junit4.JMockit;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertNull;


@RunWith(JMockit.class)
public class QualifierMapTest {

    @Test
    public void testGetEdifactLocationQualifierNullValue() {
        String actualValue = QualifierMap.getEdifactLocationQualifier(null);
        assertNull(actualValue);
    }

    @Test
    public void testGetEdifactLocationQualifierUnknownValue() {
        String actualValue = QualifierMap.getEdifactLocationQualifier("unknown:");
        assertNull(actualValue);
    }

    @Test
    public void testGetEdifactLocationQualifierValidValue() {
        String actualValue = QualifierMap.getEdifactLocationQualifier("unknown:");
        assertNull(actualValue);
    }

    @Test
    public void getEdifactDepartureDateQualifier() {
    }

    @Test
    public void getEdifactArrivalDateQualifier() {
    }
}