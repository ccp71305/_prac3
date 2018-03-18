package com.inttra.mercury.oceanschedules.process.inbound.mappers;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class AnsiPortTypeIdTest {

    private AnsiPortTypeId ansiPortTypeId;
    @Before
    public void setUp() throws Exception {
        ansiPortTypeId = AnsiPortTypeId.PLOD;
    }

    @Test
    public void testGetAttribute() {
        assertEquals(ansiPortTypeId.getAttribute(), "E");
    }

    @Test
    public void testValues() {
        AnsiPortTypeId[] values = AnsiPortTypeId.values();
        assertEquals(values.length, 4);
    }

    @Test
    public void testValueOf() {
        AnsiPortTypeId portTypeId = AnsiPortTypeId.valueOf("PLOD");
        assertEquals(portTypeId, ansiPortTypeId);
    }
}