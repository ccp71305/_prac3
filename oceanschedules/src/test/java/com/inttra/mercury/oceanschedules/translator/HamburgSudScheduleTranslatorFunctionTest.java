package com.inttra.mercury.oceanschedules.translator;

import com.inttra.mercury.oceanschedules.util.HamburgSudScheduleResponseAttribute;
import com.inttra.mercury.oceanschedules.util.ScheduleType;
import java.io.IOException;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import junit.framework.Assert;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class for HamburgSudScheduleTranslatorFunctionTest
 *
 */
public class HamburgSudScheduleTranslatorFunctionTest {

    private HamburgSudScheduleTranslatorFunctionMockUp hamburgSudScheduleTranslatorMockUp;
    private HamburgSudScheduleTranslatorFunction hamburgSudScheduleTranslator;

    public HamburgSudScheduleTranslatorFunctionTest() {
    }

    @Before
    public void setUp() {
        hamburgSudScheduleTranslatorMockUp = new HamburgSudScheduleTranslatorFunctionMockUp();
        hamburgSudScheduleTranslator = new HamburgSudScheduleTranslatorFunction();
    }

    /**
     * Test of getScac method, of class HamburgSudScheduleTranslatorFunction.
     */
    @Test
    public void testGetScac() {
        System.out.println("getScac");
        String scac = hamburgSudScheduleTranslator.getScac(null);
        Assert.assertNull("Expected null result ", scac);
    }

    /**
     * Test of getCarrierName method, of class HamburgSudScheduleTranslatorFunction.
     */
    @Test
    public void testGetCarrierName() {
        System.out.println("getCarrierName");
        String carrierName = hamburgSudScheduleTranslator.getCarrierName(null);
        Assert.assertNull("Expected null result ", carrierName);
    }

    /**
     * Test of getServiceName method, of class HamburgSudScheduleTranslatorFunction.
     */
    @Test
    public void testGetServiceName() {
        System.out.println("getServiceName");
        String serviceName = hamburgSudScheduleTranslator.getServiceName(null);
        Assert.assertNull("Expected null result ", serviceName);
    }

    /**
     * Test of getVesselName method, of class HamburgSudScheduleTranslatorFunction.
     */
    @Test
    public void testGetVesselName() {
        System.out.println("getVesselName");
        String vesselName = hamburgSudScheduleTranslator.getVesselName(null);
        Assert.assertNull("Expected null result ", vesselName);
    }

    /**
     * Test of getVoyageNumber method, of class HamburgSudScheduleTranslatorFunction.
     */
    @Test
    public void testGetVoyageNumber() {
        System.out.println("getVoyageNumber");
        String voyageNumber = hamburgSudScheduleTranslator.getVoyageNumber(null);
        Assert.assertNull("Expected null result ", voyageNumber);
    }

    /**
     * Test of getImoNumber method, of class HamburgSudScheduleTranslatorFunction.
     */
    @Test
    public void testGetImoNumber() {
        System.out.println("getImoNumber");
        String imoNumber = hamburgSudScheduleTranslator.getImoNumber(null);
        Assert.assertNull("Expected null result ", imoNumber);
    }

