package com.inttra.mercury.oceanschedules.translator;

import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.IOException;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Test class for HamburgSudTransportLegTranslator
 *
 */
@RunWith(JMockit.class)
public class HamburgSudTransportLegTranslatorFunctionTest {

    private HamburgSudTransportLegTranslatorFunction hamburgSudTransportLegTranslator;
    private HamburgSudTransportLegTranslatorFunctionMockUp hamburgSudTransportLegTranslatorFunctionMockUp;

    public HamburgSudTransportLegTranslatorFunctionTest() {
    }

    @Before
    public void setUp() {
        hamburgSudTransportLegTranslator = new HamburgSudTransportLegTranslatorFunction();
        hamburgSudTransportLegTranslatorFunctionMockUp = new HamburgSudTransportLegTranslatorFunctionMockUp();
    }

    /**
     * Test of getSequence method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetSequence() {
        System.out.println("getSequence");
        Integer sequence = hamburgSudTransportLegTranslator.getSequence(null);
        Assert.assertNull("Expected null result ", sequence);
    }

    /**
     * Test of getTransportId method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetTransportId() {
        System.out.println("getTransportId");
        String transportId = hamburgSudTransportLegTranslator.getTransportId(null);
        Assert.assertNull("Expected null result ", transportId);
    }

    /**
     * Test of getServiceName method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetServiceName() {
        System.out.println("getServiceName");
        String serviceName = hamburgSudTransportLegTranslator.getServiceName(null);
        Assert.assertNull("Expected null result ", serviceName);
    }

    /**
     * Test of getTransportType method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetTransportType() {
        System.out.println("getTransportType");
        String transportType = hamburgSudTransportLegTranslator.getTransportType(null);
        Assert.assertNull("Expected null result ", transportType);
    }

    /**
     * Test of getTranportName method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetTransportNameNull() {
        System.out.println("getTransportName");
        String transportName = hamburgSudTransportLegTranslator.getTransportName(null);
        Assert.assertNull("Expected null result ", transportName);
    }

    /**
     * Test of getTransportName - No vessel, transport mode is Feeder
     */
    @Test
    public void testGetTransportNameNoVesselFeederTransportSuccess() {
        System.out.println("getTransportName");
        String transportMode = "Feeder";
        Map<String, Object> scheduleMap = getScheduleMap(transportMode);
        String vesselName = hamburgSudTransportLegTranslator.getTransportName(scheduleMap);
        Assert.assertEquals("Expected vesselName to be " + transportMode, transportMode, vesselName);
    }

    /**
     * Test of getTransportName - No vessel, transport mode is Truck
     */
    @Test
    public void testGetTransportNameNoVesselNonFeederTransportSuccess() {
        String transportMode = "Truck";
        Map<String, Object> scheduleMap = getScheduleMap(transportMode);
        String vesselName = hamburgSudTransportLegTranslator.getTransportName(scheduleMap);
        Assert.assertEquals("Expected vesselName to be " + transportMode, transportMode, vesselName);
    }

