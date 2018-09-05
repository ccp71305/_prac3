package com.inttra.mercury.oceanschedules.process.inbound.models.ansi;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class AnsiDateTest {
    private AnsiDate ansiDate;

    @Before
    public void setUp() throws Exception {
        ansiDate = new AnsiDate();
        ansiDate.setDateType("A");
        ansiDate.setDateValue("B");
    }


    @Test
    public void getDateType() {
        assertEquals(ansiDate.getDateType(), "A");
    }

    @Test
    public void getDateValue() {
        assertEquals(ansiDate.getDateValue(), "B");
    }

    @Test
    public void setDateType() {
        ansiDate.setDateType("C");
        assertEquals(ansiDate.getDateType(), "C");
    }

    @Test
    public void setDateValue() {
        ansiDate.setDateValue("D");
        assertEquals(ansiDate.getDateValue(), "D");
    }


}