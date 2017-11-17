package com.inttra.mercury.oceanschedules.translator;

import java.io.IOException;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class for WecLinesTransportLegTranslator
 *
 */
public class WecLinesTransportLegTranslatorFunctionTest {

    private WecLinesTransportLegTranslatorFunction wecLinesTransportLegTranslator;
    private WecLinesTransportLegTranslatorFunctionMockUp wecLinesTransportLegTranslatorFunctionMockUp;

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
    public void testGetSequence() {
        System.out.println("getSequence");
        Integer sequence = wecLinesTransportLegTranslator.getSequence(null);
        Assert.assertNull("Expected null result ", sequence);
    }

    /**
     * Test of getTransportId method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetTransportId() {
        System.out.println("getTransportId");
        String transportId = wecLinesTransportLegTranslator.getTransportId(null);
        Assert.assertNull("Expected null result ", transportId);
    }

    /**
     * Test of getServiceName method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetServiceName() {
        System.out.println("getServiceName");
        String serviceName = wecLinesTransportLegTranslator.getServiceName(null);
        Assert.assertNull("Expected null result ", serviceName);
    }

    /**
     * Test of getTransportType method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetTransportType() {
        System.out.println("getTransportType");
        String transportType = wecLinesTransportLegTranslator.getTransportType(null);
        Assert.assertNull("Expected null result ", transportType);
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
     * Test of getConveyanceNumber method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetConveyanceNumber() {
        System.out.println("getConveyanceNumber");
        String conveyanceNumber = wecLinesTransportLegTranslator.getConveyanceNumber(null);
        Assert.assertNull("Expected null result ", conveyanceNumber);
    }

    /**
     * Test of getDepartureUnloc method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetDepartureUnloc() {
        System.out.println("getDepartureUnloc");
        String departureUnloc = wecLinesTransportLegTranslator.getDepartureUnloc(null);
        Assert.assertNull("Expected null result ", departureUnloc);
    }

    /**
     * Test of getDepartureCityName method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetDepartureCityName() {
        System.out.println("getDepartureCityName");
        String departureCityName = wecLinesTransportLegTranslator.getDepartureCityName(null);
        Assert.assertNull("Expected null result ", departureCityName);
    }

    /**
     * Test of getDepartureCountry method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetDepartureCountry() {
        System.out.println("getDepartureCountry");
        String departureCountry = wecLinesTransportLegTranslator.getDepartureCountry(null);
        Assert.assertNull("Expected null result ", departureCountry);
    }

    /**
     * Test of getDepartureSubdivision method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetDepartureSubdivision() {
        System.out.println("getDepartureSubdivision");
        String departureSubdivision = wecLinesTransportLegTranslator.getDepartureSubdivision(null);
        Assert.assertNull("Expected null result ", departureSubdivision);
    }

    /**
     * Test of getDepartureTerminal method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetDepartureTerminal() {
        System.out.println("getDepartureTerminal");
        String departureTerminal = wecLinesTransportLegTranslator.getDepartureTerminal(null);
        Assert.assertNull("Expected null result ", departureTerminal);
    }

    /**
     * Test of getDepartureDate method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetDepartureDate() {
        System.out.println("getDepartureDate");
        ZonedDateTime departureDate = wecLinesTransportLegTranslator.getDepartureDate(null);
        Assert.assertNull("Expected null result ", departureDate);
    }

    /**
     * Test of getArrivalUnloc method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetArrivalUnloc() {
        System.out.println("getArrivalUnloc");
        String arrivalUnloc = wecLinesTransportLegTranslator.getArrivalUnloc(null);
        Assert.assertNull("Expected null result ", arrivalUnloc);
    }

    /**
     * Test of getArrivalCityName method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetArrivalCityName() {
        System.out.println("getArrivalCityName");
        String arrivalCityName = wecLinesTransportLegTranslator.getArrivalCityName(null);
        Assert.assertNull("Expected null result ", arrivalCityName);
    }

    /**
     * Test of getArrivalCountry method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetArrivalCountry() {
        System.out.println("getArrivalCountry");
        String arrivalCountry = wecLinesTransportLegTranslator.getArrivalCountry(null);
        Assert.assertNull("Expected null result ", arrivalCountry);
    }

    /**
     * Test of getArrivalSubdivision method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetArrivalSubdivision() {
        System.out.println("getArrivalSubdivision");
        String arrivalSubdivision = wecLinesTransportLegTranslator.getArrivalSubdivision(null);
        Assert.assertNull("Expected null result ", arrivalSubdivision);
    }

    /**
     * Test of getArrivalTerminal method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetArrivalTerminal() {
        System.out.println("getArrivalTerminal");
        String arrivalTerminal = wecLinesTransportLegTranslator.getArrivalTerminal(null);
        Assert.assertNull("Expected null result ", arrivalTerminal);
    }

    /**
     * Test of getArrivalDate method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetArrivalDate() {
        System.out.println("getArrivalDate");
        ZonedDateTime arrivalDate = wecLinesTransportLegTranslator.getArrivalDate(null);
        Assert.assertNull("Expected null result ", arrivalDate);
    }

    /**
     * Test of getTransshipmentIndicator method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetTransshipmentIndicator() {
        System.out.println("getTransshipmentIndicator");
        Boolean transshipmentIndicator = wecLinesTransportLegTranslator.getTransshipmentIndicator(
                null);
        Assert.assertFalse("Expected false result ", transshipmentIndicator);
    }

    /**
     * Test of getTransitDuration method, of class WecLinesTransportLegTranslator.
     */
    @Test
    public void testGetTransitDuration() {
        System.out.println("getTransitDuration");
        Integer transitDuration = wecLinesTransportLegTranslator.getTransitDuration(null);
        Assert.assertNull("Expected null result ", transitDuration);
    }

    public Map<String, Object> getScheduleMap(String transportMode) {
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
                "    \"transshipmentIndicator\": false\n" +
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
