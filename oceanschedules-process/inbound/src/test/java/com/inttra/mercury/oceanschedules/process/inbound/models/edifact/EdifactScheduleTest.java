package com.inttra.mercury.oceanschedules.process.inbound.models.edifact;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class EdifactScheduleTest {
    private EdifactSchedule edifactSchedule;

    @Before
    public void setUp() throws Exception {
        edifactSchedule = new EdifactSchedule();
        edifactSchedule.setActionType("1");
        edifactSchedule.setConveyanceReferenceNumber("2");
        EdifactDate date = new EdifactDate();
        date.setDateType("3");
        edifactSchedule.setDocumentDate(date);
        edifactSchedule.setInterchangeTimestamp("4");
        edifactSchedule.setLloydsNumber("5");
        edifactSchedule.setScacCode("6");

        List<EdifactPort> ports = new ArrayList<>();
        ports.add(new EdifactPort());
        edifactSchedule.setPorts(ports);

        List<String> serviceNames = new ArrayList<>();
        serviceNames.add("8");
        edifactSchedule.setServiceName(serviceNames);

        edifactSchedule.setTransportModeId("9");
        edifactSchedule.setTransportStageId("10");
        edifactSchedule.setVesselCountryOfOrigin("11");
        edifactSchedule.setVesselName("12");
        edifactSchedule.setVesselOwner("13");

        List<EdifactVoyage> voyages = new ArrayList<>();
        edifactSchedule.setVoyageNumbers(voyages);
    }

    @Test
    public void setInterchangeTimestamp() {
        edifactSchedule.setInterchangeTimestamp("A");
        assertEquals(edifactSchedule.getInterchangeTimestamp(), "A");
    }

    @Test
    public void setActionType() {
        edifactSchedule.setActionType("A");
        assertEquals(edifactSchedule.getActionType(), "A");
    }

    @Test
    public void setDocumentDate() {
        EdifactDate date = new EdifactDate();
        date.setDateType("A");
        edifactSchedule.setDocumentDate(date);
        assertEquals(edifactSchedule.getDocumentDate().getDateType(), "A");
    }

    @Test
    public void setScacCode() {
        edifactSchedule.setScacCode("A");
        assertEquals(edifactSchedule.getScacCode(), "A");
    }

    @Test
    public void setConveyanceReferenceNumber() {
        edifactSchedule.setConveyanceReferenceNumber("A");
        assertEquals(edifactSchedule.getConveyanceReferenceNumber(), "A");
    }

    @Test
    public void setTransportStageId() {
        edifactSchedule.setTransportStageId("A");
        assertEquals(edifactSchedule.getTransportStageId(), "A");
    }

    @Test
    public void setTransportModeId() {
        edifactSchedule.setTransportModeId("A");
        assertEquals(edifactSchedule.getTransportModeId(), "A");
    }

    @Test
    public void setVesselOwner() {
        edifactSchedule.setVesselOwner("A");
        assertEquals(edifactSchedule.getVesselOwner(), "A");
    }

    @Test
    public void setLloydsNumber() {
        edifactSchedule.setLloydsNumber("A");
        assertEquals(edifactSchedule.getLloydsNumber(), "A");
    }

    @Test
    public void setVesselName() {
        edifactSchedule.setVesselName("A");
        assertEquals(edifactSchedule.getVesselName(), "A");
    }

    @Test
    public void setVesselCountryOfOrigin() {
        edifactSchedule.setVesselCountryOfOrigin("A");
        assertEquals(edifactSchedule.getVesselCountryOfOrigin(), "A");
    }

    @Test
    public void setVoyageNumbers() {
        List<EdifactVoyage> voyages = new ArrayList<>();
        voyages.add(new EdifactVoyage());
        edifactSchedule.setVoyageNumbers(voyages);
        assertEquals(edifactSchedule.getVoyageNumbers().size(), 1);
    }

    @Test
    public void setServiceName() {
        List<String> serviceNames = new ArrayList<>();
        edifactSchedule.setServiceName(serviceNames);
        assertEquals(edifactSchedule.getServiceName().size(), 0);
    }

    @Test
    public void setPorts() {
        List<EdifactPort> ports = new ArrayList<>();
        edifactSchedule.setPorts(ports);
        assertEquals(edifactSchedule.getPorts().size(), 0);
    }

    @Test
    public void getInterchangeTimestamp() {
        assertEquals(edifactSchedule.getInterchangeTimestamp(), "4");
    }

    @Test
    public void getActionType() {
        assertEquals(edifactSchedule.getActionType(), "1");
    }

    @Test
    public void getDocumentDate() {
        assertEquals(edifactSchedule.getDocumentDate().getDateType(), "3");
    }

    @Test
    public void getScacCode() {
        assertEquals(edifactSchedule.getScacCode(), "6");
    }

    @Test
    public void getConveyanceReferenceNumber() {
        assertEquals(edifactSchedule.getConveyanceReferenceNumber(), "2");
    }

    @Test
    public void getTransportStageId() {
        assertEquals(edifactSchedule.getTransportStageId(), "10");
    }

    @Test
    public void getTransportModeId() {
        assertEquals(edifactSchedule.getTransportModeId(), "9");
    }

    @Test
    public void getVesselOwner() {
        assertEquals(edifactSchedule.getVesselOwner(), "13");
    }

    @Test
    public void getLloydsNumber() {
        assertEquals(edifactSchedule.getLloydsNumber(), "5");
    }

    @Test
    public void getVesselName() {
        assertEquals(edifactSchedule.getVesselName(), "12");
    }

    @Test
    public void getVesselCountryOfOrigin() {
        assertEquals(edifactSchedule.getVesselCountryOfOrigin(), "11");
    }

    @Test
    public void getVoyageNumbers() {
        assertEquals(edifactSchedule.getVoyageNumbers().size(), 0);
    }

    @Test
    public void getServiceName() {
        assertEquals(edifactSchedule.getServiceName().size(), 1);
    }

    @Test
    public void getPorts() {
        assertEquals(edifactSchedule.getPorts().size(), 1);
    }
}