    /**
     * Test of getOriginUnloc method, of class HamburgSudScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginUnloc() {
        System.out.println("getOriginUnloc");
        String originUnloc = hamburgSudScheduleTranslator.getOriginUnloc(null);
        Assert.assertNull("Expected null result ", originUnloc);
    }

    /**
     * Test of getOriginCountry method, of class HamburgSudScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginCountry() {
        System.out.println("getOriginCountry");
        String originCountry = hamburgSudScheduleTranslator.getOriginCountry(null);
        Assert.assertNull("Expected null result ", originCountry);
    }

    /**
     * Test of getOriginCityName method, of class HamburgSudScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginCityName() {
        System.out.println("getOriginCityName");
        String originCityName = hamburgSudScheduleTranslator.getOriginCityName(null);
        Assert.assertNull("Expected null result ", originCityName);
    }

    /**
     * Test of getOriginSubdivision method, of class HamburgSudScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginSubdivision() {
        System.out.println("getOriginSubdivision");
        String originSubdivision = hamburgSudScheduleTranslator.getOriginSubdivision(null);
        Assert.assertNull("Expected null result ", originSubdivision);
    }

    /**
     * Test of getOriginTerminal method, of class HamburgSudScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginTerminal() {
        System.out.println("getOriginTerminal");
        String originTerminal = hamburgSudScheduleTranslator.getOriginTerminal(null);
        Assert.assertNull("Expected null result ", originTerminal);
    }

    /**
     * Test of getDestinationUnloc method, of class HamburgSudScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationUnloc() {
        System.out.println("getDestinationUnloc");
        String destinationUnloc = hamburgSudScheduleTranslator.getDestinationUnloc(null);
        Assert.assertNull("Expected null result ", destinationUnloc);
    }

    /**
     * Test of getDestinationCountry method, of class HamburgSudScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationCountry() {
        System.out.println("getDestinationCountry");
        String destinationCountry = hamburgSudScheduleTranslator.getDestinationCountry(null);
        Assert.assertNull("Expected null result ", destinationCountry);
    }

    /**
     * Test of getDestinationSubdivision method, of class HamburgSudScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationSubdivision() {
        System.out.println("getDestinationSubdivision");
        String destinationSubdivision = hamburgSudScheduleTranslator.getDestinationSubdivision(null);
        Assert.assertNull("Expected null result ", destinationSubdivision);
    }

    /**
     * Test of getDestinationCityName method, of class HamburgSudScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationCityName() {
        System.out.println("getDestinationCityName");
        String destinationCityName = hamburgSudScheduleTranslator.getDestinationCityName(null);
        Assert.assertNull("Expected null result ", destinationCityName);
    }

    /**
     * Test of getDestinationTerminal method, of class HamburgSudScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationTerminal() {
        System.out.println("getDestinationTerminal");
        String destinationTerminal = hamburgSudScheduleTranslator.getDestinationTerminal(null);
        Assert.assertNull("Expected null result ", destinationTerminal);
    }

    /**
     * Test of getOriginDepartureDate method, of class HamburgSudScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginDepartureDate() {
        System.out.println("getOriginDepartureDate");
        ZonedDateTime originDepartureDate = hamburgSudScheduleTranslator.
                getOriginDepartureDate(null);
        Assert.assertNull("Expected null result ", originDepartureDate);
    }

    /**
     * Test of getDestinationArrivalDate method, of class HamburgSudScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationArrivalDate() {
        System.out.println("getDestinationArrivalDate");
        ZonedDateTime destinationArrivalDate = hamburgSudScheduleTranslator.
                getDestinationArrivalDate(null);
        Assert.assertNull("Expected null result ", destinationArrivalDate);
    }

    /**
     * Test of getTerminalCutoff method, of class HamburgSudScheduleTranslatorFunction.
     */
    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetTerminalCutoffNull() throws IndexOutOfBoundsException {
        System.out.println("getTerminalCutoffNull");
        hamburgSudScheduleTranslator.getTerminalCutoff(null);
    }

    /**
     * Test of getEstimatedTerminalCutoff method, of class HamburgSudScheduleTranslatorFunction.
     */
    @Test
    public void testGetEstimatedTerminalCutoff() {
        System.out.println("getEstiamtedTerminalCutoff");
        ZonedDateTime estimatedTerminalCutoff = hamburgSudScheduleTranslator.
                getEstimatedTerminalCutoff(null);
        Assert.assertNull("Expected null result ", estimatedTerminalCutoff);
    }

    /**
     * Test of getBkCutoff method, of class HamburgSudScheduleTranslatorFunction.
     */
    @Test
    public void testGetBkCutoff() {
        System.out.println("getBkCutoff");
        ZonedDateTime bkCutoff = hamburgSudScheduleTranslator.getBkCutoff(null);
        Assert.assertNull("Expected null result ", bkCutoff);
    }

    /**
     * Test of getSiCutoff method, of class HamburgSudScheduleTranslatorFunction.
     */
    @Test
    public void testGetSiCutoff() {
        System.out.println("getSiCutoff");
        ZonedDateTime siCutoff = hamburgSudScheduleTranslator.getSiCutoff(null);
        Assert.assertNull("Expected null result ", siCutoff);
    }

    /**
     * Test of getHazBkCutoff method, of class HamburgSudScheduleTranslatorFunction.
     */
    @Test
    public void testGetHazBkCutoff() {
        System.out.println("getHazBkCutoff");
        ZonedDateTime hazBkCutoff = hamburgSudScheduleTranslator.getHazBkCutoff(null);
        Assert.assertNull("Expected null result ", hazBkCutoff);
    }

    /**
     * Test of getVgmCutoff method, of class HamburgSudScheduleTranslatorFunction.
     */
    @Test
    public void testGetVgmCutoff() {
        System.out.println("getVgmCutoff");
        ZonedDateTime vgmCutoff = hamburgSudScheduleTranslator.getVgmCutoff(null);
        Assert.assertNull("Expected null result ", vgmCutoff);
    }

    /**
     * Test of getReeferCutoff method, of class HamburgSudScheduleTranslatorFunction.
     */
    @Test
    public void testGetReeferCutoff() {
        System.out.println("getReeferCutoff");
        ZonedDateTime reeferCutoff = hamburgSudScheduleTranslator.getReeferCutoff(null);
        Assert.assertNull("Expected null result ", reeferCutoff);
    }

    /**
     * Test of getTotalDuration method, of class HamburgSudScheduleTranslatorFunction.
     */
    @Test
    public void testGetTotalDuration() {
        System.out.println("getTotalDuration");
        Integer totalDuration = hamburgSudScheduleTranslator.getTotalDuration(null);
        Assert.assertNull("Expected null result ", totalDuration);
    }

