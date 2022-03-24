package com.inttra.mercury.oceanschedules.process.outbound.service;

import org.junit.Test;

import static org.junit.Assert.assertNull;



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