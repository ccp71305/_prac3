package com.inttra.mercury.oceanschedules.translator;

import com.inttra.mercury.oceanschedules.util.ScheduleType;
import junit.framework.Assert;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.IOException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import static com.inttra.mercury.oceanschedules.util.TimeAttribute.WEC_LINES_SCHEDULE_DATE_PATTERN;
import static com.inttra.mercury.oceanschedules.util.TimeAttribute.ZONE_ID_UTC;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.LEGS;

/**
 * Test class for WecLinesScheduleTranslatorFunctionTest
 *
 */
@RunWith(JMockit.class)
public class WecLinesScheduleTranslatorFunctionTest {

    private WecLinesScheduleTranslatorFunctionMockUp wecLinesScheduleTranslatorMockUp;
    private WecLinesScheduleTranslatorFunction wecLinesScheduleTranslator;
    private static final Map<String, Object> EMPTY_HASH_MAP = Collections.emptyMap();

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
    public void testGetScacNotFound() {
        System.out.println("getScacNotFound");
        String scac = wecLinesScheduleTranslator.getScac(EMPTY_HASH_MAP);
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
    public void testGetCarrierNameNotFound() {
        System.out.println("getCarrierNameNotFound");
        String carrierName = wecLinesScheduleTranslator.getCarrierName(EMPTY_HASH_MAP);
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
    public void testGetServiceNameNotFound() {
        System.out.println("getServiceNameNotFound");
        String serviceName = wecLinesScheduleTranslator.getServiceName(EMPTY_HASH_MAP);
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
    public void testGetVesselNameNotFound() {
        System.out.println("getVesselNameNotFound");
        String vesselName = wecLinesScheduleTranslator.getVesselName(EMPTY_HASH_MAP);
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
    public void testGetVoyageNumberNotFound() {
        System.out.println("getVoyageNumberNotFound");
        String voyageNumber = wecLinesScheduleTranslator.getVoyageNumber(EMPTY_HASH_MAP);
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
    public void testGetImoNumberNotFound() {
        System.out.println("getImoNumberNotFound");
        String imoNumber = wecLinesScheduleTranslator.getImoNumber(EMPTY_HASH_MAP);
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
    public void testGetOriginUnlocNotFound() {
        System.out.println("getOriginUnlocNotFound");
        String originUnloc = wecLinesScheduleTranslator.getOriginUnloc(EMPTY_HASH_MAP);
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
     * Test of getOriginCountry method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginCountryNotFound() {
        System.out.println("getOriginCountryNotFound");
        String originCountry = wecLinesScheduleTranslator.getOriginCountry(getScheduleMap());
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
     * Test of getOriginCityName method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginCityNameNotFound() {
        System.out.println("getOriginCityNameNotFound");
        String originCityName = wecLinesScheduleTranslator.getOriginCityName(getScheduleMap());
        Assert.assertNull("Expected null result ", originCityName);
    }

    /**
     * Test of getOriginSubdivision method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginSubdivisionNull() {
        System.out.println("getOriginSubdivisionNull");
        String originSubdivision = wecLinesScheduleTranslator.getOriginSubdivision(null);
        Assert.assertNull("Expected null result ", originSubdivision);
    }

    /**
     * Test of getOriginSubdivision method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginSubdivisionNotFound() {
        System.out.println("getOriginSubdivisionNotFound");
        String originSubdivision = wecLinesScheduleTranslator.getOriginSubdivision(getScheduleMap());
        Assert.assertNull("Expected null result ", originSubdivision);
    }

    /**
     * Test of getOriginTerminal method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginTerminalNull() {
        System.out.println("getOriginTerminalNull");
        String originTerminal = wecLinesScheduleTranslator.getOriginTerminal(null);
        Assert.assertNull("Expected null result ", originTerminal);
    }

    /**
     * Test of getOriginTerminal method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginTerminalNotFound() {
        System.out.println("getOriginTerminalNotFound");
        String originTerminal = wecLinesScheduleTranslator.getOriginTerminal(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", originTerminal);
    }

    /**
     * Test of getOriginTerminal method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginTerminalSuccess() {
        System.out.println("getOriginTerminalSuccess");
        String originTerminal = wecLinesScheduleTranslator.getOriginTerminal(getScheduleMap());
        Assert.assertEquals("Expected result - ECT-DDN", "ECT-DDN", originTerminal);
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
    public void testGetDestinationUnlocNotFound() {
        System.out.println("getDestinationUnlocNotFound");
        String destinationUnloc = wecLinesScheduleTranslator.getDestinationUnloc(EMPTY_HASH_MAP);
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
    public void testGetDestinationCountryNull() {
        System.out.println("getDestinationCountryNull");
        String destinationCountry = wecLinesScheduleTranslator.getDestinationCountry(null);
        Assert.assertNull("Expected null result ", destinationCountry);
    }

    /**
     * Test of getDestinationCountry method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationCountryNotFound() {
        System.out.println("getDestinationCountryNotFound");
        String destinationCountry = wecLinesScheduleTranslator.getDestinationCountry(
                getScheduleMap());
        Assert.assertNull("Expected null result ", destinationCountry);
    }

    /**
     * Test of getDestinationSubdivision method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationSubdivisionNull() {
        System.out.println("getDestinationSubdivisionNull");
        String destinationSubdivision = wecLinesScheduleTranslator.getDestinationSubdivision(null);
        Assert.assertNull("Expected null result ", destinationSubdivision);
    }

    /**
     * Test of getDestinationSubdivision method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationSubdivisionNotFound() {
        System.out.println("getDestinationSubdivisionNotFound");
        String destinationSubdivision = wecLinesScheduleTranslator.getDestinationSubdivision(
                getScheduleMap());
        Assert.assertNull("Expected null result ", destinationSubdivision);
    }

    /**
     * Test of getDestinationCityName method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationCityNameNull() {
        System.out.println("getDestinationCityNameNull");
        String destinationCityName = wecLinesScheduleTranslator.getDestinationCityName(null);
        Assert.assertNull("Expected null result ", destinationCityName);
    }

    /**
     * Test of getDestinationCityName method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationCityNameNotFound() {
        System.out.println("getDestinationCityNameNotFound");
        String destinationCityName = wecLinesScheduleTranslator.getDestinationCityName(
                getScheduleMap());
        Assert.assertNull("Expected null result ", destinationCityName);
    }

    /**
     * Test of getDestinationTerminal method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationTerminalNull() {
        System.out.println("getDestinationTerminalNull");
        String destinationTerminal = wecLinesScheduleTranslator.getDestinationTerminal(null);
        Assert.assertNull("Expected null result ", destinationTerminal);
    }

    /**
     * Test of getDestinationTerminal method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationTerminalNotFound() {
        System.out.println("getDestinationTerminalNotFound");
        String destinationTerminal = wecLinesScheduleTranslator.getDestinationTerminal(
                EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", destinationTerminal);
    }

    /**
     * Test of getDestinationTerminal method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationTerminalSuccess() {
        System.out.println("getDestinationTerminalSuccess");
        String destinationTerminal = wecLinesScheduleTranslator.getDestinationTerminal(
                getScheduleMap());
        Assert.assertEquals("Expected result - Voltri", "Voltri", destinationTerminal);
    }

    /**
     * Test of getOriginDepartureDate method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginDepartureDateNull() {
        System.out.println("getOriginDepartureDateNull");
        ZonedDateTime originDepartureDate = wecLinesScheduleTranslator.
                getOriginDepartureDate(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", originDepartureDate);
    }

    /**
     * Test of getOriginDepartureDate method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginDepartureDateNotFound() {
        System.out.println("getOriginDepartureDateNotFound");
        ZonedDateTime originDepartureDate = wecLinesScheduleTranslator.
                getOriginDepartureDate(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", originDepartureDate);
    }

    /**
     * Test of getOriginDepartureDate method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginDepartureDateSuccess() {
        System.out.println("getOriginDepartureDate");
        ZonedDateTime expected = ZonedDateTime.parse("2017-04-21 00:00:00", DateTimeFormatter.
                ofPattern(WEC_LINES_SCHEDULE_DATE_PATTERN.getAttribute()).withZone(
                ZoneId.of(ZONE_ID_UTC.getAttribute())));
        ZonedDateTime originDepartureDate = wecLinesScheduleTranslator.
                getOriginDepartureDate(getScheduleMap());
        Assert.assertEquals("Expected result - ", expected, originDepartureDate);
    }

    /**
     * Test of getDestinationArrivalDate method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationArrivalDateNull() {
        System.out.println("getDestinationArrivalDateNull");
        ZonedDateTime destinationArrivalDate = wecLinesScheduleTranslator.
                getDestinationArrivalDate(null);
        Assert.assertNull("Expected null result ", destinationArrivalDate);
    }

    /**
     * Test of getDestinationArrivalDate method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationArrivalDateNotFound() {
        System.out.println("getDestinationArrivalDateNotFound");
        ZonedDateTime destinationArrivalDate = wecLinesScheduleTranslator.
                getDestinationArrivalDate(EMPTY_HASH_MAP);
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
     * Test of getTerminalCutoff method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test()
    public void testGetTerminalCutoffNotFound() {
        System.out.println("getTerminalCutoffNotFound");
        ZonedDateTime terminalCutoffDate = wecLinesScheduleTranslator.getTerminalCutoff(
                EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", terminalCutoffDate);
    }

    /**
     * Test of getEstimatedTerminalCutoff method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetEstimatedTerminalCutoffNull() {
        System.out.println("getEstiamtedTerminalCutoffNull");
        ZonedDateTime estimatedTerminalCutoff = wecLinesScheduleTranslator.
                getEstimatedTerminalCutoff(null);
        Assert.assertNull("Expected null result ", estimatedTerminalCutoff);
    }

    /**
     * Test of getEstimatedTerminalCutoff method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetEstimatedTerminalCutoffNotFound() {
        System.out.println("getEstiamtedTerminalCutoffNotFound");
        ZonedDateTime estimatedTerminalCutoff = wecLinesScheduleTranslator.
                getEstimatedTerminalCutoff(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", estimatedTerminalCutoff);
    }

    /**
     * Test of getBkCutoff method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetBkCutoffNull() {
        System.out.println("getBkCutoffNull");
        ZonedDateTime bkCutoff = wecLinesScheduleTranslator.getBkCutoff(null);
        Assert.assertNull("Expected null result ", bkCutoff);
    }

    /**
     * Test of getBkCutoff method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetBkCutoffNotFound() {
        System.out.println("getBkCutoffNotFound");
        ZonedDateTime bkCutoff = wecLinesScheduleTranslator.getBkCutoff(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", bkCutoff);
    }

    /**
     * Test of getSiCutoff method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetSiCutoffNull() {
        System.out.println("getSiCutoffNull");
        ZonedDateTime siCutoff = wecLinesScheduleTranslator.getSiCutoff(null);
        Assert.assertNull("Expected null result ", siCutoff);
    }

    /**
     * Test of getSiCutoff method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetSiCutoffNotFound() {
        System.out.println("getSiCutoffNotFound");
        ZonedDateTime siCutoff = wecLinesScheduleTranslator.getSiCutoff(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", siCutoff);
    }

    /**
     * Test of getHazBkCutoff method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetHazBkCutoffNull() {
        System.out.println("getHazBkCutoffNull");
        ZonedDateTime hazBkCutoff = wecLinesScheduleTranslator.getHazBkCutoff(null);
        Assert.assertNull("Expected null result ", hazBkCutoff);
    }

    /**
     * Test of getHazBkCutoff method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetHazBkCutoffNotFound() {
        System.out.println("getHazBkCutoffNotFound");
        ZonedDateTime hazBkCutoff = wecLinesScheduleTranslator.getHazBkCutoff(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", hazBkCutoff);
    }

    /**
     * Test of getVgmCutoff method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetVgmCutoffNull() {
        System.out.println("getVgmCutoffNull");
        ZonedDateTime vgmCutoff = wecLinesScheduleTranslator.getVgmCutoff(null);
        Assert.assertNull("Expected null result ", vgmCutoff);
    }

    /**
     * Test of getVgmCutoff method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetVgmCutoffNotFound() {
        System.out.println("getVgmCutoffNotFound");
        ZonedDateTime vgmCutoff = wecLinesScheduleTranslator.getVgmCutoff(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", vgmCutoff);
    }

    /**
     * Test of getReeferCutoff method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetReeferCutoffNull() {
        System.out.println("getReeferCutoffNull");
        ZonedDateTime reeferCutoff = wecLinesScheduleTranslator.getReeferCutoff(null);
        Assert.assertNull("Expected null result ", reeferCutoff);
    }

    /**
     * Test of getReeferCutoff method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetReeferCutoffNotFound() {
        System.out.println("getReeferCutoffNotFound");
        ZonedDateTime reeferCutoff = wecLinesScheduleTranslator.getReeferCutoff(EMPTY_HASH_MAP);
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
    public void testGetTotalDurationNotFound() {
        System.out.println("getTotalDurationNotFound");
        Integer totalDuration = wecLinesScheduleTranslator.getTotalDuration(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", totalDuration);
    }

    /**
     * Test of getTotalDuration method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetTotalDurationSuccess() {
        System.out.println("getTotalDurationSuccess");
        int totalDuration = wecLinesScheduleTranslator.getTotalDuration(getScheduleMap());
        Assert.assertEquals("Expected result - 14", 14, totalDuration);
    }

    /**
     * Test of getScheduleType method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetScheduleTypeNull() {
        System.out.println("getScheduleTypeNull");
        String scheduleType = wecLinesScheduleTranslator.getScheduleType(null);
        Assert.assertNull("Expected null result ", scheduleType);
    }

    /**
     * Test of getScheduleType method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetScheduleTypeNotFound() {
        System.out.println("getScheduleTypeNotFound");
        String scheduleType = wecLinesScheduleTranslator.getScheduleType(EMPTY_HASH_MAP);
        Assert.assertEquals("Expected direct only result ", ScheduleType.DIRECT.getType(),
                scheduleType);
    }

    /**
     * Test of getTransportLegs method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetTransportLegsNull() {
        System.out.println("getTransportLegsNull");
        List<Map<String, Object>> transportLegs = wecLinesScheduleTranslator.getTransportLegs(null);
        Assert.assertEquals("Expected empty result ", 0, transportLegs.size());
    }

    /**
     * Test of getTransportLegs method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetTransportLegsSuccess() {
        System.out.println("getTransportLegsSuccess");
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
     * Test of getTerminalCutoff method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetTerminaCutoffNull() {
        System.out.println("getTerminalCutoffNull");
        ZonedDateTime terminalCutoff = wecLinesScheduleTranslator.getTerminalCutoff(null);
        Assert.assertNull("Expected null result ", terminalCutoff);
    }

    /**
     * Test of getTerminalCutoff method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetTerminaCutoffNotFound() {
        System.out.println("getTerminalCutoffNotFound");
        ZonedDateTime terminalCutoff = wecLinesScheduleTranslator.getTerminalCutoff(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", terminalCutoff);
    }

    /**
     * Test of getTerminalCutOff method, of class WecLinesScheduleTranslatorFunction.
     */
    @Test
    public void testGetTerminalCutOffSuccess() {
        System.out.println("getTerminalCutOffSuccess");
        Map<String, Object> scheduleMap = getScheduleMap();
        ZonedDateTime expected = ZonedDateTime.parse("2017-04-21 00:00:00", DateTimeFormatter.
                ofPattern(WEC_LINES_SCHEDULE_DATE_PATTERN.getAttribute()).withZone(ZoneId.of(
                ZONE_ID_UTC.getAttribute())));
        ZonedDateTime terminalCutOff = wecLinesScheduleTranslator.getTerminalCutoff(scheduleMap);
        Assert.assertEquals("Expected Terminal CutOff to be 2017-04-21 00:00:00", expected,
                terminalCutOff);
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
