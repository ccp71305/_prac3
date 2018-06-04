package com.inttra.mercury.oceanschedules.process.inbound.mappers;

import com.inttra.mercury.oceanschedules.process.inbound.util.ansi.AnsiPortTypeId;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class AnsiCanonicalPortTypeIdTest {

    private AnsiPortTypeId ansiPortTypeId;
    @Before
    public void setUp() throws Exception {
        ansiPortTypeId = AnsiPortTypeId.PLACE_OF_DELIVERY;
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
        AnsiPortTypeId portTypeId = AnsiPortTypeId.valueOf("PLACE_OF_DELIVERY");
        assertEquals(portTypeId, ansiPortTypeId);
    }
}