package com.inttra.mercury.oceanschedules.translator;

import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.IOException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import static com.inttra.mercury.oceanschedules.util.TimeAttribute.WEC_LINES_SCHEDULE_DATE_PATTERN;
import static com.inttra.mercury.oceanschedules.util.TimeAttribute.ZONE_ID_UTC;

/**
 * Test class for WecLinesTransportLegTranslator
 *
 */
@RunWith(JMockit.class)
public class WecLinesTransportLegTranslatorFunctionTest {

    private WecLinesTransportLegTranslatorFunction wecLinesTransportLegTranslator;
    private WecLinesTransportLegTranslatorFunctionMockUp wecLinesTransportLegTranslatorFunctionMockUp;
    private static final Map<String, Object> EMPTY_HASH_MAP = Collections.emptyMap();

    public WecLinesTransportLegTranslatorFunctionTest() {
    }

    @Before
    public void setUp() {
        wecLinesTransportLegTranslator = new WecLinesTransportLegTranslatorFunction();
        wecLinesTransportLegTranslatorFunctionMockUp =
                new WecLinesTransportLegTranslatorFunctionMockUp();
    }

    /**
     * Test of getSequence method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetSequenceNull() {
        System.out.println("getSequenceNull");
        Integer sequence = wecLinesTransportLegTranslator.getSequence(null);
        Assert.assertNull("Expected null result ", sequence);
    }

    /**
     * Test of getSequence method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetSequenceNotFound() {
        System.out.println("getSequenceNotFound");
        Integer sequence = wecLinesTransportLegTranslator.getSequence(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", sequence);
    }

    /**
     * Test of getSequence method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetSequenceSuccess() {
        System.out.println("getSequenceNotFound");
        int sequence = wecLinesTransportLegTranslator.getSequence(getScheduleMap());
        Assert.assertEquals("Expected result - 1", 1, sequence);
    }

    /**
     * Test of getTransportId method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetTransportIdNull() {
        System.out.println("getTransportIdNull");
        String transportId = wecLinesTransportLegTranslator.getTransportId(null);
        Assert.assertNull("Expected null result ", transportId);
    }

    /**
     * Test of getTransportId method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetTransportIdNotFound() {
        System.out.println("getTransportIdNotFound");
        String transportId = wecLinesTransportLegTranslator.getTransportId(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", transportId);
    }

    /**
     * Test of getTransportId method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetTransportIdSuccess() {
        System.out.println("getTransportIdSuccess");
        String transportId = wecLinesTransportLegTranslator.getTransportId(getScheduleMap());
        Assert.assertEquals("Expected result - 9398216", "9398216", transportId);
    }

    /**
     * Test of getServiceName method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetServiceNameNull() {
        System.out.println("getServiceNameNull");
        String serviceName = wecLinesTransportLegTranslator.getServiceName(null);
        Assert.assertNull("Expected null result ", serviceName);
    }

    /**
     * Test of getServiceName method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetServiceNameNotFound() {
        System.out.println("getServiceNameNotFound");
        String serviceName = wecLinesTransportLegTranslator.getServiceName(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", serviceName);
    }

    /**
     * Test of getServiceName method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetServiceNameSuccess() {
        System.out.println("getServiceNameSuccess");
        String serviceName = wecLinesTransportLegTranslator.getServiceName(getScheduleMap());
        Assert.assertEquals("Expected result - NWC - Valencia (Levante Express) ",
                "NWC - Valencia (Levante Express)", serviceName);
    }

    /**
     * Test of getTransportType method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetTransportTypeNull() {
        System.out.println("getTransportTypeNull");
        String transportType = wecLinesTransportLegTranslator.getTransportType(null);
        Assert.assertNull("Expected null result ", transportType);
    }

    /**
     * Test of getTransportType method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetTransportTypeNotFound() {
        System.out.println("getTransportTypeNotFound");
        String transportType = wecLinesTransportLegTranslator.getTransportType(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", transportType);
    }

    /**
     * Test of getTransportType method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetTransportTypeSuccess() {
        System.out.println("getTransportTypeSuccess");
        String transportType = wecLinesTransportLegTranslator.getTransportType(getScheduleMap());
        Assert.assertEquals("Expected result - Ocean Vessel", "Ocean Vessel", transportType);
    }

    /**
     * Test of getTranportName method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetTransportNameNull() {
        System.out.println("getTransportName");
        String transportName = wecLinesTransportLegTranslator.getTransportName(null);
        Assert.assertNull("Expected null result ", transportName);
    }

    /**
     * Test of getTranportName method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetTransportNameNotFound() {
        System.out.println("getTransportNameNotFound");
        String transportName = wecLinesTransportLegTranslator.getTransportName(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", transportName);
    }

    /**
     * Test of getTranportName method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetTransportNameSuccess() {
        System.out.println("getTransportNameSuccess");
        String transportName = wecLinesTransportLegTranslator.getTransportName(getScheduleMap());
        Assert.assertEquals("Expected result - Washington", "Washington", transportName);
    }

    /**
     * Test of getConveyanceNumber method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetConveyanceNumberNull() {
        System.out.println("getConveyanceNumberNull");
        String conveyanceNumber = wecLinesTransportLegTranslator.getConveyanceNumber(null);
        Assert.assertNull("Expected null result ", conveyanceNumber);
    }

    /**
     * Test of getConveyanceNumber method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetConveyanceNumberNotFound() {
        System.out.println("getConveyanceNumberNotFound");
        String conveyanceNumber = wecLinesTransportLegTranslator.
                getConveyanceNumber(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", conveyanceNumber);
    }

    /**
     * Test of getConveyanceNumber method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetConveyanceNumberSuccess() {
        System.out.println("getConveyanceNumberSuccess");
        String conveyanceNumber = wecLinesTransportLegTranslator.
                getConveyanceNumber(getScheduleMap());
        Assert.assertEquals("Expected result - NL715A", "NL715A", conveyanceNumber);
    }

    /**
     * Test of getDepartureUnloc method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetDepartureUnlocNull() {
        System.out.println("getDepartureUnlocNull");
        String departureUnloc = wecLinesTransportLegTranslator.getDepartureUnloc(null);
        Assert.assertNull("Expected null result ", departureUnloc);
    }

    /**
     * Test of getDepartureUnloc method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetDepartureUnlocNotFound() {
        System.out.println("getDepartureUnlocNotFound");
        String departureUnloc = wecLinesTransportLegTranslator.getDepartureUnloc(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", departureUnloc);
    }

    /**
     * Test of getDepartureUnloc method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetDepartureUnlocSuccess() {
        System.out.println("getDepartureUnlocSuccess");
        String departureUnloc = wecLinesTransportLegTranslator.getDepartureUnloc(getScheduleMap());
        Assert.assertEquals("Expected result - NLRTM", "NLRTM", departureUnloc);
    }

    /**
     * Test of getDepartureCityName method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetDepartureCityNameNull() {
        System.out.println("getDepartureCityNameNull");
        String departureCityName = wecLinesTransportLegTranslator.getDepartureCityName(null);
        Assert.assertNull("Expected null result ", departureCityName);
    }

    /**
     * Test of getDepartureCityName method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetDepartureCityNameNotFound() {
        System.out.println("getDepartureCityNameNotFound");
        String departureCityName = wecLinesTransportLegTranslator.getDepartureCityName(
                EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", departureCityName);
    }

    /**
     * Test of getDepartureCountry method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetDepartureCountryNull() {
        System.out.println("getDepartureCountryNull");
        String departureCountry = wecLinesTransportLegTranslator.getDepartureCountry(null);
        Assert.assertNull("Expected null result ", departureCountry);
    }

    /**
     * Test of getDepartureCountry method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetDepartureCountryNotFound() {
        System.out.println("getDepartureCountryNotFound");
        String departureCountry = wecLinesTransportLegTranslator.
                getDepartureCountry(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", departureCountry);
    }

    /**
     * Test of getDepartureSubdivision method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetDepartureSubdivisionNull() {
        System.out.println("getDepartureSubdivisionNull");
        String departureSubdivision = wecLinesTransportLegTranslator.getDepartureSubdivision(null);
        Assert.assertNull("Expected null result ", departureSubdivision);
    }

    /**
     * Test of getDepartureSubdivision method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetDepartureSubdivisionNotFound() {
        System.out.println("getDepartureSubdivisionNotFound");
        String departureSubdivision = wecLinesTransportLegTranslator.getDepartureSubdivision(
                EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", departureSubdivision);
    }

    /**
     * Test of getDepartureTerminal method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetDepartureTerminalNull() {
        System.out.println("getDepartureTerminalNull");
        String departureTerminal = wecLinesTransportLegTranslator.getDepartureTerminal(null);
        Assert.assertNull("Expected null result ", departureTerminal);
    }

    /**
     * Test of getDepartureTerminal method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetDepartureTerminalNotFound() {
        System.out.println("getDepartureTerminalNotFound");
        String departureTerminal = wecLinesTransportLegTranslator.getDepartureTerminal(
                EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", departureTerminal);
    }

    /**
     * Test of getDepartureTerminal method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetDepartureTerminalSuccess() {
        System.out.println("getDepartureTerminalSuccess");
        String departureTerminal = wecLinesTransportLegTranslator.getDepartureTerminal(
                getScheduleMap());
        Assert.assertEquals("Expected result - ECT-DDN", "ECT-DDN", departureTerminal);
    }

    /**
     * Test of getDepartureDate method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetDepartureDateNull() {
        System.out.println("getDepartureDateNull");
        ZonedDateTime departureDate = wecLinesTransportLegTranslator.getDepartureDate(null);
        Assert.assertNull("Expected null result ", departureDate);
    }

    /**
     * Test of getDepartureDate method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetDepartureDateNotFound() {
        System.out.println("getDepartureDateNotFound");
        ZonedDateTime departureDate = wecLinesTransportLegTranslator.getDepartureDate(
                EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", departureDate);
    }

    /**
     * Test of getDepartureDate method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetDepartureDateSuccess() {
        System.out.println("getDepartureDateSuccess");
        ZonedDateTime expected = ZonedDateTime.parse("2017-04-21 00:00:00", DateTimeFormatter.
                ofPattern(WEC_LINES_SCHEDULE_DATE_PATTERN.getAttribute()).withZone(
                ZoneId.of(ZONE_ID_UTC.getAttribute())));
        ZonedDateTime departureDate = wecLinesTransportLegTranslator.getDepartureDate(
                getScheduleMap());
        Assert.assertEquals("Expected result - 2017-04-21 00:00:00 as ZonedDateTime", expected,
                departureDate);
    }

    /**
     * Test of getArrivalUnloc method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetArrivalUnlocNull() {
        System.out.println("getArrivalUnlocNull");
        String arrivalUnloc = wecLinesTransportLegTranslator.getArrivalUnloc(null);
        Assert.assertNull("Expected null result ", arrivalUnloc);
    }

    /**
     * Test of getArrivalUnloc method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetArrivalUnlocNotFound() {
        System.out.println("getArrivalUnlocNotFound");
        String arrivalUnloc = wecLinesTransportLegTranslator.getArrivalUnloc(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", arrivalUnloc);
    }

    /**
     * Test of getArrivalUnloc method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetArrivalUnlocSuccess() {
        System.out.println("getArrivalUnlocSuccess");
        String arrivalUnloc = wecLinesTransportLegTranslator.getArrivalUnloc(getScheduleMap());
        Assert.assertEquals("Expected result - ESVLC", "ESVLC", arrivalUnloc);
    }

    /**
     * Test of getArrivalCityName method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetArrivalCityNameNull() {
        System.out.println("getArrivalCityNameNull");
        String arrivalCityName = wecLinesTransportLegTranslator.getArrivalCityName(null);
        Assert.assertNull("Expected null result ", arrivalCityName);
    }

    /**
     * Test of getArrivalCityName method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetArrivalCityNameNotFound() {
        System.out.println("getArrivalCityNameNotFound");
        String arrivalCityName = wecLinesTransportLegTranslator.getArrivalCityName(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", arrivalCityName);
    }

    /**
     * Test of getArrivalCountry method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetArrivalCountryNull() {
        System.out.println("getArrivalCountryNull");
        String arrivalCountry = wecLinesTransportLegTranslator.getArrivalCountry(null);
        Assert.assertNull("Expected null result ", arrivalCountry);
    }

    /**
     * Test of getArrivalCountry method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetArrivalCountryNotFound() {
        System.out.println("getArrivalCountryNotFound");
        String arrivalCountry = wecLinesTransportLegTranslator.getArrivalCountry(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", arrivalCountry);
    }

    /**
     * Test of getArrivalSubdivision method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetArrivalSubdivisionNull() {
        System.out.println("getArrivalSubdivisionNull");
        String arrivalSubdivision = wecLinesTransportLegTranslator.getArrivalSubdivision(null);
        Assert.assertNull("Expected null result ", arrivalSubdivision);
    }

    /**
     * Test of getArrivalSubdivision method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetArrivalSubdivisionNotFound() {
        System.out.println("getArrivalSubdivisionNotFound");
        String arrivalSubdivision = wecLinesTransportLegTranslator.getArrivalSubdivision(
                EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", arrivalSubdivision);
    }

    /**
     * Test of getArrivalTerminal method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetArrivalTerminalNull() {
        System.out.println("getArrivalTerminalNull");
        String arrivalTerminal = wecLinesTransportLegTranslator.getArrivalTerminal(null);
        Assert.assertNull("Expected null result ", arrivalTerminal);
    }

    /**
     * Test of getArrivalTerminal method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetArrivalTerminalNotFound() {
        System.out.println("getArrivalTerminalNotFound");
        String arrivalTerminal = wecLinesTransportLegTranslator.getArrivalTerminal(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", arrivalTerminal);
    }

    /**
     * Test of getArrivalTerminal method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetArrivalTerminalSuccess() {
        System.out.println("getArrivalTerminalSuccess");
        String arrivalTerminal = wecLinesTransportLegTranslator.getArrivalTerminal(getScheduleMap());
        Assert.assertEquals("Expected null result - Noatum Container Terminal Valencia",
                "Noatum Container Terminal Valencia", arrivalTerminal);
    }

    /**
     * Test of getArrivalDate method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetArrivalDateNull() {
        System.out.println("getArrivalDateNull");
        ZonedDateTime arrivalDate = wecLinesTransportLegTranslator.getArrivalDate(null);
        Assert.assertNull("Expected null result ", arrivalDate);
    }

    /**
     * Test of getArrivalDate method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetArrivalDateNotFound() {
        System.out.println("getArrivalDateNotFound");
        ZonedDateTime arrivalDate = wecLinesTransportLegTranslator.getArrivalDate(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", arrivalDate);
    }

    /**
     * Test of getArrivalDate method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetArrivalDateSuccess() {
        System.out.println("getArrivalDateSuccess");
        ZonedDateTime expected = ZonedDateTime.parse("2017-05-05 19:00:00", DateTimeFormatter.
                ofPattern(WEC_LINES_SCHEDULE_DATE_PATTERN.getAttribute()).withZone(
                ZoneId.of(ZONE_ID_UTC.getAttribute())));
        ZonedDateTime arrivalDate = wecLinesTransportLegTranslator.getArrivalDate(getScheduleMap());
        Assert.assertEquals("Expected result - ", expected, arrivalDate);
    }

    /**
     * Test of getTransshipmentIndicator method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetTransshipmentIndicatorNull() {
        System.out.println("getTransshipmentIndicatorNull");
        Boolean transshipmentIndicator = wecLinesTransportLegTranslator.getTransshipmentIndicator(
                null);
        Assert.assertFalse("Expected false result ", transshipmentIndicator);
    }

    /**
     * Test of getTransshipmentIndicator method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetTransshipmentIndicatorNotFound() {
        System.out.println("getTransshipmentIndicatorNotFound");
        Boolean transshipmentIndicator = wecLinesTransportLegTranslator.getTransshipmentIndicator(
                EMPTY_HASH_MAP);
        Assert.assertFalse("Expected false result ", transshipmentIndicator);
    }

    /**
     * Test of getTransshipmentIndicator method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetTransshipmentIndicatorSuccess() {
        System.out.println("getTransshipmentIndicatorSuccess");
        Boolean transshipmentIndicator = wecLinesTransportLegTranslator.getTransshipmentIndicator(
                getScheduleMap());
        Assert.assertTrue("Expected true result ", transshipmentIndicator);
    }

    /**
     * Test of getTransitDuration method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetTransitDurationNull() {
        System.out.println("getTransitDurationNull");
        Integer transitDuration = wecLinesTransportLegTranslator.getTransitDuration(null);
        Assert.assertNull("Expected null result ", transitDuration);
    }

    /**
     * Test of getTransitDuration method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetTransitDurationNotFound() {
        System.out.println("getTransitDurationNotFound");
        Integer transitDuration = wecLinesTransportLegTranslator.getTransitDuration(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", transitDuration);
    }

    /**
     * Test of getTransitDuration method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetTransitDurationSuccess() {
        System.out.println("getTransitDurationSuccess");
        int transitDuration = wecLinesTransportLegTranslator.getTransitDuration(getScheduleMap());
        Assert.assertEquals("Expected null result ", 3, transitDuration);
    }

    public Map<String, Object> getScheduleMap() {
        String scheduleMapString =
                "     [\n" +
                "    {\n" +
                "    \"sequence\": 1,\n" +
                "    \"serviceName\": \"NWC - Valencia (Levante Express)\",\n" +
                "    \"transportType\": \"Ocean Vessel\",\n" +
                "    \"transportName\": \"Washington\",\n" +
                "    \"conveyanceNumber\": \"NL715A\",\n" +
                "    \"transportID\": \"9398216\",\n" +
                "    \"departureUnloc\": \"NLRTM\",\n" +
                "    \"departureTerminal\": \"ECT-DDN\",\n" +
                "    \"departureDate\": \"2017-04-21 00:00:00\",\n" +
                "    \"arrivalUnloc\": \"ESVLC\",\n" +
                "    \"arrivalTerminal\": \"Noatum Container Terminal Valencia\",\n" +
                "    \"arrivalDate\": \"2017-05-05 19:00:00\",\n" +
                "    \"transitDuration\": 3,\n" +
                "    \"transshipmentIndicator\": true\n" +
                "    }\n" +
                "  ]\n";
        try {
            List<Map<String, Object>> scheduleList = wecLinesTransportLegTranslatorFunctionMockUp.
                    getObjectMapper().readValue(scheduleMapString, List.class);
            return scheduleList.get(0);
        } catch (IOException ex) {
            Logger.getLogger(WecLinesScheduleTranslatorFunctionTest.class.getName()).log(
                    Level.SEVERE, "Initialization error loading sample map");
        }
        return null;
    }

}
