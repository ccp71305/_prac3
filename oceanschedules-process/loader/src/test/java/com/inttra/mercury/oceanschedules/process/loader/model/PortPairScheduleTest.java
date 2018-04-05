package com.inttra.mercury.oceanschedules.process.loader.model;

import com.inttra.mercury.oceanschedules.process.loader.ModelHelper;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDateTime;
import java.time.Month;

import static com.inttra.mercury.oceanschedules.process.loader.ModelHelper.OBJECT_MAPPER;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class PortPairScheduleTest {
    private PortPairSchedule portPairSchedule;
    private String stringValue = "A";
    private Integer intValue = 1;
    private LocalDateTime dateTimeValue = LocalDateTime.now();
    private Boolean bolValue = Boolean.TRUE;


    @Before
    public void setUp() throws Exception {
        portPairSchedule = ModelHelper.createPortPairSchedule(stringValue, intValue, dateTimeValue, bolValue);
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
        assertEquals(portPairSchedule.getInterchangeTimestamp(), dateTimeValue);
    }

    @Test
    public void getActionType() {
        assertEquals(portPairSchedule.getActionType(), stringValue);
    }

    @Test
    public void getDocumentTimestamp() {
        assertEquals(portPairSchedule.getDocumentTimestamp(), dateTimeValue);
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
        assertEquals(portPairSchedule.getLoadPortDepartureDate(), dateTimeValue);
    }

    @Test
    public void getLoadPortActualDepartureIndicator() {
        assertEquals(portPairSchedule.getLoadPortActualDepartureIndicator(), bolValue);
    }

    @Test
    public void getLoadPortArrivalDate() {
        assertEquals(portPairSchedule.getLoadPortArrivalDate(), dateTimeValue);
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
        assertEquals(portPairSchedule.getDestinationPortDepartureDate(), dateTimeValue);
    }

    @Test
    public void getDestinationPortActualDepartureIndicator() {
        assertEquals(portPairSchedule.getDestinationPortActualDepartureIndicator(), bolValue);
    }

    @Test
    public void getDestinationPortArrivalDate() {
        assertEquals(portPairSchedule.getDestinationPortArrivalDate(), dateTimeValue);
    }

    @Test
    public void getDestinationPortActualArrivalIndicator() {
        assertEquals(portPairSchedule.getDestinationPortActualArrivalIndicator(), bolValue);
    }

    /**
     * Test Serialize
     */
    @Test
    public void serialize() throws Exception {
        portPairSchedule = ModelHelper.createPortPairSchedule(null,null,dateTimeValue,null);

        String value = OBJECT_MAPPER.writeValueAsString(portPairSchedule);
        assertNotNull(value);
    }

    /**
     * Test Serialized date format
     */
    @Test
    public void serializedDate() throws Exception {
        LocalDateTime dt = LocalDateTime.of(2018, 01, 01, 01, 01, 01);
        portPairSchedule = ModelHelper.createPortPairSchedule(null,null, dt,null);
        String value = OBJECT_MAPPER.writeValueAsString(portPairSchedule);
        System.out.println(value);
        assertTrue(value.contains("\"interchangeTimestamp\":\"2018-01-01 01:01:01\""));
    }


    /**
     * Test DeSerialized date format
     */
    @Test
    public void deserialized() throws Exception {
        LocalDateTime dt = LocalDateTime.of(2018, 01, 01, 01, 01, 01);
        portPairSchedule = ModelHelper.createPortPairSchedule(null,null, dt,null);
        String value = OBJECT_MAPPER.writeValueAsString(portPairSchedule);
        PortPairSchedule pps = OBJECT_MAPPER.readValue(value,PortPairSchedule.class );
        System.out.println(pps.getInterchangeTimestamp());
        assertEquals(portPairSchedule.getInterchangeTimestamp(), pps.getInterchangeTimestamp());
    }
}