package com.inttra.mercury.oceanschedules.process.common.model;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;


public class SparkPortPairScheduleTest {
    private static final ObjectMapper mapper = ObjectMapperUtil.getDefaultMapper();
    private SparkPortPairSchedule sparkPortPairSchedule;
    private String stringValue = "A";
    private Integer intValue = 1;
    private Long longValue = 10L;
    private DateTimeFormatter formatter = ObjectMapperUtil.LOCAL_DATE_TIME_FORMATTER;
    private String dateTimeValueAsString = LocalDateTime.now().format(formatter);
    private Boolean boolValue = Boolean.TRUE;


    @Before
    public void setUp() {
        sparkPortPairSchedule = createSparkPortPairSchedule(stringValue, intValue, longValue, dateTimeValueAsString, boolValue);
    }

    @Test
    public void getHashString() {
        assertEquals(sparkPortPairSchedule.getHashString(), stringValue);
    }

    @Test
    public void getShortenedScheduleId() {
        assertEquals(sparkPortPairSchedule.getShortenedScheduleId(), longValue);
    }

    @Test
    public void getInterchangeTimestamp() {
        assertEquals(sparkPortPairSchedule.getInterchangeTimestamp(), dateTimeValueAsString);
    }

    @Test
    public void getActionType() {
        assertEquals(sparkPortPairSchedule.getActionType(), stringValue);
    }

    @Test
    public void getDocumentTimestamp() {
        assertEquals(sparkPortPairSchedule.getDocumentTimestamp(), dateTimeValueAsString);
    }

    @Test
    public void getScacCode() {
        assertEquals(sparkPortPairSchedule.getScacCode(), stringValue);
    }

    @Test
    public void getNetworkParticipantId() {
        assertEquals(sparkPortPairSchedule.getNetworkParticipantId(), intValue);
    }

    @Test
    public void getCarrierId() {
        assertEquals(sparkPortPairSchedule.getCarrierId(), intValue);
    }

    @Test
    public void getConveyanceReferenceNumber() {
        assertEquals(sparkPortPairSchedule.getConveyanceReferenceNumber(), stringValue);
    }

    @Test
    public void getCompanyName() {
        assertEquals(sparkPortPairSchedule.getCompanyName(), stringValue);
    }

    @Test
    public void getVesselOwner() {
        assertEquals(sparkPortPairSchedule.getVesselOwner(), stringValue);
    }

    @Test
    public void getLloydsNumber() {
        assertEquals(sparkPortPairSchedule.getLloydsNumber(), stringValue);
    }

    @Test
    public void getVesselName() {
        assertEquals(sparkPortPairSchedule.getVesselName(), stringValue);
    }

    @Test
    public void getVoyageNumber() {
        assertEquals(sparkPortPairSchedule.getVoyageNumber(), stringValue);
    }

    @Test
    public void getAlternateVoyageNumber() {
        assertEquals(sparkPortPairSchedule.getAlternateVoyageNumber(), stringValue);
    }

    @Test
    public void getServiceName() {
        assertEquals(sparkPortPairSchedule.getServiceName(), stringValue);
    }

    @Test
    public void getLoadPortType() {
        assertEquals(sparkPortPairSchedule.getLoadPortType(), stringValue);
    }

    @Test
    public void getLoadPortUnLocCode() {
        assertEquals(sparkPortPairSchedule.getLoadPortUnLocCode(), stringValue);
    }

    @Test
    public void getLoadPortLocationId() {
        assertEquals(sparkPortPairSchedule.getLoadPortLocationId(), intValue);
    }

    @Test
    public void getLoadPortName() {
        assertEquals(sparkPortPairSchedule.getLoadPortName(), stringValue);
    }

    @Test
    public void getLoadPortDepartureDate() {
        assertEquals(sparkPortPairSchedule.getLoadPortDepartureDate(), dateTimeValueAsString);
    }

