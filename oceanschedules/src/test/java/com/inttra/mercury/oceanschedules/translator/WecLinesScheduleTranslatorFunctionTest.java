package com.inttra.mercury.oceanschedules.translator;

import static com.inttra.mercury.oceanschedules.util.TimeAttribute.WEC_LINES_SCHEDULE_DATE_PATTERN;
import static com.inttra.mercury.oceanschedules.util.TimeAttribute.ZONE_ID_UTC;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.LEGS;
import java.io.IOException;
import java.time.ZoneId;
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
 * Test class for WecLinesScheduleTranslatorFunctionTest
 *
 */
public class WecLinesScheduleTranslatorFunctionTest {

    private WecLinesScheduleTranslatorFunctionMockUp wecLinesScheduleTranslatorMockUp;
    private WecLinesScheduleTranslatorFunction wecLinesScheduleTranslator;

    public WecLinesScheduleTranslatorFunctionTest() {
    }

    @Before
    public void setUp() {
        wecLinesScheduleTranslatorMockUp = new WecLinesScheduleTranslatorFunctionMockUp();
        wecLinesScheduleTranslator = new WecLinesScheduleTranslatorFunction();
    }

    /**
     * Test of getScac method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetScacNull() {
        System.out.println("getScacNull");
        String scac = wecLinesScheduleTranslator.getScac(null);
        Assert.assertNull("Expected null result ", scac);
    }

    /**
     * Test of getScac method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetScacSuccess() {
        System.out.println("getScacSuccess");
        String scac = wecLinesScheduleTranslator.getScac(getScheduleMap());
        Assert.assertEquals("Expected result - WECC ", "WECC", scac);
    }

    /**
     * Test of getCarrierName method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetCarrierNameNull() {
        System.out.println("getCarrierNameNull");
        String carrierName = wecLinesScheduleTranslator.getCarrierName(null);
        Assert.assertNull("Expected null result ", carrierName);
    }

    /**
     * Test of getCarrierName method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetCarrierNameSuccess() {
        System.out.println("getCarrierNameSuccess");
        String carrierName = wecLinesScheduleTranslator.getCarrierName(getScheduleMap());
        Assert.assertEquals("Expected result - W.E.C. Lines B.V.", "W.E.C. Lines B.V.", carrierName);
    }

    /**
     * Test of getServiceName method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetServiceNameNull() {
        System.out.println("getServiceNameNull");
        String serviceName = wecLinesScheduleTranslator.getServiceName(null);
        Assert.assertNull("Expected null result ", serviceName);
    }

    /**
     * Test of getServiceName method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetServiceNameSuccess() {
        System.out.println("getServiceNameSuccess");
        String serviceName = wecLinesScheduleTranslator.getServiceName(getScheduleMap());
        Assert.assertEquals("Expected result - NWC - Valencia (Levante Express)",
                "NWC - Valencia (Levante Express)", serviceName);
    }

    /**
     * Test of getVesselName method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetVesselNameNull() {
        System.out.println("getVesselNameNull");
        String vesselName = wecLinesScheduleTranslator.getVesselName(null);
        Assert.assertNull("Expected null result ", vesselName);
    }

    /**
     * Test of getVesselName method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetVesselNameSuccess() {
        System.out.println("getVesselNameSuccess");
        String vesselName = wecLinesScheduleTranslator.getVesselName(getScheduleMap());
        Assert.assertEquals("Expected result - Washington", "Washington", vesselName);
    }

    /**
     * Test of getVoyageNumber method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetVoyageNumberNull() {
        System.out.println("getVoyageNumber");
        String voyageNumber = wecLinesScheduleTranslator.getVoyageNumber(null);
        Assert.assertNull("Expected null result ", voyageNumber);
    }

    /**
     * Test of getVoyageNumber method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetVoyageNumberSuccess() {
        System.out.println("getVoyageNumberSuccess");
        String voyageNumber = wecLinesScheduleTranslator.getVoyageNumber(getScheduleMap());
        Assert.assertEquals("Expected result - NL715A", "NL715A", voyageNumber);
    }

    /**
     * Test of getImoNumber method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetImoNumberNull() {
        System.out.println("getImoNumberNull");
        String imoNumber = wecLinesScheduleTranslator.getImoNumber(null);
        Assert.assertNull("Expected null result ", imoNumber);
    }

    /**
     * Test of getImoNumber method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetImoNumberSuccess() {
        System.out.println("getImoNumberSuccess");
        String imoNumber = wecLinesScheduleTranslator.getImoNumber(getScheduleMap());
        Assert.assertEquals("Expected result - 9398216", "9398216", imoNumber);
    }

    /**
     * Test of getOriginUnloc method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginUnlocNull() {
        System.out.println("getOriginUnlocNull");
        String originUnloc = wecLinesScheduleTranslator.getOriginUnloc(null);
        Assert.assertNull("Expected null result ", originUnloc);
    }

    /**
     * Test of getOriginUnloc method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginUnlocSuccess() {
        System.out.println("getOriginUnlocSuccess");
        String originUnloc = wecLinesScheduleTranslator.getOriginUnloc(getScheduleMap());
        Assert.assertEquals("Expected result - NLRTM", "NLRTM", originUnloc);
    }

    /**
     * Test of getOriginCountry method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginCountryNull() {
        System.out.println("getOriginCountryNull");
        String originCountry = wecLinesScheduleTranslator.getOriginCountry(null);
        Assert.assertNull("Expected null result ", originCountry);
    }

    /**
     * Test of getOriginCityName method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginCityNameNull() {
        System.out.println("getOriginCityNameNull");
        String originCityName = wecLinesScheduleTranslator.getOriginCityName(null);
        Assert.assertNull("Expected null result ", originCityName);
    }

    /**
     * Test of getOriginSubdivision method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginSubdivision() {
        System.out.println("getOriginSubdivision");
        String originSubdivision = wecLinesScheduleTranslator.getOriginSubdivision(null);
        Assert.assertNull("Expected null result ", originSubdivision);
    }

    /**
     * Test of getOriginTerminal method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginTerminal() {
        System.out.println("getOriginTerminal");
        String originTerminal = wecLinesScheduleTranslator.getOriginTerminal(null);
        Assert.assertNull("Expected null result ", originTerminal);
    }

    /**
     * Test of getDestinationUnloc method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationUnlocNull() {
        System.out.println("getDestinationUnlocNull");
        String destinationUnloc = wecLinesScheduleTranslator.getDestinationUnloc(null);
        Assert.assertNull("Expected null result ", destinationUnloc);
    }

    /**
     * Test of getDestinationUnloc method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationUnlocSuccess() {
        System.out.println("getDestinationUnlocSuccess");
        String destinationUnloc = wecLinesScheduleTranslator.getDestinationUnloc(getScheduleMap());
        Assert.assertEquals("Expected result - ", "ITGOA", destinationUnloc);
    }

    /**
     * Test of getDestinationCountry method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationCountry() {
        System.out.println("getDestinationCountry");
        String destinationCountry = wecLinesScheduleTranslator.getDestinationCountry(null);
        Assert.assertNull("Expected null result ", destinationCountry);
    }

    /**
     * Test of getDestinationSubdivision method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationSubdivision() {
        System.out.println("getDestinationSubdivision");
        String destinationSubdivision = wecLinesScheduleTranslator.getDestinationSubdivision(null);
        Assert.assertNull("Expected null result ", destinationSubdivision);
    }

    /**
     * Test of getDestinationCityName method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationCityName() {
        System.out.println("getDestinationCityName");
        String destinationCityName = wecLinesScheduleTranslator.getDestinationCityName(null);
        Assert.assertNull("Expected null result ", destinationCityName);
    }

    /**
     * Test of getDestinationTerminal method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationTerminal() {
        System.out.println("getDestinationTerminal");
        String destinationTerminal = wecLinesScheduleTranslator.getDestinationTerminal(null);
        Assert.assertNull("Expected null result ", destinationTerminal);
    }

    /**
     * Test of getOriginDepartureDate method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginDepartureDate() {
        System.out.println("getOriginDepartureDate");
        ZonedDateTime originDepartureDate = wecLinesScheduleTranslator.
                getOriginDepartureDate(null);
        Assert.assertNull("Expected null result ", originDepartureDate);
    }

    /**
     * Test of getDestinationArrivalDate method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationArrivalDate() {
        System.out.println("getDestinationArrivalDate");
        ZonedDateTime destinationArrivalDate = wecLinesScheduleTranslator.
                getDestinationArrivalDate(null);
        Assert.assertNull("Expected null result ", destinationArrivalDate);
    }

    /**
     * Test of getTerminalCutoff method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test()
    public void testGetTerminalCutoffNull() {
        System.out.println("getTerminalCutoffNull");
        ZonedDateTime terminalCutoffDate = wecLinesScheduleTranslator.getTerminalCutoff(null);
        Assert.assertNull("Expected null result ", terminalCutoffDate);
    }

    /**
     * Test of getEstimatedTerminalCutoff method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetEstimatedTerminalCutoff() {
        System.out.println("getEstiamtedTerminalCutoff");
        ZonedDateTime estimatedTerminalCutoff = wecLinesScheduleTranslator.
                getEstimatedTerminalCutoff(null);
        Assert.assertNull("Expected null result ", estimatedTerminalCutoff);
    }

    /**
     * Test of getBkCutoff method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetBkCutoff() {
        System.out.println("getBkCutoff");
        ZonedDateTime bkCutoff = wecLinesScheduleTranslator.getBkCutoff(null);
        Assert.assertNull("Expected null result ", bkCutoff);
    }

    /**
     * Test of getSiCutoff method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetSiCutoff() {
        System.out.println("getSiCutoff");
        ZonedDateTime siCutoff = wecLinesScheduleTranslator.getSiCutoff(null);
        Assert.assertNull("Expected null result ", siCutoff);
    }

    /**
     * Test of getHazBkCutoff method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetHazBkCutoff() {
        System.out.println("getHazBkCutoff");
        ZonedDateTime hazBkCutoff = wecLinesScheduleTranslator.getHazBkCutoff(null);
        Assert.assertNull("Expected null result ", hazBkCutoff);
    }

    /**
     * Test of getVgmCutoff method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetVgmCutoff() {
        System.out.println("getVgmCutoff");
        ZonedDateTime vgmCutoff = wecLinesScheduleTranslator.getVgmCutoff(null);
        Assert.assertNull("Expected null result ", vgmCutoff);
    }

    /**
     * Test of getReeferCutoff method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetReeferCutoff() {
        System.out.println("getReeferCutoff");
        ZonedDateTime reeferCutoff = wecLinesScheduleTranslator.getReeferCutoff(null);
        Assert.assertNull("Expected null result ", reeferCutoff);
    }

    /**
     * Test of getTotalDuration method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetTotalDurationNull() {
        System.out.println("getTotalDurationNull");
        Integer totalDuration = wecLinesScheduleTranslator.getTotalDuration(null);
        Assert.assertNull("Expected null result ", totalDuration);
    }

    /**
     * Test of getTotalDuration method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetTotalDurationSuccess() {
        System.out.println("getTotalDurationSuccess");
        int totalDuration = wecLinesScheduleTranslator.getTotalDuration(getScheduleMap());
        Assert.assertEquals("Expected result - 15", 15, totalDuration);
    }

    /**
     * Test of getScheduleType method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetScheduleType() {
        System.out.println("getScheduleType");
        String scheduleType = wecLinesScheduleTranslator.getScheduleType(null);
        Assert.assertEquals("Expected direct only result ", null,
                scheduleType);
    }

    /**
     * Test of getTransportLegs method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetTransportLegs() {
        System.out.println("getTransportLegs");
        Map<String, Object> scheduleMap = getScheduleMap();
        List<Map<String, Object>> expectedLegs = (ArrayList<Map<String, Object>>) scheduleMap.get(
                LEGS.getAttribute());
        List<Map<String, Object>> transportLegs = wecLinesScheduleTranslator.getTransportLegs(
                scheduleMap);
        Assert.assertEquals("Expected legs to match ", expectedLegs, transportLegs);
    }

    /**
     * Test of getTransportLegTranslator method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetTransportLegTranslator() {
        System.out.println("getTransportLegTranslator");
        TransportLegTranslatorFunction transportLegTranslator = wecLinesScheduleTranslator.
                getTransportLegTranslatorFunction();
        Assert.assertTrue("Expected WecLinesTransportLegTranslator implementation ",
                transportLegTranslator instanceof WecLinesTransportLegTranslatorFunction);
    }

    /**
     * Test of getTerminalCutOff method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetTerminalCutOffSuccess() {
        System.out.println("getTerminalCutOffSuccess");
        Map<String, Object> scheduleMap = getScheduleMap();
        ZonedDateTime terminalCutOff = wecLinesScheduleTranslator.getTerminalCutoff(scheduleMap);
        Assert.assertEquals("Expected Terminal CutOff to be 2017-04-21 00:00:00", ZonedDateTime.
                parse("2017-04-21 00:00:00", DateTimeFormatter.ofPattern(
                        WEC_LINES_SCHEDULE_DATE_PATTERN.getAttribute()).withZone(ZoneId.of(
                        ZONE_ID_UTC.getAttribute()))), terminalCutOff);
    }

    public Map<String, Object> getScheduleMap() {
        String scheduleMapString = "{\n" +
                " \"scac\": \"WECC\",\n" +
                " \"carrierName\": \"W.E.C. Lines B.V.\",\n" +
                " \"serviceName\": \"NWC - Valencia (Levante Express)\",\n" +
                " \"terminalCutoff\": \"2017-04-21 00:00:00\",\n" +
                " \"bkCutoff\": \"2017-04-21 00:00:00\",\n" +
                " \"siCutoff\": \"2017-04-21 00:00:00\",\n" +
                " \"hazBkCutoff\": \"2017-04-21 00:00:00\",\n" +
                " \"vgmCutoff\": \"2017-04-21 00:00:00\",\n" +
                " \"reeferCutoff\": \"2017-04-21 00:00:00\",\n" +
                " \"vesselName\": \"Washington\",\n" +
                " \"voyageNumber\": \"NL715A\",\n" +
                " \"imoNumber\": \"9398216\",\n" +
                " \"originUnloc\": \"NLRTM\",\n" +
                " \"originTerminal\": \"ECT-DDN\",\n" +
                " \"originDepartureDate\": \"2017-04-21 00:00:00\",\n" +
                " \"destinationUnloc\": \"ITGOA\",\n" +
                " \"destinationTerminal\": \"Voltri\",\n" +
                " \"destinationArrivalDate\": \"2017-05-05 19:00:00\",\n" +
                " \"transitDuration\": 14,\n" +
                " \"legs\": [\n" +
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
                "  ]\n" +
                "}";
        Map<String, Object> schedule = null;
        try {
            schedule = wecLinesScheduleTranslatorMockUp.getObjectMapper().readValue(
                    scheduleMapString, Map.class);
        } catch (IOException ex) {
            Logger.getLogger(WecLinesScheduleTranslatorFunctionTest.class.getName()).
                    log(Level.SEVERE, null, ex);
            throw new RuntimeException("Initialization exception loading Wec Lines response data.");
        }
        return schedule;
    }
}
