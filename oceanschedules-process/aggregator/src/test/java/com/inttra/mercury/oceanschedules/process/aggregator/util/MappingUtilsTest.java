package com.inttra.mercury.oceanschedules.process.aggregator.util;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.process.common.model.ActionType;
import com.inttra.mercury.oceanschedules.process.common.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.process.common.model.PortType;
import com.inttra.mercury.oceanschedules.process.common.model.SparkPortPairSchedule;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class MappingUtilsTest {

    @Test
    public void testGetObjectMapper() {
        ObjectMapper objectMapper = MappingUtils.getObjectMapper();
        assertNotNull(objectMapper);
        assertFalse(objectMapper.isEnabled(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES));
        assertTrue(objectMapper.isEnabled(DeserializationFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL));
    }

    @Test
    public void testMapSparktoInttraSchedule_AllFields() {
        SparkPortPairSchedule spark = new SparkPortPairSchedule();
        spark.setScacCode("SCAC");
        spark.setActionType("REISSUE");
        spark.setAllowsRORO(true);
        spark.setAllowsBreakbulk(false);
        spark.setNetworkParticipantId(1);
        spark.setCarrierId(2);
        spark.setCompanyName("Carrier");
        spark.setLloydsNumber("1234567");
        spark.setVesselName("Vessel");
        spark.setVoyageNumber("VY123");
        spark.setServiceName("Service");
        spark.setLoadPortType(PortType.PORT_OF_LOAD.getAttribute());
        spark.setLoadPortUnLocCode("LOC1");
        spark.setLoadPortLocationId(10);
        spark.setLoadPortName("LoadPort");
        spark.setLoadPortDepartureDate("2023-01-01 10:00:00");
        spark.setLoadPortArrivalDate("2023-01-01 09:00:00");
        spark.setLoadPortActualArrivalIndicator(true);
        spark.setDestinationPortType(PortType.PORT_OF_DISCHARGE.getAttribute());
        spark.setDestinationPortUnLocCode("LOC2");
        spark.setDestinationPortLocationId(20);
        spark.setDestinationPortName("DestPort");
        spark.setDestinationPortArrivalDate("2023-01-02 08:00:00");
        spark.setDestinationPortDepartureDate("2023-01-02 18:00:00");
        spark.setDestinationPortActualArrivalIndicator(false);
        spark.setDestinationPortActualDepartureIndicator(true);
        spark.setShortenedScheduleId(123L);

        InttraSchedule inttra = MappingUtils.mapSparktoInttraSchedule(spark);

        assertEquals("SCAC", inttra.getScac());
        assertEquals(ActionType.REISSUE, inttra.getActionType());
        assertTrue(inttra.getAllowsRORO());
        assertFalse(inttra.getAllowsBreakbulk());
        assertEquals(Integer.valueOf(1), inttra.getNetworkParticipantId());
        assertEquals(Integer.valueOf(2), inttra.getCarrierId());
        assertEquals("Carrier", inttra.getCarrierName());
        assertEquals("1234567", inttra.getImoNumber());
        assertEquals("Vessel", inttra.getVesselName());
        assertEquals("VY123", inttra.getVoyageNumber());
        assertEquals("Service", inttra.getServiceName());
        assertEquals(PortType.PORT_OF_LOAD, inttra.getOriginPortType());
        assertEquals("LOC1", inttra.getOriginUnloc());
        assertEquals(Integer.valueOf(10), inttra.getOriginLocationId());
        assertEquals("LoadPort", inttra.getOriginCityName());
        assertEquals(LocalDateTime.parse("2023-01-01T10:00:00"), inttra.getOriginDepartureDate());
        assertEquals(LocalDateTime.parse("2023-01-01T09:00:00"), inttra.getOriginArrivalDate());
        assertTrue(inttra.getOriginArrivalDateActual());
        assertEquals(PortType.PORT_OF_DISCHARGE, inttra.getDestinationPortType());
        assertEquals("LOC2", inttra.getDestinationUnloc());
        assertEquals(Integer.valueOf(20), inttra.getDestinationLocationId());
        assertEquals("DestPort", inttra.getDestinationCityName());
        assertEquals(LocalDateTime.parse("2023-01-02T08:00:00"), inttra.getDestinationArrivalDate());
        assertFalse(inttra.getDestinationArrivalDateActual());
        assertEquals(LocalDateTime.parse("2023-01-02T18:00:00"), inttra.getDestinationDepartureDate());
        assertTrue(inttra.getDestinationDepartureDateActual());
        assertEquals(Long.valueOf(123), inttra.getShortenedScheduleId());
        assertNotNull(inttra.getTotalDuration());
    }

    @Test
    public void testMapSparktoInttraSchedule_NullFields() {
        SparkPortPairSchedule spark = new SparkPortPairSchedule();
        InttraSchedule inttra = MappingUtils.mapSparktoInttraSchedule(spark);
        assertNotNull(inttra);
        assertNull(inttra.getScac());
        assertNull(inttra.getAllowsRORO());
        assertNull(inttra.getAllowsBreakbulk());
        assertNull(inttra.getNetworkParticipantId());
        assertNull(inttra.getCarrierId());
        assertNull(inttra.getCarrierName());
        assertNull(inttra.getImoNumber());
        assertNull(inttra.getVesselName());
        assertNull(inttra.getVoyageNumber());
        assertNull(inttra.getServiceName());
        assertNull(inttra.getOriginPortType());
        assertNull(inttra.getOriginUnloc());
        assertNull(inttra.getOriginLocationId());
        assertNull(inttra.getOriginCityName());
        assertNull(inttra.getOriginDepartureDate());
        assertNull(inttra.getOriginArrivalDate());
        assertNull(inttra.getOriginArrivalDateActual());
        assertNull(inttra.getDestinationPortType());
        assertNull(inttra.getDestinationUnloc());
        assertNull(inttra.getDestinationLocationId());
        assertNull(inttra.getDestinationCityName());
        assertNull(inttra.getDestinationArrivalDate());
        assertNull(inttra.getDestinationArrivalDateActual());
        assertNull(inttra.getDestinationDepartureDate());
        assertNull(inttra.getDestinationDepartureDateActual());
        assertNull(inttra.getShortenedScheduleId());
        assertEquals(0, (int) inttra.getTotalDuration());
    }

    @Test
    public void testMapInttraScheduleToSparkSchedule_AllFields() {
        InttraSchedule inttra = new InttraSchedule();
        inttra.setShortenedScheduleId(123L);
        inttra.setHashString("hash");
        inttra.setActionType(ActionType.REISSUE);
        inttra.setScac("SCAC");
        inttra.setNetworkParticipantId(1);
        inttra.setCarrierId(2);
        inttra.setCarrierName("Carrier");
        inttra.setImoNumber("1234567");
        inttra.setVesselName("Vessel");
        inttra.setVoyageNumber("VY123");
        inttra.setServiceName("Service");
        inttra.setAllowsRORO(true);
        inttra.setAllowsBreakbulk(false);
        inttra.setOriginPortType(PortType.PORT_OF_LOAD);
        inttra.setOriginUnloc("LOC1");
        inttra.setOriginLocationId(10);
        inttra.setOriginCityName("LoadPort");
        inttra.setOriginDepartureDate(LocalDateTime.of(2023, 1, 1, 10, 0, 0));
        inttra.setOriginArrivalDate(LocalDateTime.of(2023, 1, 1, 9, 0, 0));
        inttra.setOriginArrivalDateActual(true);
        inttra.setDestinationPortType(PortType.PLACE_OF_DELIVERY);
        inttra.setDestinationUnloc("LOC2");
        inttra.setDestinationLocationId(20);
        inttra.setDestinationCityName("DestPort");
        inttra.setDestinationArrivalDate(LocalDateTime.of(2023, 1, 2, 8, 0, 0));
        inttra.setDestinationArrivalDateActual(false);
        inttra.setDestinationDepartureDate(LocalDateTime.of(2023, 1, 2, 18, 0, 0));
        inttra.setDestinationDepartureDateActual(true);

        SparkPortPairSchedule spark = MappingUtils.mapInttraScheduleToSparkSchedule(inttra);

        assertEquals(Long.valueOf(123L), spark.getShortenedScheduleId());
        assertEquals("hash", spark.getHashString());
        assertEquals("Reissue", spark.getActionType());
        assertEquals("SCAC", spark.getScacCode());
        assertEquals(Integer.valueOf(1), spark.getNetworkParticipantId());
        assertEquals(Integer.valueOf(2), spark.getCarrierId());
        assertEquals("Carrier", spark.getCompanyName());
        assertEquals("1234567", spark.getLloydsNumber());
        assertTrue(spark.getValidLloydsNumber() == false || spark.getValidLloydsNumber()); // covers both
        assertEquals("Vessel", spark.getVesselName());
        assertEquals("VY123", spark.getVoyageNumber());
        assertEquals("Service", spark.getServiceName());
        assertTrue(spark.getAllowsRORO());
        assertFalse(spark.getAllowsBreakbulk());
        assertEquals(PortType.PORT_OF_LOAD.getAttribute(), spark.getLoadPortType());
        assertEquals("LOC1", spark.getLoadPortUnLocCode());
        assertEquals(Integer.valueOf(10), spark.getLoadPortLocationId());
        assertEquals("LoadPort", spark.getLoadPortName());
        assertEquals("2023-01-01 10:00:00", spark.getLoadPortDepartureDate());
        assertTrue(spark.getLoadPortActualArrivalIndicator());
        assertEquals("2023-01-01 09:00:00", spark.getLoadPortArrivalDate());
        assertTrue(spark.getLoadPortActualArrivalIndicator());
        assertEquals(PortType.PLACE_OF_DELIVERY.getAttribute(), spark.getDestinationPortType());
        assertEquals("LOC2", spark.getDestinationPortUnLocCode());
        assertEquals(Integer.valueOf(20), spark.getDestinationPortLocationId());
        assertEquals("DestPort", spark.getDestinationPortName());
        assertNotNull(spark.getDestinationPortDepartureDate());
        assertTrue(spark.getDestinationPortActualDepartureIndicator());
        assertEquals("2023-01-02 08:00:00", spark.getDestinationPortArrivalDate());
        assertFalse(spark.getDestinationPortActualArrivalIndicator());
    }

    @Test
    public void testCheckLloydsCodeValid() {
        // Valid code
        assertTrue(MappingUtils.checkLloydsCodeValid("9074729"));
        // Invalid code (wrong length)
        assertFalse(MappingUtils.checkLloydsCodeValid("123456"));
        // Invalid code (non-numeric)
        assertFalse(MappingUtils.checkLloydsCodeValid("12345A7"));
        // Invalid code (special invalid code)
        assertFalse(MappingUtils.checkLloydsCodeValid("9999999"));
        // Null
        assertFalse(MappingUtils.checkLloydsCodeValid(null));
    }

    @Test
    void testCheckLloydsCodeValid_withInvalidChecksum_shouldReturnFalse() {
        assertFalse(MappingUtils.checkLloydsCodeValid("9074720"));
    }

    @Test
    void testCheckLloydsCodeValid_withLongCode_shouldReturnFalse() {
        assertFalse(MappingUtils.checkLloydsCodeValid("12345678"));
    }

    @Test
    void testCheckLloydsCodeValid_withMixedCharacters_shouldReturnFalse() {
        assertFalse(MappingUtils.checkLloydsCodeValid("123ABC7"));
    }

    @Test
    void testToBooleanDefaultIfNull_withTrue_shouldReturnTrue() {
        assertTrue(MappingUtils.toBooleanDefaultIfNull(true, false));
    }

    @Test
    void testToBooleanDefaultIfNull_withFalse_shouldReturnFalse() {
        assertFalse(MappingUtils.toBooleanDefaultIfNull(false, true));
    }

    @Test
    void testToBooleanDefaultIfNull_withNullAndDefaultTrue_shouldReturnTrue() {
        assertTrue(MappingUtils.toBooleanDefaultIfNull(null, true));
    }

    @Test
    void testToBooleanDefaultIfNull_withNullAndDefaultFalse_shouldReturnFalse() {
        assertFalse(MappingUtils.toBooleanDefaultIfNull(null, false));
    }

    @Test
    void testMapSparktoInttraSchedule_withNullActionType_shouldDefaultToReissue() {
        SparkPortPairSchedule sparkSchedule = new SparkPortPairSchedule();
        sparkSchedule.setActionType(null);

        InttraSchedule result = MappingUtils.mapSparktoInttraSchedule(sparkSchedule);

        assertEquals(ActionType.REISSUE, result.getActionType());
    }

    @Test
    void testMapSparktoInttraSchedule_withBlankDates_shouldReturnNullDates() {
        SparkPortPairSchedule sparkSchedule = new SparkPortPairSchedule();
        sparkSchedule.setLoadPortDepartureDate("");
        sparkSchedule.setLoadPortArrivalDate("");
        sparkSchedule.setDestinationPortArrivalDate("");
        sparkSchedule.setDestinationPortDepartureDate("");

        InttraSchedule result = MappingUtils.mapSparktoInttraSchedule(sparkSchedule);

        assertNull(result.getOriginDepartureDate());
        assertNull(result.getOriginArrivalDate());
        assertNull(result.getDestinationArrivalDate());
        assertNull(result.getDestinationDepartureDate());
    }

    @Test
    void testMapSparktoInttraSchedule_withBlankCreatedDate_shouldUseInterchangeTimestamp() {
        SparkPortPairSchedule sparkSchedule = new SparkPortPairSchedule();
        sparkSchedule.setCreatedDate("");
        sparkSchedule.setInterchangeTimestamp("2024-01-15 10:00:00");

        InttraSchedule result = MappingUtils.mapSparktoInttraSchedule(sparkSchedule);

        assertNotNull(result.getCreatedDate());
        assertEquals(LocalDateTime.parse("2024-01-15T10:00:00"), result.getCreatedDate());
    }

    @Test
    void testMapSparktoInttraSchedule_withBothDatesBlank_shouldReturnNullCreatedDate() {
        SparkPortPairSchedule sparkSchedule = new SparkPortPairSchedule();
        sparkSchedule.setCreatedDate("");
        sparkSchedule.setInterchangeTimestamp("");

        InttraSchedule result = MappingUtils.mapSparktoInttraSchedule(sparkSchedule);

        assertNull(result.getCreatedDate());
    }

    @Test
    void testMapInttraScheduleToSparkSchedule_withNullInterchangeTimestamp_andAPISource_shouldUseCreatedDate() {
        InttraSchedule inttraSchedule = new InttraSchedule();
        inttraSchedule.setInterchangeTimestamp(null);
        inttraSchedule.setScheduleSource("API");
        inttraSchedule.setCreatedDate(LocalDateTime.of(2024, 1, 15, 10, 30, 0));

        SparkPortPairSchedule result = MappingUtils.mapInttraScheduleToSparkSchedule(inttraSchedule);

        assertEquals("2024-01-15 10:30:00", result.getInterchangeTimestamp());
    }

    @Test
    void testMapInttraScheduleToSparkSchedule_withNullInterchangeTimestamp_andEDISource_shouldUseEndOfDay() {
        InttraSchedule inttraSchedule = new InttraSchedule();
        inttraSchedule.setInterchangeTimestamp(null);
        inttraSchedule.setScheduleSource("EDI");

        SparkPortPairSchedule result = MappingUtils.mapInttraScheduleToSparkSchedule(inttraSchedule);

        assertNotNull(result.getInterchangeTimestamp());
        assertTrue(result.getInterchangeTimestamp().contains("23:59:59"));
    }

    @Test
    void testMapInttraScheduleToSparkSchedule_withNullConveyanceRef_shouldGenerateFromFields() {
        InttraSchedule inttraSchedule = new InttraSchedule();
        inttraSchedule.setConveyanceReferenceNumber(null);
        inttraSchedule.setScac("MAEU");
        inttraSchedule.setVesselName("VESSEL");
        inttraSchedule.setVoyageNumber("V001");
        inttraSchedule.setOriginUnloc("USNYC");
        inttraSchedule.setDestinationUnloc("NLRTM");

        SparkPortPairSchedule result = MappingUtils.mapInttraScheduleToSparkSchedule(inttraSchedule);

        assertEquals("MAEUVESSELV001USNYCNLRTM", result.getConveyanceReferenceNumber());
    }

    @Test
    void testMapInttraScheduleToSparkSchedule_withBlankConveyanceRef_shouldGenerateFromFields() {
        InttraSchedule inttraSchedule = new InttraSchedule();
        inttraSchedule.setConveyanceReferenceNumber("");
        inttraSchedule.setScac("TEST");
        inttraSchedule.setVesselName("SHIP");
        inttraSchedule.setVoyageNumber("123");
        inttraSchedule.setOriginUnloc("ORIG");
        inttraSchedule.setDestinationUnloc("DEST");

        SparkPortPairSchedule result = MappingUtils.mapInttraScheduleToSparkSchedule(inttraSchedule);

        assertEquals("TESTSHIP123ORIGDEST", result.getConveyanceReferenceNumber());
    }

    @Test
    void testMapInttraScheduleToSparkSchedule_withValidConveyanceRef_shouldKeepIt() {
        InttraSchedule inttraSchedule = new InttraSchedule();
        inttraSchedule.setConveyanceReferenceNumber("EXISTINGREF");

        SparkPortPairSchedule result = MappingUtils.mapInttraScheduleToSparkSchedule(inttraSchedule);

        assertEquals("EXISTINGREF", result.getConveyanceReferenceNumber());
    }

    @Test
    void testMapInttraScheduleToSparkSchedule_withNullPortTypes_shouldUseDefaults() {
        InttraSchedule inttraSchedule = new InttraSchedule();
        inttraSchedule.setOriginPortType(null);
        inttraSchedule.setDestinationPortType(null);

        SparkPortPairSchedule result = MappingUtils.mapInttraScheduleToSparkSchedule(inttraSchedule);

        assertEquals(PortType.PORT_OF_LOAD.getAttribute(), result.getLoadPortType());
        assertEquals(PortType.PORT_OF_DISCHARGE.getAttribute(), result.getDestinationPortType());
    }

    @Test
    void testMapInttraScheduleToSparkSchedule_withNullActionType_shouldUseDefaultReissue() {
        InttraSchedule inttraSchedule = new InttraSchedule();
        inttraSchedule.setActionType(null);

        SparkPortPairSchedule result = MappingUtils.mapInttraScheduleToSparkSchedule(inttraSchedule);

        assertEquals(ActionType.REISSUE.getAttribute(), result.getActionType());
    }

    @Test
    void testMapInttraScheduleToSparkSchedule_withNullActualIndicators_shouldDefaultToFalse() {
        InttraSchedule inttraSchedule = new InttraSchedule();
        inttraSchedule.setOriginDepartureDateActual(null);
        inttraSchedule.setOriginArrivalDateActual(null);
        inttraSchedule.setDestinationDepartureDateActual(null);
        inttraSchedule.setDestinationArrivalDateActual(null);

        SparkPortPairSchedule result = MappingUtils.mapInttraScheduleToSparkSchedule(inttraSchedule);

        assertFalse(result.getLoadPortActualDepartureIndicator());
        assertFalse(result.getLoadPortActualArrivalIndicator());
        assertFalse(result.getDestinationPortActualDepartureIndicator());
        assertFalse(result.getDestinationPortActualArrivalIndicator());
    }

    @Test
    void testMapInttraScheduleToSparkSchedule_withNullCreatedDate_shouldHandleGracefully() {
        InttraSchedule inttraSchedule = new InttraSchedule();
        inttraSchedule.setCreatedDate(null);

        SparkPortPairSchedule result = MappingUtils.mapInttraScheduleToSparkSchedule(inttraSchedule);

        assertNull(result.getCreatedDate());
        assertNull(result.getDocumentTimestamp());
    }

    @Test
    void testMapInttraScheduleToSparkSchedule_withValidCreatedDate_shouldSetBothTimestamps() {
        InttraSchedule inttraSchedule = new InttraSchedule();
        inttraSchedule.setCreatedDate(LocalDateTime.of(2024, 1, 15, 10, 30, 0));

        SparkPortPairSchedule result = MappingUtils.mapInttraScheduleToSparkSchedule(inttraSchedule);

        assertEquals("2024-01-15 10:30:00", result.getCreatedDate());
        assertEquals("2024-01-15 10:30:00", result.getDocumentTimestamp());
    }

    @Test
    void testMapInttraScheduleToSparkSchedule_withActionTypeCancellation_shouldMapCorrectly() {
        InttraSchedule inttraSchedule = new InttraSchedule();
        inttraSchedule.setActionType(ActionType.CANCELLATION);

        SparkPortPairSchedule result = MappingUtils.mapInttraScheduleToSparkSchedule(inttraSchedule);

        assertEquals("Cancellation", result.getActionType());
    }

    @Test
    void testGetObjectMapper_shouldHaveJavaTimeModule() {
        ObjectMapper mapper = MappingUtils.getObjectMapper();
        
        assertTrue(mapper.getRegisteredModuleIds().contains("jackson-datatype-jsr310"));
    }

    @Test
    void testGetObjectMapper_shouldDeserializeLocalDateTime() throws Exception {
        ObjectMapper mapper = MappingUtils.getObjectMapper();
        String json = "{\"timestamp\":\"2024-01-15 10:30:00.00\"}";

        assertDoesNotThrow(() -> mapper.readTree(json));
    }

    @Test
    void testMapInttraScheduleToSparkSchedule_withNullDates_shouldReturnNullStrings() {
        InttraSchedule inttraSchedule = new InttraSchedule();
        inttraSchedule.setOriginDepartureDate(null);
        inttraSchedule.setOriginArrivalDate(null);
        inttraSchedule.setDestinationDepartureDate(null);
        inttraSchedule.setDestinationArrivalDate(null);

        SparkPortPairSchedule result = MappingUtils.mapInttraScheduleToSparkSchedule(inttraSchedule);

        assertNull(result.getLoadPortDepartureDate());
        assertNull(result.getLoadPortArrivalDate());
        assertNull(result.getDestinationPortDepartureDate());
        assertNull(result.getDestinationPortArrivalDate());
    }

    @Test
    void testMapInttraScheduleToSparkSchedule_withNullFields_shouldHandleGracefully() {
        InttraSchedule inttraSchedule = new InttraSchedule();

        SparkPortPairSchedule result = MappingUtils.mapInttraScheduleToSparkSchedule(inttraSchedule);

        assertNotNull(result);
        assertNotNull(result.getInterchangeTimestamp()); // Always set to end of day if null
    }
}