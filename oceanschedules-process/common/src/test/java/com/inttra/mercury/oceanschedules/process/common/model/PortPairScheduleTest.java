package com.inttra.mercury.oceanschedules.process.common.model;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;


public class PortPairScheduleTest {
    private static final ObjectMapper mapper = ObjectMapperUtil.getDefaultMapper();

    private PortPairSchedule portPairSchedule;
    private String stringValue = "A";
    private Integer intValue = 1;
    private Long longValue = 10L;
    private LocalDateTime dateTimeValue = LocalDateTime.now();
    private Boolean boolValue = Boolean.TRUE;


    @Before
    public void setUp()  {
        portPairSchedule = createPortPairSchedule(stringValue, intValue, longValue, dateTimeValue, boolValue);
    }

    @Test
    public void getShortenedScheduleId() {
        assertEquals(portPairSchedule.getShortenedScheduleId(), longValue);
    }

    @Test
    public void getHashString() {
        assertEquals(portPairSchedule.getHashString(), stringValue);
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
    public void getCompanyName() {
        assertEquals(portPairSchedule.getCompanyName(), stringValue);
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
        assertEquals(portPairSchedule.getLoadPortActualDepartureIndicator(), boolValue);
    }

    @Test
    public void getLoadPortArrivalDate() {
        assertEquals(portPairSchedule.getLoadPortArrivalDate(), dateTimeValue);
    }

    @Test
    public void getLoadPortActualArrivalIndicator() {
        assertEquals(portPairSchedule.getLoadPortActualArrivalIndicator(), boolValue);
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
        assertEquals(portPairSchedule.getDestinationPortActualDepartureIndicator(), boolValue);
    }

    @Test
    public void getDestinationPortArrivalDate() {
        assertEquals(portPairSchedule.getDestinationPortArrivalDate(), dateTimeValue);
    }

    @Test
    public void getDestinationPortActualArrivalIndicator() {
        assertEquals(portPairSchedule.getDestinationPortActualArrivalIndicator(), boolValue);
    }

    /**
     * Test Serialize
     */
    @Test
    public void serialize() throws Exception {
        portPairSchedule = createPortPairSchedule(null,null,  null, dateTimeValue,null);
        String value = mapper.writeValueAsString(portPairSchedule);
        assertNotNull(value);
    }

    /**
     * Test Serialized date format
     */
    @Test
    public void serializedDate() throws Exception {
        LocalDateTime dt = LocalDateTime.of(2018, 1, 1, 1, 1, 1);
        portPairSchedule = createPortPairSchedule(null,null, null, dt,null);
        String value = mapper.writeValueAsString(portPairSchedule);
        assertTrue(value.contains("\"interchangeTimestamp\":\"2018-01-01 01:01:01\""));
    }


    /**
     * Test DeSerialized date format
     */
    @Test
    public void deserialize() throws Exception {
        LocalDateTime dt = LocalDateTime.of(2018, 1, 1, 1, 1, 1);
        portPairSchedule = createPortPairSchedule(null,null, null, dt,null);
        String value = mapper.writeValueAsString(portPairSchedule);
        PortPairSchedule pps = mapper.readValue(value,PortPairSchedule.class );
        assertEquals(portPairSchedule.getInterchangeTimestamp(), pps.getInterchangeTimestamp());
    }

    /**
     * Test array list deserialization
     *  Deserialize output of Inbound Processor as a list of PortPairSchedules
     */
    @Test
    public void arrayListSerializedTest() throws Exception {
        String expectedResult = "[{\"shortenedScheduleId\":null,\"hashString\":null,\"interchangeTimestamp\":\"2018-01-04 02:55:00\",\"actionType\":\"Reissue\",\"documentTimestamp\":\"2018-01-04 02:55:00\",\"scacCode\":\"CMDU\",\"networkParticipantId\":124,\"carrierId\":6,\"companyName\":\"CMA CGM Group\",\"conveyanceReferenceNumber\":\"NGBLST129AJS\",\"vesselOwner\":\"CMDU\",\"lloydsNumber\":\"9235103\",\"vesselName\":\"ANL WAHROONGA\",\"voyageNumber\":\"129AJS\",\"alternateVoyageNumber\":null,\"serviceName\":\"A3CANL\",\"loadPortType\":\"Port of Load\",\"loadPortUnLocCode\":\"CNNGB\",\"loadPortLocationId\":221930,\"loadPortName\":\"LAUNCESTON\",\"loadPortDepartureDate\":\"2018-01-06 20:00:00\",\"loadPortActualDepartureIndicator\":false,\"loadPortArrivalDate\":null,\"loadPortActualArrivalIndicator\":null,\"destinationPortType\":\"Port of Discharge\",\"destinationPortUnLocCode\":\"USNYC\",\"destinationPortLocationId\":304030,\"destinationPortName\":\"LAUNCESTON\",\"destinationPortDepartureDate\":null,\"destinationPortActualDepartureIndicator\":null,\"destinationPortArrivalDate\":\"2018-02-07 00:00:00\",\"destinationPortActualArrivalIndicator\":false}]";

        List<PortPairSchedule> portPairList = new ArrayList<>();
        portPairSchedule = new PortPairSchedule();
        portPairSchedule.setInterchangeTimestamp(LocalDateTime.of(2018, 1, 4, 2, 55, 0));
        portPairSchedule.setActionType("Reissue");
        portPairSchedule.setDocumentTimestamp(LocalDateTime.of(2018, 1, 4, 2, 55, 0));
        portPairSchedule.setScacCode("CMDU");
        portPairSchedule.setNetworkParticipantId(124);
        portPairSchedule.setCarrierId(6);
        portPairSchedule.setCompanyName("CMA CGM Group");
        portPairSchedule.setConveyanceReferenceNumber("NGBLST129AJS");
        portPairSchedule.setVesselOwner("CMDU");
        portPairSchedule.setLloydsNumber("9235103");
        portPairSchedule.setVesselName("ANL WAHROONGA");
        portPairSchedule.setVoyageNumber("129AJS");
        portPairSchedule.setServiceName("A3CANL");
        portPairSchedule.setLoadPortType("Port of Load");
        portPairSchedule.setLoadPortUnLocCode("CNNGB");
        portPairSchedule.setLoadPortLocationId(221930);
        portPairSchedule.setLoadPortName("LAUNCESTON");
        portPairSchedule.setLoadPortDepartureDate(LocalDateTime.of(2018, 1, 6, 20, 0, 0));
        portPairSchedule.setLoadPortActualDepartureIndicator(Boolean.FALSE);
        portPairSchedule.setDestinationPortType("Port of Discharge");
        portPairSchedule.setDestinationPortUnLocCode("USNYC");
        portPairSchedule.setDestinationPortLocationId(304030);
        portPairSchedule.setDestinationPortName("LAUNCESTON");
        portPairSchedule.setDestinationPortArrivalDate(LocalDateTime.of(2018, 2, 7, 0, 0, 0));
        portPairSchedule.setDestinationPortActualArrivalIndicator(Boolean.FALSE);
        portPairList.add(portPairSchedule);

        String value = mapper.writeValueAsString(portPairList);
        assertEquals(expectedResult, value);

        List<PortPairSchedule> portPairList2 = mapper.readValue(value, mapper.getTypeFactory().constructCollectionType(List.class, PortPairSchedule.class));
        assertEquals(portPairList.get(0).getInterchangeTimestamp(), portPairList2.get(0).getInterchangeTimestamp());

    }

    private PortPairSchedule createPortPairSchedule(String stringValue,
                                                    Integer intValue,
                                                    Long longValue,
                                                    LocalDateTime dateTimeValue,
                                                    Boolean boolValue) {
        PortPairSchedule portPairSchedule = new PortPairSchedule();
        portPairSchedule.setActionType(stringValue);
        portPairSchedule.setAlternateVoyageNumber(stringValue);
        portPairSchedule.setCarrierId(intValue);
        portPairSchedule.setCompanyName(stringValue);
        portPairSchedule.setConveyanceReferenceNumber(stringValue);
        portPairSchedule.setDestinationPortActualArrivalIndicator(boolValue);
        portPairSchedule.setDestinationPortActualDepartureIndicator(boolValue);
        portPairSchedule.setDestinationPortArrivalDate(dateTimeValue);
        portPairSchedule.setDestinationPortDepartureDate(dateTimeValue);
        portPairSchedule.setDestinationPortLocationId(intValue);
        portPairSchedule.setDestinationPortName(stringValue);
        portPairSchedule.setDestinationPortType(stringValue);
        portPairSchedule.setDestinationPortUnLocCode(stringValue);
        portPairSchedule.setDocumentTimestamp(dateTimeValue);
        portPairSchedule.setInterchangeTimestamp(dateTimeValue);
        portPairSchedule.setLloydsNumber(stringValue);
        portPairSchedule.setLoadPortActualArrivalIndicator(boolValue);
        portPairSchedule.setLoadPortActualDepartureIndicator(boolValue);
        portPairSchedule.setLoadPortArrivalDate(dateTimeValue);
        portPairSchedule.setLoadPortDepartureDate(dateTimeValue);
        portPairSchedule.setLoadPortLocationId(intValue);
        portPairSchedule.setLoadPortName(stringValue);
        portPairSchedule.setLoadPortType(stringValue);
        portPairSchedule.setLoadPortUnLocCode(stringValue);
        portPairSchedule.setNetworkParticipantId(intValue);
        portPairSchedule.setScacCode(stringValue);
        portPairSchedule.setShortenedScheduleId(longValue);
        portPairSchedule.setServiceName(stringValue);
        portPairSchedule.setHashString(stringValue);
        portPairSchedule.setVesselName(stringValue);
        portPairSchedule.setVesselOwner(stringValue);
        portPairSchedule.setVoyageNumber(stringValue);
        return portPairSchedule;
    }
}