    /**
     * Test of getConveyanceNumber method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetConveyanceNumber() {
        System.out.println("getConveyanceNumber");
        String conveyanceNumber = hamburgSudTransportLegTranslator.getConveyanceNumber(null);
        Assert.assertNull("Expected null result ", conveyanceNumber);
    }

    /**
     * Test of getDepartureUnloc method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetDepartureUnloc() {
        System.out.println("getDepartureUnloc");
        String departureUnloc = hamburgSudTransportLegTranslator.getDepartureUnloc(null);
        Assert.assertNull("Expected null result ", departureUnloc);
    }

    /**
     * Test of getDepartureCityName method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetDepartureCityName() {
        System.out.println("getDepartureCityName");
        String departureCityName = hamburgSudTransportLegTranslator.getDepartureCityName(null);
        Assert.assertNull("Expected null result ", departureCityName);
    }

    /**
     * Test of getDepartureCountry method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetDepartureCountry() {
        System.out.println("getDepartureCountry");
        String departureCountry = hamburgSudTransportLegTranslator.getDepartureCountry(null);
        Assert.assertNull("Expected null result ", departureCountry);
    }

    /**
     * Test of getDepartureSubdivision method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetDepartureSubdivision() {
        System.out.println("getDepartureSubdivision");
        String departureSubdivision = hamburgSudTransportLegTranslator.getDepartureSubdivision(null);
        Assert.assertNull("Expected null result ", departureSubdivision);
    }

    /**
     * Test of getDepartureTerminal method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetDepartureTerminal() {
        System.out.println("getDepartureTerminal");
        String departureTerminal = hamburgSudTransportLegTranslator.getDepartureTerminal(null);
        Assert.assertNull("Expected null result ", departureTerminal);
    }

    /**
     * Test of getDepartureDate method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetDepartureDate() {
        System.out.println("getDepartureDate");
        ZonedDateTime departureDate = hamburgSudTransportLegTranslator.getDepartureDate(null);
        Assert.assertNull("Expected null result ", departureDate);
    }

    /**
     * Test of getArrivalUnloc method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetArrivalUnloc() {
        System.out.println("getArrivalUnloc");
        String arrivalUnloc = hamburgSudTransportLegTranslator.getArrivalUnloc(null);
        Assert.assertNull("Expected null result ", arrivalUnloc);
    }

    /**
     * Test of getArrivalCityName method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetArrivalCityName() {
        System.out.println("getArrivalCityName");
        String arrivalCityName = hamburgSudTransportLegTranslator.getArrivalCityName(null);
        Assert.assertNull("Expected null result ", arrivalCityName);
    }

    /**
     * Test of getArrivalCountry method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetArrivalCountry() {
        System.out.println("getArrivalCountry");
        String arrivalCountry = hamburgSudTransportLegTranslator.getArrivalCountry(null);
        Assert.assertNull("Expected null result ", arrivalCountry);
    }

    /**
     * Test of getArrivalSubdivision method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetArrivalSubdivision() {
        System.out.println("getArrivalSubdivision");
        String arrivalSubdivision = hamburgSudTransportLegTranslator.getArrivalSubdivision(null);
        Assert.assertNull("Expected null result ", arrivalSubdivision);
    }

    /**
     * Test of getArrivalTerminal method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetArrivalTerminal() {
        System.out.println("getArrivalTerminal");
        String arrivalTerminal = hamburgSudTransportLegTranslator.getArrivalTerminal(null);
        Assert.assertNull("Expected null result ", arrivalTerminal);
    }

    /**
     * Test of getArrivalDate method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetArrivalDate() {
        System.out.println("getArrivalDate");
        ZonedDateTime arrivalDate = hamburgSudTransportLegTranslator.getArrivalDate(null);
        Assert.assertNull("Expected null result ", arrivalDate);
    }

    /**
     * Test of getTransshipmentIndicator method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetTransshipmentIndicator() {
        System.out.println("getTransshipmentIndicator");
        Boolean transshipmentIndicator = hamburgSudTransportLegTranslator.getTransshipmentIndicator(
                null);
        Assert.assertFalse("Expected false result ", transshipmentIndicator);
    }

    /**
     * Test of getTransitDuration method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetTransitDuration() {
        System.out.println("getTransitDuration");
        Integer transitDuration = hamburgSudTransportLegTranslator.getTransitDuration(null);
        Assert.assertNull("Expected null result ", transitDuration);
    }

    public Map<String, Object> getScheduleMap(String transportMode) {
        String scheduleMapString =
                "     [\n" +
                "      {\n" +
                "        \"from\": {\n" +
                "          \"unlocode\": \"ITGOA\",\n" +
                "          \"facilityCode\": \"\",\n" +
                "          \"facilityName\": \"\"\n" +
                "        },\n" +
                "        \"to\": {\n" +
                "          \"unlocode\": \"USSEA\",\n" +
                "          \"facilityCode\": \"\",\n" +
                "          \"facilityName\": \"\"\n" +
                "        },\n" +
                "        \"transportMode\": \"" + transportMode + "\",\n" +
                "        \"isTransshipment\": \"false\",\n" +
                "        \"duration\": 20,\n" +
                "        \"cargoCutOffLT\": \"2017-03-09T09:01:00+01:00\",\n" +
                "        \"cargoCutOffUTC\": \"2017-03-09T08:01:00Z\",\n" +
                "        \"expectedDepartureLT\": \"2017-03-11T02:19:00+01:00\",\n" +
                "        \"expectedDepartureUTC\": \"2017-03-11T01:19:00Z\",\n" +
                "        \"expectedArrivalLT\": \"2017-04-12T17:00:00-07:00\",\n" +
                "        \"expectedArrivalUTC\": \"2017-04-13T00:00:00Z\",\n" +
                "        \"cargoAvailabilityLT\": \"2017-04-14T08:00:00-07:00\",\n" +
                "        \"cargoAvailabilityUTC\": \"2017-04-14T15:00:00Z\"\n" +
                "      }\n" +
                "    ]\n";
        try {
            List<Map<String, Object>> scheduleList = hamburgSudTransportLegTranslatorFunctionMockUp.
                    getObjectMapper().readValue(scheduleMapString, List.class);
            return scheduleList.get(0);
        } catch (IOException ex) {
            Logger.getLogger(HamburgSudScheduleTranslatorFunctionTest.class.getName()).log(
                    Level.SEVERE, "Initialization error loading sample map");
        }
        return null;
    }

}
