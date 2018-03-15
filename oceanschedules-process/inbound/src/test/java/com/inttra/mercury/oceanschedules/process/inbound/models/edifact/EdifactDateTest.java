package com.inttra.mercury.oceanschedules.process.inbound.models.edifact;

import com.inttra.mercury.oceanschedules.process.inbound.models.ansi.AnsiDate;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class EdifactDateTest {
    private EdifactDate edifactDate;

    @Before
    public void setUp() throws Exception {
        edifactDate = new EdifactDate();
        edifactDate.setDateType("A");
        edifactDate.setDateValue("B");
        edifactDate.setDateFormatId("C");
    }

    @Test
    public void setDateFormatId() {
        edifactDate.setDateFormatId("1");
        assertEquals(edifactDate.getDateFormatId(), "1");
    }

    @Test
    public void setDateType() {
        edifactDate.setDateType("1");
        assertEquals(edifactDate.getDateType(), "1");
    }

    @Test
    public void setDateValue() {
        edifactDate.setDateValue("1");
        assertEquals(edifactDate.getDateValue(), "1");
    }

    @Test
    public void getDateFormatId() {
        assertEquals(edifactDate.getDateFormatId(), "C");
    }

    @Test
    public void getDateType() {
        assertEquals(edifactDate.getDateType(), "A");
    }

    @Test
    public void getDateValue() {
        assertEquals(edifactDate.getDateValue(), "B");
    }
}