    /**
     * Test of getScheduleType method, of class HamburgSudScheduleTranslatorFunction.
     */
    @Test
    public void testGetScheduleType() {
        System.out.println("getScheduleType");
        String scheduleType = hamburgSudScheduleTranslator.getScheduleType(null);
        Assert.assertEquals("Expected direct only result ", ScheduleType.DIRECT.getType(),
                scheduleType);
    }

    /**
     * Test of getTransportLegs method, of class HamburgSudScheduleTranslatorFunction.
     */
    @Test
    public void testGetTransportLegs() {
        System.out.println("getTransportLegs");
        Map<String, Object> scheduleMap = getScheduleMap();
        List<Map<String, Object>> expectedLegs = (ArrayList<Map<String, Object>>) scheduleMap.get(
                HamburgSudScheduleResponseAttribute.LEG.getAttribute());
        List<Map<String, Object>> transportLegs = hamburgSudScheduleTranslator.getTransportLegs(
                scheduleMap);
        Assert.assertEquals("Expected legs to match ", expectedLegs, transportLegs);
    }

    /**
     * Test of getTransportLegTranslator method, of class HamburgSudScheduleTranslatorFunction.
     */
    @Test
    public void testGetTransportLegTranslator() {
        System.out.println("getTransportLegTranslator");
        TransportLegTranslatorFunction transportLegTranslator = hamburgSudScheduleTranslator.
                getTransportLegTranslatorFunction();
        Assert.assertTrue("Expected HamburgSudTransportLegTranslator implementation ",
                transportLegTranslator instanceof HamburgSudTransportLegTranslatorFunction);
    }

    /**
     * Test of getTerminalCutOff method, of class HamburgSudScheduleTranslatorFunction.
     */
    @Test
    public void testGetTerminalCutOffSuccess() {
        System.out.println("getTerminalCutOffSuccess");
        Map<String, Object> scheduleMap = getScheduleMap();
        ZonedDateTime terminalCutOff = hamburgSudScheduleTranslator.getTerminalCutoff(scheduleMap);
        Assert.assertEquals("Expected Terminal CutOff to be 2017-03-09T08:01:00Z", ZonedDateTime.parse("2017-03-09T08:01:00Z", DateTimeFormatter.ISO_DATE_TIME), terminalCutOff);
    }

    public Map<String, Object> getScheduleMap() {
        String scheduleMapString = "[{\n" +
                "    \"routing\": {\n" +
                "      \"commercialTransitTime\": 1,\n" +
                "      \"totalTransitTime\": 2,\n" +
                "      \"idleTime\": 1\n" +
                "    },\n" +
                "    \"leg\": [\n" +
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
                "        \"transportMode\": \"Liner\",\n" +
                "        \"isTransshipment\": \"false\",\n" +
                "        \"duration\": 20,\n" +
                "        \"cargoCutOffLT\": \"2017-03-09T09:01:00+01:00\",\n" +
                "        \"cargoCutOffUTC\": \"2017-03-09T08:01:00Z\",\n" +
                "        \"expectedDepartureLT\": \"2017-03-11T02:19:00+01:00\",\n" +
                "        \"expectedDepartureUTC\": \"2017-03-11T01:19:00Z\",\n" +
                "        \"expectedArrivalLT\": \"2017-04-12T17:00:00-07:00\",\n" +
                "        \"expectedArrivalUTC\": \"2017-04-13T00:00:00Z\",\n" +
                "        \"cargoAvailabilityLT\": \"2017-04-14T08:00:00-07:00\",\n" +
                "        \"cargoAvailabilityUTC\": \"2017-04-14T15:00:00Z\",\n" +
                "        \"vessel\": {\n" +
                "          \"name\": \"SEASPAN RIO DE JANEIRO\",\n" +
                "          \"imo\": \"9301847\",\n" +
                "          \"voyage\": \"709W\"\n" +
                "        }\n" +
                "      }\n" +
                "    ],\n" +
                "    \"products\": {\n" +
                "      \"equipmentSize\": [\n" +
                "        \"20\",\n" +
                "        \"40\"\n" +
                "      ],\n" +
                "      \"equipmentType\": [\n" +
                "        \"GeneralPurpose\"\n" +
                "      ],\n" +
                "      \"tariffCommodities\": [],\n" +
                "      \"scac\": [\n" +
                "        \"SUDU\",\n" +
                "        \"ANRM\"\n" +
                "      ]\n" +
                "    }\n" +
                "  }]";
        try {
            List<Map<String, Object>> scheduleList = hamburgSudScheduleTranslatorMockUp.
                    getObjectMapper().readValue(scheduleMapString, List.class);
            return scheduleList.get(0);
        } catch (IOException ex) {
            Logger.getLogger(HamburgSudScheduleTranslatorFunctionTest.class.getName()).log(
                    Level.SEVERE, "Initialization error loading sample map");
        }
        return null;
    }
}