    @Test
    public void getLoadPortActualDepartureIndicator() {
        assertEquals(sparkPortPairSchedule.getLoadPortActualDepartureIndicator(), boolValue);
    }

    @Test
    public void getLoadPortArrivalDate() {
        assertEquals(sparkPortPairSchedule.getLoadPortArrivalDate(), dateTimeValueAsString);
    }

    @Test
    public void getLoadPortActualArrivalIndicator() {
        assertEquals(sparkPortPairSchedule.getLoadPortActualArrivalIndicator(), boolValue);
    }

    @Test
    public void getDestinationPortType() {
        assertEquals(sparkPortPairSchedule.getDestinationPortType(), stringValue);
    }

    @Test
    public void getDestinationPortUnLocCode() {
        assertEquals(sparkPortPairSchedule.getDestinationPortUnLocCode(), stringValue);
    }

    @Test
    public void getDestinationPortLocationId() {
        assertEquals(sparkPortPairSchedule.getDestinationPortLocationId(), intValue);
    }

    @Test
    public void getDestinationPortName() {
        assertEquals(sparkPortPairSchedule.getDestinationPortName(), stringValue);
    }

    @Test
    public void getDestinationPortDepartureDate() {
        assertEquals(sparkPortPairSchedule.getDestinationPortDepartureDate(), dateTimeValueAsString);
    }

    @Test
    public void getDestinationPortActualDepartureIndicator() {
        assertEquals(sparkPortPairSchedule.getDestinationPortActualDepartureIndicator(), boolValue);
    }

    @Test
    public void getDestinationPortArrivalDate() {
        assertEquals(sparkPortPairSchedule.getDestinationPortArrivalDate(), dateTimeValueAsString);
    }

    @Test
    public void getDestinationPortActualArrivalIndicator() {
        assertEquals(sparkPortPairSchedule.getDestinationPortActualArrivalIndicator(), boolValue);
    }

    /**
     * Test Serialize
     */
    @Test
    public void serialize() throws Exception {
        sparkPortPairSchedule = createSparkPortPairSchedule(null,null, null, dateTimeValueAsString,null);
        String value = mapper.writeValueAsString(sparkPortPairSchedule);
        assertNotNull(value);
    }

    /**
     * Test Serialized date format
     */
    @Test
    public void serializedDate() throws Exception {
        String dateAsString = LocalDateTime.of(2018, 1, 1, 1, 1, 1).format(formatter);
        sparkPortPairSchedule = createSparkPortPairSchedule(null,null, null, dateAsString,null);
        String value = mapper.writeValueAsString(sparkPortPairSchedule);
        assertTrue(value.contains("\"interchangeTimestamp\":\"2018-01-01 01:01:01\""));
    }


    /**
     * Test DeSerialized date format
     */
    @Test
    public void deserialize() throws Exception {
        String dateAsString = LocalDateTime.of(2018, 1, 1, 1, 1, 1).format(formatter);
        sparkPortPairSchedule = createSparkPortPairSchedule(null,null, null, dateAsString,null);
        String value = mapper.writeValueAsString(sparkPortPairSchedule);
        SparkPortPairSchedule sparkPortPairSchedule2 = mapper.readValue(value,SparkPortPairSchedule.class );
        assertEquals(sparkPortPairSchedule.getInterchangeTimestamp(), sparkPortPairSchedule2.getInterchangeTimestamp());
    }

