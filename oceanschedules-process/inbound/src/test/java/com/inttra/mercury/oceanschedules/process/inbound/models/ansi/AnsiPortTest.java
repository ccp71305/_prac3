package com.inttra.mercury.oceanschedules.process.inbound.models.ansi;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class AnsiPortTest {
    private AnsiPort ansiPort;

    @Before
    public void setUp() throws Exception {
        ansiPort = new AnsiPort();
        ansiPort.setCountryCode("A");

        List<AnsiDate> dates = new ArrayList<>();
        AnsiDate ansiDate = new AnsiDate();
        ansiDate.setDateValue("1");
        ansiDate.setDateType("2");
        dates.add(ansiDate);
        ansiPort.setDates(dates);

        ansiPort.setName("C");
        ansiPort.setPortTypeId("D");
        ansiPort.setUnLocCode("E");
    }

    @Test
    public void setPortTypeId() {
        ansiPort.setPortTypeId("AA");
        assertEquals(ansiPort.getPortTypeId(), "AA");
    }

    @Test
    public void setUnLocCode() {
        ansiPort.setUnLocCode("AA");
        assertEquals(ansiPort.getUnLocCode(), "AA");
    }

    @Test
    public void setName() {
        ansiPort.setName("AA");
        assertEquals(ansiPort.getName(), "AA");
    }

    @Test
    public void setCountryCode() {
        ansiPort.setCountryCode("AA");
        assertEquals(ansiPort.getCountryCode(), "AA");
    }

    @Test
    public void setDates() {
        List<AnsiDate> dates = new ArrayList<>();
        AnsiDate ansiDate = new AnsiDate();
        ansiDate.setDateValue("1");
        ansiDate.setDateType("2");
        dates.add(ansiDate);
        ansiPort.setDates(dates);
        assertEquals(ansiPort.getDates().size(), 1);

    }

    @Test
    public void getPortTypeId() {
        assertEquals(ansiPort.getPortTypeId(), "D");
    }

    @Test
    public void getUnLocCode() {
        assertEquals(ansiPort.getUnLocCode(), "E");
    }

    @Test
    public void getName() {
        assertEquals(ansiPort.getName(), "C");
    }

    @Test
    public void getCountryCode() {
        assertEquals(ansiPort.getCountryCode(), "A");
    }

    @Test
    public void getDates() {
        assertEquals(ansiPort.getDates().size(), 1);
    }
}