package com.inttra.mercury.oceanschedules.process.loader.model;

import org.junit.Before;
import org.junit.Test;

import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;

public class PortPairScheduleTest {
    private PortPairSchedule portPairSchedule;
    private String stringValue = "A";
    private Integer intValue = 1;
    private LocalDateTime dtValue = LocalDateTime.now();
    private Boolean bolValue = Boolean.TRUE;

    private String stringValue2 = "B";
    private Integer intValue2 = 2;
    private LocalDateTime dtValue2 = LocalDateTime.now();
    private Boolean bolValue2 = Boolean.FALSE;

    @Before
    public void setUp() throws Exception {
        portPairSchedule = new PortPairSchedule();
        portPairSchedule.setActionType(stringValue);
        portPairSchedule.setAlternateVoyageNumber(stringValue);
        portPairSchedule.setCarrierId(intValue);
        portPairSchedule.setConveyanceReferenceNumber(stringValue);
        portPairSchedule.setDestinationPortActualArrivalIndicator(bolValue);
        portPairSchedule.setDestinationPortActualDepartureIndicator(bolValue);
        portPairSchedule.setDestinationPortArrivalDate(dtValue);
        portPairSchedule.setDestinationPortDepartureDate(dtValue);
        portPairSchedule.setDestinationPortLocationId(intValue);
        portPairSchedule.setDestinationPortName(stringValue);
        portPairSchedule.setDestinationPortType(stringValue);
        portPairSchedule.setDestinationPortUnLocCode(stringValue);
        portPairSchedule.setDocumentTimestamp(dtValue);
        portPairSchedule.setInterchangeTimestamp(dtValue);
        portPairSchedule.setLloydsNumber(stringValue);
        portPairSchedule.setLoadPortActualArrivalIndicator(bolValue);
        portPairSchedule.setLoadPortActualDepartureIndicator(bolValue);
        portPairSchedule.setLoadPortArrivalDate(dtValue);
        portPairSchedule.setLoadPortDepartureDate(dtValue);
        portPairSchedule.setLoadPortLocationId(intValue);
        portPairSchedule.setLoadPortName(stringValue);
        portPairSchedule.setLoadPortType(stringValue);
        portPairSchedule.setLoadPortUnLocCode(stringValue);
        portPairSchedule.setNetworkParticipantId(intValue);
        portPairSchedule.setScacCode(stringValue);
        portPairSchedule.setScheduleId(intValue);
        portPairSchedule.setServiceName(stringValue);
        portPairSchedule.setShortenedScheduleId(intValue);
        portPairSchedule.setVesselName(stringValue);
        portPairSchedule.setVesselOwner(stringValue);
        portPairSchedule.setVoyageNumber(stringValue);
    }

    @Test
    public void getScheduleId() {
        assertEquals(portPairSchedule.getScheduleId(), intValue);
    }

    @Test
    public void getShortenedScheduleId() {
        assertEquals(portPairSchedule.getShortenedScheduleId(), intValue);
    }

    @Test
    public void getInterchangeTimestamp() {
        assertEquals(portPairSchedule.getInterchangeTimestamp(), dtValue);
    }

    @Test
    public void getActionType() {
        assertEquals(portPairSchedule.getActionType(), stringValue);
    }

    @Test
    public void getDocumentTimestamp() {
        assertEquals(portPairSchedule.getDocumentTimestamp(), dtValue);
    }

    @Test
    public void getScacCode() {
        assertEquals(portPairSchedule.getScacCode(), stringValue);
    }

    @Test
    public void getNetworkParticipantId() {
        assertEquals(portPairSchedule.getNetworkParticipantId(), intValue);
    }

    @Test
    public void getCarrierId() {
        assertEquals(portPairSchedule.getCarrierId(), intValue);
    }

    @Test
    public void getConveyanceReferenceNumber() {
        assertEquals(portPairSchedule.getConveyanceReferenceNumber(), stringValue);
    }

    @Test
    public void getVesselOwner() {
        assertEquals(portPairSchedule.getVesselOwner(), stringValue);
    }

    @Test
    public void getLloydsNumber() {
        assertEquals(portPairSchedule.getLloydsNumber(), stringValue);
    }

    @Test
    public void getVesselName() {
        assertEquals(portPairSchedule.getVesselName(), stringValue);
    }

    @Test
    public void getVoyageNumber() {
        assertEquals(portPairSchedule.getVoyageNumber(), stringValue);
    }

    @Test
    public void getAlternateVoyageNumber() {
        assertEquals(portPairSchedule.getAlternateVoyageNumber(), stringValue);
    }

    @Test
    public void getServiceName() {
        assertEquals(portPairSchedule.getServiceName(), stringValue);
    }

    @Test
    public void getLoadPortType() {
        assertEquals(portPairSchedule.getLoadPortType(), stringValue);
    }

    @Test
    public void getLoadPortUnLocCode() {
        assertEquals(portPairSchedule.getLoadPortUnLocCode(), stringValue);
    }

    @Test
    public void getLoadPortLocationId() {
        assertEquals(portPairSchedule.getLoadPortLocationId(), intValue);
    }

    @Test
    public void getLoadPortName() {
        assertEquals(portPairSchedule.getLoadPortName(), stringValue);
    }

    @Test
    public void getLoadPortDepartureDate() {
        assertEquals(portPairSchedule.getLoadPortDepartureDate(), dtValue);
    }

    @Test
    public void getLoadPortActualDepartureIndicator() {
        assertEquals(portPairSchedule.getLoadPortActualDepartureIndicator(), bolValue);
    }

    @Test
    public void getLoadPortArrivalDate() {
        assertEquals(portPairSchedule.getLoadPortArrivalDate(), dtValue);
    }

    @Test
    public void getLoadPortActualArrivalIndicator() {
        assertEquals(portPairSchedule.getLoadPortActualArrivalIndicator(), bolValue);
    }

    @Test
    public void getDestinationPortType() {
        assertEquals(portPairSchedule.getDestinationPortType(), stringValue);
    }

    @Test
    public void getDestinationPortUnLocCode() {
        assertEquals(portPairSchedule.getDestinationPortUnLocCode(), stringValue);
    }

    @Test
    public void getDestinationPortLocationId() {
        assertEquals(portPairSchedule.getDestinationPortLocationId(), intValue);
    }

    @Test
    public void getDestinationPortName() {
        assertEquals(portPairSchedule.getDestinationPortName(), stringValue);
    }

    @Test
    public void getDestinationPortDepartureDate() {
        assertEquals(portPairSchedule.getDestinationPortDepartureDate(), dtValue);
    }

    @Test
    public void getDestinationPortActualDepartureIndicator() {
        assertEquals(portPairSchedule.getDestinationPortActualDepartureIndicator(), bolValue);
    }

    @Test
    public void getDestinationPortArrivalDate() {
        assertEquals(portPairSchedule.getDestinationPortArrivalDate(), dtValue);
    }

    @Test
    public void getDestinationPortActualArrivalIndicator() {
        assertEquals(portPairSchedule.getDestinationPortActualArrivalIndicator(), bolValue);
    }

}