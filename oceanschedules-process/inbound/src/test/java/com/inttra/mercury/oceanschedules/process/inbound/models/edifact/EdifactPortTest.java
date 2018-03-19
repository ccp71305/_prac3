package com.inttra.mercury.oceanschedules.process.inbound.models.edifact;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class EdifactPortTest {
    private EdifactPort edifactPort;

    @Before
    public void setUp() throws Exception {
        edifactPort = new EdifactPort();
        List<EdifactDate> dates = new ArrayList<>();
        dates.add(new EdifactDate());
        edifactPort.setDates(dates);

        edifactPort.setName("A");
        edifactPort.setPortTypeId("B");
        edifactPort.setUnLocCode("C");
    }

    @Test
    public void setPortTypeId() {
        edifactPort.setPortTypeId("1");
        assertEquals(edifactPort.getPortTypeId(), "1");
    }

    @Test
    public void setUnLocCode() {
        edifactPort.setUnLocCode("1");
        assertEquals(edifactPort.getUnLocCode(), "1");
    }

    @Test
    public void setName() {
        edifactPort.setName("1");
        assertEquals(edifactPort.getName(), "1");
    }

    @Test
    public void setDates() {
        List<EdifactDate> dates = new ArrayList<>();
        dates.add(new EdifactDate());
        dates.add(new EdifactDate());
        edifactPort.setDates(dates);
        assertEquals(edifactPort.getDates().size(), 2);
    }

    @Test
    public void getPortTypeId() {
        assertEquals(edifactPort.getPortTypeId(), "B");
    }

    @Test
    public void getUnLocCode() {
        assertEquals(edifactPort.getUnLocCode(), "C");
    }

    @Test
    public void getName() {
        assertEquals(edifactPort.getName(), "A");
    }

    @Test
    public void getDates() {
        assertEquals(edifactPort.getDates().size(), 1);
    }
}