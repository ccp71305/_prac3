package com.inttra.mercury.oceanschedules.process.inbound.mappers;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class AnsiDateTypeIdTest {
    private AnsiDateTypeId ansiDateTypeId;
    @Before
    public void setUp() throws Exception {
        ansiDateTypeId = AnsiDateTypeId.ACTUAL_ARRIVAL;
    }

    @Test
    public void getAttribute() {
        assertEquals(ansiDateTypeId.getAttribute(), "372");
    }
}