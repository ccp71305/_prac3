package com.inttra.mercury.oceanschedules.process.inbound.models.ansi;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class AnsiScheduleTest {
    private AnsiSchedule ansiSchedule;

    @Before
    public void setUp() throws Exception {
        ansiSchedule = new AnsiSchedule();
        ansiSchedule.setInterchangeTimestamp("1");
        ansiSchedule.setActionType("2");
        ansiSchedule.setScacCode("3");
        ansiSchedule.setConveyanceReferenceNumber("4");
        ansiSchedule.setVesselOwner("5");
        ansiSchedule.setLloydsNumber("6");
        ansiSchedule.setVesselName("7");
        ansiSchedule.setVesselCountryOfOrigin("8");
        ansiSchedule.setVoyageNumber("9");
        ansiSchedule.setAlternateVoyageNumber("10");
        ansiSchedule.setServiceName("11");

        AnsiPort port = new AnsiPort();
        List<AnsiPort> ports = new ArrayList<>();
        ports.add(port);
        port = new AnsiPort();
        ports.add(port);
        ansiSchedule.setPorts(ports);
    }

    @Test
    public void setInterchangeTimestamp() {
        AnsiSchedule ansiSchedule = new AnsiSchedule();
        ansiSchedule.setInterchangeTimestamp("A");
        assertEquals(ansiSchedule.getInterchangeTimestamp(), "A");
    }

    @Test
    public void setActionType() {
        AnsiSchedule ansiSchedule = new AnsiSchedule();
        ansiSchedule.setActionType("A");
        assertEquals(ansiSchedule.getActionType(), "A");
    }

    @Test
    public void setScacCode() {
        AnsiSchedule ansiSchedule = new AnsiSchedule();
        ansiSchedule.setScacCode("A");
        assertEquals(ansiSchedule.getScacCode(), "A");
    }

    @Test
    public void setConveyanceReferenceNumber() {
        AnsiSchedule ansiSchedule = new AnsiSchedule();
        ansiSchedule.setConveyanceReferenceNumber("A");
        assertEquals(ansiSchedule.getConveyanceReferenceNumber(), "A");
    }

    @Test
    public void setVesselOwner() {
        AnsiSchedule ansiSchedule = new AnsiSchedule();
        ansiSchedule.setVesselOwner("A");
        assertEquals(ansiSchedule.getVesselOwner(), "A");
    }

    @Test
    public void setLloydsNumber() {
        AnsiSchedule ansiSchedule = new AnsiSchedule();
        ansiSchedule.setLloydsNumber("A");
        assertEquals(ansiSchedule.getLloydsNumber(), "A");
    }

    @Test
    public void setVesselName() {
        AnsiSchedule ansiSchedule = new AnsiSchedule();
        ansiSchedule.setVesselName("A");
        assertEquals(ansiSchedule.getVesselName(), "A");
    }

    @Test
    public void setVesselCountryOfOrigin() {
        AnsiSchedule ansiSchedule = new AnsiSchedule();
        ansiSchedule.setVesselCountryOfOrigin("A");
        assertEquals(ansiSchedule.getVesselCountryOfOrigin(), "A");
    }

    @Test
    public void setVoyageNumber() {
        AnsiSchedule ansiSchedule = new AnsiSchedule();
        ansiSchedule.setVoyageNumber("A");
        assertEquals(ansiSchedule.getVoyageNumber(), "A");
    }

    @Test
    public void setAlternateVoyageNumber() {
        AnsiSchedule ansiSchedule = new AnsiSchedule();
        ansiSchedule.setAlternateVoyageNumber("A");
        assertEquals(ansiSchedule.getAlternateVoyageNumber(), "A");
    }

    @Test
    public void setServiceName() {
        AnsiSchedule ansiSchedule = new AnsiSchedule();
        ansiSchedule.setServiceName("A");
        assertEquals(ansiSchedule.getServiceName(), "A");
    }

    @Test
    public void setPorts() {
        AnsiPort port = new AnsiPort();
        List<AnsiPort> ports = new ArrayList<>();
        ports.add(port);
        AnsiSchedule ansiSchedule = new AnsiSchedule();
        ansiSchedule.setPorts(ports);
        assertEquals(ansiSchedule.getPorts().size(), 1);
    }

    @Test
    public void getInterchangeTimestamp() {
        assertEquals(ansiSchedule.getInterchangeTimestamp(), "1");
    }

    @Test
    public void getActionType() {
        assertEquals(ansiSchedule.getActionType(), "2");
    }

    @Test
    public void getScacCode() {
        assertEquals(ansiSchedule.getScacCode(), "3");
    }

    @Test
    public void getConveyanceReferenceNumber() {
        assertEquals(ansiSchedule.getConveyanceReferenceNumber(), "4");
    }

    @Test
    public void getVesselOwner() {
        assertEquals(ansiSchedule.getVesselOwner(), "5");
    }

    @Test
    public void getLloydsNumber() {
        assertEquals(ansiSchedule.getLloydsNumber(), "6");
    }

    @Test
    public void getVesselName() {
        assertEquals(ansiSchedule.getVesselName(), "7");
    }

    @Test
    public void getVesselCountryOfOrigin() {
        assertEquals(ansiSchedule.getVesselCountryOfOrigin(), "8");
    }

    @Test
    public void getVoyageNumber() {
        assertEquals(ansiSchedule.getVoyageNumber(), "9");
    }

    @Test
    public void getAlternateVoyageNumber() {
        assertEquals(ansiSchedule.getAlternateVoyageNumber(), "10");
    }

    @Test
    public void getServiceName() {
        assertEquals(ansiSchedule.getServiceName(), "11");
    }

    @Test
    public void getPorts() {
        assertEquals(ansiSchedule.getPorts().size(), 2);
    }
}