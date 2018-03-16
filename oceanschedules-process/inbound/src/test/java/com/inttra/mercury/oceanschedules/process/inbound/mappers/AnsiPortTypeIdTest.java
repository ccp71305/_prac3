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
    public void getAttribute() {
        assertEquals(ansiPortTypeId.getAttribute(), "E");
    }

}