    /**
     * Test array list deserialization
     *  Deserialize output of Inbound Processor as a list of PortPairSchedules
     */
    @Test
    public void arrayListSerializedTest() throws Exception {
        String expectedResult = "[{\"shortenedScheduleId\":null,\"hashString\":null,\"interchangeTimestamp\":\"2018-01-04 02:55:00\",\"actionType\":\"Reissue\",\"documentTimestamp\":\"2018-01-04 02:55:00\",\"scacCode\":\"CMDU\",\"networkParticipantId\":124,\"carrierId\":6,\"companyName\":\"CMA CGM Group\",\"conveyanceReferenceNumber\":\"NGBLST129AJS\",\"vesselOwner\":\"CMDU\",\"lloydsNumber\":\"9235103\",\"vesselName\":\"ANL WAHROONGA\",\"voyageNumber\":\"129AJS\",\"alternateVoyageNumber\":null,\"serviceName\":\"A3CANL\",\"loadPortType\":\"Port of Load\",\"loadPortUnLocCode\":\"CNNGB\",\"loadPortLocationId\":221930,\"loadPortName\":\"LAUNCESTON\",\"loadPortDepartureDate\":\"2018-01-06 20:00:00\",\"loadPortActualDepartureIndicator\":false,\"loadPortArrivalDate\":null,\"loadPortActualArrivalIndicator\":null,\"destinationPortType\":\"Port of Discharge\",\"destinationPortUnLocCode\":\"USNYC\",\"destinationPortLocationId\":304030,\"destinationPortName\":\"LAUNCESTON\",\"destinationPortDepartureDate\":null,\"destinationPortActualDepartureIndicator\":null,\"destinationPortArrivalDate\":\"2018-02-07 00:00:00\",\"destinationPortActualArrivalIndicator\":false}]";
        String interchangeTimestamp = LocalDateTime.of(2018, 1, 4, 2, 55, 0).format(formatter);
        String documentTimestamp = LocalDateTime.of(2018, 1, 4, 2, 55, 0).format(formatter);
        String loadPortDepartureDate = LocalDateTime.of(2018, 1, 6, 20, 0, 0).format(formatter);
        String destinationPortArrivalDate = LocalDateTime.of(2018, 2, 7, 0, 0, 0).format(formatter);

        List<SparkPortPairSchedule> portPairList = new ArrayList<>();
        sparkPortPairSchedule = new SparkPortPairSchedule();
        sparkPortPairSchedule.setInterchangeTimestamp(interchangeTimestamp);
        sparkPortPairSchedule.setActionType("Reissue");
        sparkPortPairSchedule.setDocumentTimestamp(documentTimestamp);
        sparkPortPairSchedule.setScacCode("CMDU");
        sparkPortPairSchedule.setNetworkParticipantId(124);
        sparkPortPairSchedule.setCarrierId(6);
        sparkPortPairSchedule.setCompanyName("CMA CGM Group");
        sparkPortPairSchedule.setConveyanceReferenceNumber("NGBLST129AJS");
        sparkPortPairSchedule.setVesselOwner("CMDU");
        sparkPortPairSchedule.setLloydsNumber("9235103");
        sparkPortPairSchedule.setVesselName("ANL WAHROONGA");
        sparkPortPairSchedule.setVoyageNumber("129AJS");
        sparkPortPairSchedule.setServiceName("A3CANL");
        sparkPortPairSchedule.setLoadPortType("Port of Load");
        sparkPortPairSchedule.setLoadPortUnLocCode("CNNGB");
        sparkPortPairSchedule.setLoadPortLocationId(221930);
        sparkPortPairSchedule.setLoadPortName("LAUNCESTON");
        sparkPortPairSchedule.setLoadPortDepartureDate(loadPortDepartureDate);
        sparkPortPairSchedule.setLoadPortActualDepartureIndicator(Boolean.FALSE);
        sparkPortPairSchedule.setDestinationPortType("Port of Discharge");
        sparkPortPairSchedule.setDestinationPortUnLocCode("USNYC");
        sparkPortPairSchedule.setDestinationPortLocationId(304030);
        sparkPortPairSchedule.setDestinationPortName("LAUNCESTON");
        sparkPortPairSchedule.setDestinationPortArrivalDate(destinationPortArrivalDate);
        sparkPortPairSchedule.setDestinationPortActualArrivalIndicator(Boolean.FALSE);
        portPairList.add(sparkPortPairSchedule);

        String value = mapper.writeValueAsString(portPairList);
        assertEquals(expectedResult, value);

        List<SparkPortPairSchedule> portPairList2 = mapper.readValue(value, mapper.getTypeFactory().constructCollectionType(List.class, SparkPortPairSchedule.class));
        assertEquals(portPairList.get(0).getInterchangeTimestamp(), portPairList2.get(0).getInterchangeTimestamp());

    }

