package com.inttra.mercury.oceanschedules.process.inbound.mappers;

import com.inttra.mercury.oceanschedules.process.inbound.util.asni.AnsiDateTypeId;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class AnsiDateTypeIdTest {
    private AnsiDateTypeId ansiDateTypeId;
    @Before
    public void setUp() throws Exception {
        ansiDateTypeId = AnsiDateTypeId.ACTUAL_ARRIVAL;
    }

    @Test
    public void testGetAttribute() {
        assertEquals(ansiDateTypeId.getAttribute(), "372");
    }

    @Test
    public void testValues() {
        AnsiDateTypeId[] values = AnsiDateTypeId.values();
        assertEquals(values.length, 4);
    }

    @Test
    public void testValueOf() {
        AnsiDateTypeId dateTypeId = AnsiDateTypeId.valueOf("ACTUAL_ARRIVAL");
        assertEquals(dateTypeId, ansiDateTypeId);
    }
}