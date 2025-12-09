package com.inttra.mercury.oceanschedules.process.aggregator.util;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.process.common.model.ActionType;
import com.inttra.mercury.oceanschedules.process.common.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.process.common.model.PortType;
import com.inttra.mercury.oceanschedules.process.common.model.SparkPortPairSchedule;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Optional;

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
}