    /**
     * Test new instance with all inputs
     */
    @Test
    public void newInstanceWithAllInputs() {

        SparkPortPairSchedule sparkPortPairSchedule = new SparkPortPairSchedule(
                0L,
                "A",
                "A",
                "A",
                "A",
                "A",
                0,
                0,
                "A",
                "A",
                "A",
                "A",
                "A",
                "A",
                "A",
                "A",
                "A",
                "A",
                0,
                "A",
                "A",
                Boolean.FALSE,
                "A",
                Boolean.FALSE,
                "A",
                "A",
                0,
                "A",
                "A",
                Boolean.FALSE,
                "A",
                Boolean.FALSE);
        assertEquals("A", sparkPortPairSchedule.getActionType());
        assertEquals(Long.valueOf(0), sparkPortPairSchedule.getShortenedScheduleId());

    }

    private SparkPortPairSchedule createSparkPortPairSchedule(String stringValue,
                                                              Integer intValue,
                                                              Long longValue,
                                                              String dateValueAsString,
                                                              Boolean boolValue) {
        SparkPortPairSchedule sparkPortPairSchedule = new SparkPortPairSchedule();
        sparkPortPairSchedule.setActionType(stringValue);
        sparkPortPairSchedule.setAlternateVoyageNumber(stringValue);
        sparkPortPairSchedule.setCarrierId(intValue);
        sparkPortPairSchedule.setConveyanceReferenceNumber(stringValue);
        sparkPortPairSchedule.setCompanyName(stringValue);
        sparkPortPairSchedule.setDestinationPortActualArrivalIndicator(boolValue);
        sparkPortPairSchedule.setDestinationPortActualDepartureIndicator(boolValue);
        sparkPortPairSchedule.setDestinationPortArrivalDate(dateValueAsString);
        sparkPortPairSchedule.setDestinationPortDepartureDate(dateValueAsString);
        sparkPortPairSchedule.setDestinationPortLocationId(intValue);
        sparkPortPairSchedule.setDestinationPortName(stringValue);
        sparkPortPairSchedule.setDestinationPortType(stringValue);
        sparkPortPairSchedule.setDestinationPortUnLocCode(stringValue);
        sparkPortPairSchedule.setDocumentTimestamp(dateValueAsString);
        sparkPortPairSchedule.setInterchangeTimestamp(dateValueAsString);
        sparkPortPairSchedule.setLloydsNumber(stringValue);
        sparkPortPairSchedule.setLoadPortActualArrivalIndicator(boolValue);
        sparkPortPairSchedule.setLoadPortActualDepartureIndicator(boolValue);
        sparkPortPairSchedule.setLoadPortArrivalDate(dateValueAsString);
        sparkPortPairSchedule.setLoadPortDepartureDate(dateValueAsString);
        sparkPortPairSchedule.setLoadPortLocationId(intValue);
        sparkPortPairSchedule.setLoadPortName(stringValue);
        sparkPortPairSchedule.setLoadPortType(stringValue);
        sparkPortPairSchedule.setLoadPortUnLocCode(stringValue);
        sparkPortPairSchedule.setNetworkParticipantId(intValue);
        sparkPortPairSchedule.setScacCode(stringValue);
        sparkPortPairSchedule.setHashString(stringValue);
        sparkPortPairSchedule.setServiceName(stringValue);
        sparkPortPairSchedule.setShortenedScheduleId(longValue);
        sparkPortPairSchedule.setVesselName(stringValue);
        sparkPortPairSchedule.setVesselOwner(stringValue);
        sparkPortPairSchedule.setVoyageNumber(stringValue);
        return sparkPortPairSchedule;
    }

}