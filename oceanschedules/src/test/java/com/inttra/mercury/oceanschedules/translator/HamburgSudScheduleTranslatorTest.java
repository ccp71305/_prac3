package com.inttra.mercury.oceanschedules.translator;

import com.inttra.mercury.oceanschedules.util.HamburgSudScheduleDataResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import junit.framework.Assert;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class for HamburgSudScheduleTranslatorTest
 * 
 */
public class HamburgSudScheduleTranslatorTest {
    
    private HamburgSudScheduleTranslatorMockUp hamburgSudScheduleTranslatorMockUp;
    private HamburgSudScheduleTranslator hamburgSudScheduleTranslator;
    
    public HamburgSudScheduleTranslatorTest() {
    }
    
    @Before
    public void setUp() {
        hamburgSudScheduleTranslatorMockUp = new HamburgSudScheduleTranslatorMockUp();
        hamburgSudScheduleTranslator = new HamburgSudScheduleTranslator();
    }
    
    /**
     * Test of getScac method, of class HamburgSudScheduleTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetScac() throws UnsupportedOperationException {
        System.out.println("getScac");
        hamburgSudScheduleTranslator.getScac(null);
    }

    /**
     * Test of getCarrierName method, of class HamburgSudScheduleTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetCarrierName() throws UnsupportedOperationException {
        System.out.println("getCarrierName");
        hamburgSudScheduleTranslator.getCarrierName(null);
    }

    /**
     * Test of getServiceName method, of class HamburgSudScheduleTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetServiceName() throws UnsupportedOperationException {
        System.out.println("getServiceName");
        hamburgSudScheduleTranslator.getServiceName(null);
    }

    /**
     * Test of getVesselName method, of class HamburgSudScheduleTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetVesselName() throws UnsupportedOperationException {
        System.out.println("getVesselName");
        hamburgSudScheduleTranslator.getVesselName(null);
    }

    /**
     * Test of getVoyageNumber method, of class HamburgSudScheduleTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetVoyageNumber() throws UnsupportedOperationException {
        System.out.println("getVoyageNumber");
        hamburgSudScheduleTranslator.getVoyageNumber(null);
    }

    /**
     * Test of getImoNumber method, of class HamburgSudScheduleTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetImoNumber() throws UnsupportedOperationException {
        System.out.println("getImoNumber");
        hamburgSudScheduleTranslator.getImoNumber(null);
    }

    /**
     * Test of getOriginUnloc method, of class HamburgSudScheduleTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetOriginUnloc() throws UnsupportedOperationException {
        System.out.println("getOriginUnloc");
        hamburgSudScheduleTranslator.getOriginUnloc(null);
    }

    /**
     * Test of getOriginCountry method, of class HamburgSudScheduleTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetOriginCountry() throws UnsupportedOperationException {
        System.out.println("getOriginCountry");
        hamburgSudScheduleTranslator.getOriginCountry(null);
    }

    /**
     * Test of getOriginCityName method, of class HamburgSudScheduleTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetOriginCityName() throws UnsupportedOperationException {
        System.out.println("getOriginCityName");
        hamburgSudScheduleTranslator.getOriginCityName(null);
    }

    /**
     * Test of getOriginSubdivision method, of class HamburgSudScheduleTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetOriginSubdivision() throws UnsupportedOperationException {
        System.out.println("getOriginSubdivision");
        hamburgSudScheduleTranslator.getOriginSubdivision(null);
    }

    /**
     * Test of getOriginTerminal method, of class HamburgSudScheduleTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetOriginTerminal() throws UnsupportedOperationException {
        System.out.println("getOriginTerminal");
        hamburgSudScheduleTranslator.getOriginTerminal(null);
    }

    /**
     * Test of getDestinationUnloc method, of class HamburgSudScheduleTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetDestinationUnloc() throws UnsupportedOperationException {
        System.out.println("getDestinationUnloc");
        hamburgSudScheduleTranslator.getDestinationUnloc(null);
    }

    /**
     * Test of getDestinationCountry method, of class HamburgSudScheduleTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetDestinationCountry() throws UnsupportedOperationException {
        System.out.println("getDestinationCountry");
        hamburgSudScheduleTranslator.getDestinationCountry(null);
    }

    /**
     * Test of getDestinationSubdivision method, of class HamburgSudScheduleTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetDestinationSubdivision() throws UnsupportedOperationException {
        System.out.println("getDestinationSubdivision");
        hamburgSudScheduleTranslator.getDestinationSubdivision(null);
    }

    /**
     * Test of getDestinationCityName method, of class HamburgSudScheduleTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetDestinationCityName() throws UnsupportedOperationException {
        System.out.println("getDestinationCityName");
        hamburgSudScheduleTranslator.getDestinationCityName(null);
    }

    /**
     * Test of getDestinationTerminal method, of class HamburgSudScheduleTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetDestinationTerminal() throws UnsupportedOperationException {
        System.out.println("getDestinationTerminal");
        hamburgSudScheduleTranslator.getDestinationTerminal(null);
    }

    /**
     * Test of getOriginDepartureDate method, of class HamburgSudScheduleTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetOriginDepartureDate() throws UnsupportedOperationException {
        System.out.println("getOriginDepartureDate");
        hamburgSudScheduleTranslator.getOriginDepartureDate(null);
    }

    /**
     * Test of getDestinationArrivalDate method, of class HamburgSudScheduleTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetDestinationArrivalDate() throws UnsupportedOperationException {
        System.out.println("getDestinationArrivalDate");
        hamburgSudScheduleTranslator.getDestinationArrivalDate(null);
    }

    /**
     * Test of getTerminalCutoff method, of class HamburgSudScheduleTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetTerminalCutoff() throws UnsupportedOperationException {
        System.out.println("getTerminalCutoff");
        hamburgSudScheduleTranslator.getTerminalCutoff(null);
    }

    /**
     * Test of getBkCutoff method, of class HamburgSudScheduleTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetBkCutoff() throws UnsupportedOperationException {
        System.out.println("getBkCutoff");
        hamburgSudScheduleTranslator.getBkCutoff(null);
    }

    /**
     * Test of getSiCutoff method, of class HamburgSudScheduleTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetSiCutoff() throws UnsupportedOperationException {
        System.out.println("getSiCutoff");
        hamburgSudScheduleTranslator.getSiCutoff(null);
    }

    /**
     * Test of getHazBkCutoff method, of class HamburgSudScheduleTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetHazBkCutoff() throws UnsupportedOperationException {
        System.out.println("getHazBkCutoff");
        hamburgSudScheduleTranslator.getHazBkCutoff(null);
    }

    /**
     * Test of getVgmCutoff method, of class HamburgSudScheduleTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetVgmCutoff() throws UnsupportedOperationException {
        System.out.println("getVgmCutoff");
        hamburgSudScheduleTranslator.getVgmCutoff(null);
    }

    /**
     * Test of getReeferCutoff method, of class HamburgSudScheduleTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetReeferCutoff() throws UnsupportedOperationException {
        System.out.println("getReeferCutoff");
        hamburgSudScheduleTranslator.getReeferCutoff(null);
    }

    /**
     * Test of getTotalDuration method, of class HamburgSudScheduleTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetTotalDuration() throws UnsupportedOperationException {
        System.out.println("getTotalDuration");
        hamburgSudScheduleTranslator.getTotalDuration(null);
    }

    /**
     * Test of getScheduleType method, of class HamburgSudScheduleTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetScheduleType() throws UnsupportedOperationException {
        System.out.println("getScheduleType");
        hamburgSudScheduleTranslator.getScheduleType(null);
    }

    /**
     * Test of getTransportLegs method, of class HamburgSudScheduleTranslator.
     */
    @Test
    public void testGetTransportLegs() {
        System.out.println("getTransportLegs");
        Map<String, Object> scheduleMap = getScheduleMap();
        List<Map<String, Object>> expectedLegs = (ArrayList<Map<String, Object>>) scheduleMap.get(HamburgSudScheduleDataResponse.LEG.getAttribute());
        List<Map<String, Object>> transportLegs = hamburgSudScheduleTranslator.getTransportLegs(scheduleMap);
        Assert.assertEquals("Expected legs to match ", expectedLegs, transportLegs);
    }

    /**
     * Test of getTransportLegTranslator method, of class HamburgSudScheduleTranslator.
     */
    @Test
    public void testGetTransportLegTranslator() {
        System.out.println("getTransportLegTranslator");
        TransportLegTranslator transportLegTranslator = hamburgSudScheduleTranslator.getTransportLegTranslator();
        Assert.assertTrue("Expected HamburgSudTransportLegTranslator implementation ", transportLegTranslator instanceof HamburgSudTransportLegTranslator);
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
            List<Map<String, Object>> scheduleList = hamburgSudScheduleTranslatorMockUp.getObjectMapper().readValue(scheduleMapString, List.class);
            return scheduleList.get(0);
        } catch (IOException ex) {
            Logger.getLogger(HamburgSudScheduleTranslatorTest.class.getName()).log(Level.SEVERE, "Initialization error loading sample map");
        }
        return null;
    }
}
