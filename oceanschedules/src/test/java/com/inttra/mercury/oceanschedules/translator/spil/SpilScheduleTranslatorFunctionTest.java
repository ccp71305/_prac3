package com.inttra.mercury.oceanschedules.translator.spil;

import com.inttra.mercury.oceanschedules.translator.TransportLegTranslatorFunction;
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

import static com.inttra.mercury.oceanschedules.util.TimeAttribute.SPIL_SCHEDULE_DATE_PATTERN;
import static com.inttra.mercury.oceanschedules.util.TimeAttribute.ZONE_ID_UTC;

/**
 * Test class for SpilScheduleTranslatorFunctionTest
 *
 */
@RunWith(JMockit.class)
public class SpilScheduleTranslatorFunctionTest {

    private SpilScheduleTranslatorFunctionMockUp spilScheduleTranslatorMockUp;
    private SpilScheduleTranslatorFunction spilScheduleTranslator;
    private static final Map<String, Object> EMPTY_HASH_MAP = Collections.emptyMap();

    public SpilScheduleTranslatorFunctionTest() {
    }

    @Before
    public void setUp() {
        spilScheduleTranslatorMockUp = new SpilScheduleTranslatorFunctionMockUp();
        spilScheduleTranslator = new SpilScheduleTranslatorFunction();
    }

    /**
     * Test of getScac method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetScacNull() {
        System.out.println("getScacNull");
        String scac = spilScheduleTranslator.getScac(null);
        Assert.assertNull("Expected null result ", scac);
    }

    /**
     * Test of getScac method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetScacNotFound() {
        System.out.println("getScacNotFound");
        String scac = spilScheduleTranslator.getScac(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", scac);
    }

    /**
     * Test of getScac method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetScacSuccess() {
        System.out.println("getScacSuccess");
        String scac = spilScheduleTranslator.getScac(getScheduleMap());
        Assert.assertEquals("Expected result - SPNU ", "SPNU", scac);
    }

    /**
     * Test of getCarrierName method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetCarrierNameNull() {
        System.out.println("getCarrierNameNull");
        String carrierName = spilScheduleTranslator.getCarrierName(null);
        Assert.assertNull("Expected null result ", carrierName);
    }

    /**
     * Test of getCarrierName method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetCarrierNameNotFound() {
        System.out.println("getCarrierNameNotFound");
        String carrierName = spilScheduleTranslator.getCarrierName(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", carrierName);
    }

    /**
     * Test of getCarrierName method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetCarrierNameSuccess() {
        System.out.println("getCarrierNameSuccess");
        String carrierName = spilScheduleTranslator.getCarrierName(getScheduleMap());
        Assert.assertEquals("Expected result - SPIL", "SPIL", carrierName);
    }

    /**
     * Test of getServiceName method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetServiceNameNull() {
        System.out.println("getServiceNameNull");
        String serviceName = spilScheduleTranslator.getServiceName(null);
        Assert.assertNull("Expected null result ", serviceName);
    }

    /**
     * Test of getServiceName method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetServiceNameNotFound() {
        System.out.println("getServiceNameNotFound");
        String serviceName = spilScheduleTranslator.getServiceName(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", serviceName);
    }

    /**
     * Test of getServiceName method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetServiceNameSuccess() {
        System.out.println("getServiceNameSuccess");
        String serviceName = spilScheduleTranslator.getServiceName(getScheduleMap());
        Assert.assertEquals("Expected result - Surabaya - Banjarmasin",
                "Surabaya - Banjarmasin", serviceName);
    }

    /**
     * Test of getVesselName method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetVesselNameNull() {
        System.out.println("getVesselNameNull");
        String vesselName = spilScheduleTranslator.getVesselName(null);
        Assert.assertNull("Expected null result ", vesselName);
    }

    /**
     * Test of getVesselName method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetVesselNameNotFound() {
        System.out.println("getVesselNameNotFound");
        String vesselName = spilScheduleTranslator.getVesselName(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", vesselName);
    }

    /**
     * Test of getVesselName method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetVesselNameSuccess() {
        System.out.println("getVesselNameSuccess");
        String vesselName = spilScheduleTranslator.getVesselName(getScheduleMap());
        Assert.assertEquals("Expected result - Teluk Berau", "Teluk Berau", vesselName);
    }

    /**
     * Test of getVoyageNumber method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetVoyageNumberNull() {
        System.out.println("getVoyageNumber");
        String voyageNumber = spilScheduleTranslator.getVoyageNumber(null);
        Assert.assertNull("Expected null result ", voyageNumber);
    }

    /**
     * Test of getVoyageNumber method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetVoyageNumberNotFound() {
        System.out.println("getVoyageNumberNotFound");
        String voyageNumber = spilScheduleTranslator.getVoyageNumber(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", voyageNumber);
    }

    /**
     * Test of getVoyageNumber method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetVoyageNumberSuccess() {
        System.out.println("getVoyageNumberSuccess");
        String voyageNumber = spilScheduleTranslator.getVoyageNumber(getScheduleMap());
        Assert.assertEquals("Expected result - 28/2018", "28/2018", voyageNumber);
    }

    /**
     * Test of getImoNumber method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetImoNumberNull() {
        System.out.println("getImoNumberNull");
        String imoNumber = spilScheduleTranslator.getImoNumber(null);
        Assert.assertNull("Expected null result ", imoNumber);
    }

    /**
     * Test of getImoNumber method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetImoNumberNotFound() {
        System.out.println("getImoNumberNotFound");
        String imoNumber = spilScheduleTranslator.getImoNumber(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", imoNumber);
    }

    /**
     * Test of getImoNumber method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetImoNumberSuccess() {
        System.out.println("getImoNumberSuccess");
        String imoNumber = spilScheduleTranslator.getImoNumber(getScheduleMap());
        Assert.assertEquals("Expected result - 9563976", "9563976", imoNumber);
    }

    /**
     * Test of getOriginUnloc method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginUnlocNull() {
        System.out.println("getOriginUnlocNull");
        String originUnloc = spilScheduleTranslator.getOriginUnloc(null);
        Assert.assertNull("Expected null result ", originUnloc);
    }

    /**
     * Test of getOriginUnloc method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginUnlocNotFound() {
        System.out.println("getOriginUnlocNotFound");
        String originUnloc = spilScheduleTranslator.getOriginUnloc(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", originUnloc);
    }

    /**
     * Test of getOriginUnloc method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginUnlocSuccess() {
        System.out.println("getOriginUnlocSuccess");
        String originUnloc = spilScheduleTranslator.getOriginUnloc(getScheduleMap());
        Assert.assertEquals("Expected result - IDSUB", "IDSUB", originUnloc);
    }

    /**
     * Test of getOriginCountry method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginCountryNull() {
        System.out.println("getOriginCountryNull");
        String originCountry = spilScheduleTranslator.getOriginCountry(null);
        Assert.assertNull("Expected null result ", originCountry);
    }

    /**
     * Test of getOriginCountry method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginCountryNotFound() {
        System.out.println("getOriginCountryNotFound");
        String originCountry = spilScheduleTranslator.getOriginCountry(getScheduleMap());
        Assert.assertNull("Expected null result ", originCountry);
    }

    /**
     * Test of getOriginCityName method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginCityNameNull() {
        System.out.println("getOriginCityNameNull");
        String originCityName = spilScheduleTranslator.getOriginCityName(null);
        Assert.assertNull("Expected null result ", originCityName);
    }

    /**
     * Test of getOriginCityName method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginCityNameNotFound() {
        System.out.println("getOriginCityNameNotFound");
        String originCityName = spilScheduleTranslator.getOriginCityName(getScheduleMap());
        Assert.assertNull("Expected null result ", originCityName);
    }

    /**
     * Test of getOriginSubdivision method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginSubdivisionNull() {
        System.out.println("getOriginSubdivisionNull");
        String originSubdivision = spilScheduleTranslator.getOriginSubdivision(null);
        Assert.assertNull("Expected null result ", originSubdivision);
    }

    /**
     * Test of getOriginSubdivision method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginSubdivisionNotFound() {
        System.out.println("getOriginSubdivisionNotFound");
        String originSubdivision = spilScheduleTranslator.getOriginSubdivision(getScheduleMap());
        Assert.assertNull("Expected null result ", originSubdivision);
    }

    /**
     * Test of getOriginTerminal method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginTerminalNull() {
        System.out.println("getOriginTerminalNull");
        String originTerminal = spilScheduleTranslator.getOriginTerminal(null);
        Assert.assertNull("Expected null result ", originTerminal);
    }

    /**
     * Test of getOriginTerminal method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginTerminalNotFound() {
        System.out.println("getOriginTerminalNotFound");
        String originTerminal = spilScheduleTranslator.getOriginTerminal(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", originTerminal);
    }

    /**
     * Test of getOriginTerminal method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginTerminalSuccess() {
        System.out.println("getOriginTerminalSuccess");
        String originTerminal = spilScheduleTranslator.getOriginTerminal(getScheduleMap());
        Assert.assertEquals("Expected result - Berlian", "Berlian", originTerminal);
    }

    /**
     * Test of getDestinationUnloc method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationUnlocNull() {
        System.out.println("getDestinationUnlocNull");
        String destinationUnloc = spilScheduleTranslator.getDestinationUnloc(null);
        Assert.assertNull("Expected null result ", destinationUnloc);
    }

    /**
     * Test of getDestinationUnloc method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationUnlocNotFound() {
        System.out.println("getDestinationUnlocNotFound");
        String destinationUnloc = spilScheduleTranslator.getDestinationUnloc(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", destinationUnloc);
    }

    /**
     * Test of getDestinationUnloc method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationUnlocSuccess() {
        System.out.println("getDestinationUnlocSuccess");
        String destinationUnloc = spilScheduleTranslator.getDestinationUnloc(getScheduleMap());
        Assert.assertEquals("Expected result - ", "IDBDJ", destinationUnloc);
    }

    /**
     * Test of getDestinationCountry method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationCountryNull() {
        System.out.println("getDestinationCountryNull");
        String destinationCountry = spilScheduleTranslator.getDestinationCountry(null);
        Assert.assertNull("Expected null result ", destinationCountry);
    }

    /**
     * Test of getDestinationCountry method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationCountryNotFound() {
        System.out.println("getDestinationCountryNotFound");
        String destinationCountry = spilScheduleTranslator.getDestinationCountry(
                getScheduleMap());
        Assert.assertNull("Expected null result ", destinationCountry);
    }

    /**
     * Test of getDestinationSubdivision method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationSubdivisionNull() {
        System.out.println("getDestinationSubdivisionNull");
        String destinationSubdivision = spilScheduleTranslator.getDestinationSubdivision(null);
        Assert.assertNull("Expected null result ", destinationSubdivision);
    }

    /**
     * Test of getDestinationSubdivision method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationSubdivisionNotFound() {
        System.out.println("getDestinationSubdivisionNotFound");
        String destinationSubdivision = spilScheduleTranslator.getDestinationSubdivision(
                getScheduleMap());
        Assert.assertNull("Expected null result ", destinationSubdivision);
    }

    /**
     * Test of getDestinationCityName method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationCityNameNull() {
        System.out.println("getDestinationCityNameNull");
        String destinationCityName = spilScheduleTranslator.getDestinationCityName(null);
        Assert.assertNull("Expected null result ", destinationCityName);
    }

    /**
     * Test of getDestinationCityName method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationCityNameNotFound() {
        System.out.println("getDestinationCityNameNotFound");
        String destinationCityName = spilScheduleTranslator.getDestinationCityName(
                getScheduleMap());
        Assert.assertNull("Expected null result ", destinationCityName);
    }

    /**
     * Test of getDestinationTerminal method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationTerminalNull() {
        System.out.println("getDestinationTerminalNull");
        String destinationTerminal = spilScheduleTranslator.getDestinationTerminal(null);
        Assert.assertNull("Expected null result ", destinationTerminal);
    }

    /**
     * Test of getDestinationTerminal method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationTerminalNotFound() {
        System.out.println("getDestinationTerminalNotFound");
        String destinationTerminal = spilScheduleTranslator.getDestinationTerminal(
                EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", destinationTerminal);
    }

    /**
     * Test of getDestinationTerminal method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationTerminalSuccess() {
        System.out.println("getDestinationTerminalSuccess");
        String destinationTerminal = spilScheduleTranslator.getDestinationTerminal(
                getScheduleMap());
        Assert.assertEquals("Expected result - Banjarmasin Port", "Banjarmasin Port", destinationTerminal);
    }

    /**
     * Test of getOriginDepartureDate method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginDepartureDateNull() {
        System.out.println("getOriginDepartureDateNull");
        ZonedDateTime originDepartureDate = spilScheduleTranslator.
                getOriginDepartureDate(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", originDepartureDate);
    }

    /**
     * Test of getOriginDepartureDate method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginDepartureDateNotFound() {
        System.out.println("getOriginDepartureDateNotFound");
        ZonedDateTime originDepartureDate = spilScheduleTranslator.
                getOriginDepartureDate(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", originDepartureDate);
    }

    /**
     * Test of getOriginDepartureDate method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetOriginDepartureDateSuccess() {
        System.out.println("getOriginDepartureDate");
        ZonedDateTime expected = ZonedDateTime.parse("05/06/2018 18:00", DateTimeFormatter.
                ofPattern(SPIL_SCHEDULE_DATE_PATTERN.getAttribute()).withZone(
                ZoneId.of(ZONE_ID_UTC.getAttribute())));
        ZonedDateTime originDepartureDate = spilScheduleTranslator.
                getOriginDepartureDate(getScheduleMap());
        Assert.assertEquals("Expected result - 05/06/2018 18:00", expected, originDepartureDate);
    }

    /**
     * Test of getDestinationArrivalDate method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationArrivalDateNull() {
        System.out.println("getDestinationArrivalDateNull");
        ZonedDateTime destinationArrivalDate = spilScheduleTranslator.
                getDestinationArrivalDate(null);
        Assert.assertNull("Expected null result ", destinationArrivalDate);
    }

    /**
     * Test of getDestinationArrivalDate method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetDestinationArrivalDateNotFound() {
        System.out.println("getDestinationArrivalDateNotFound");
        ZonedDateTime destinationArrivalDate = spilScheduleTranslator.
                getDestinationArrivalDate(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", destinationArrivalDate);
    }

    /**
     * Test of getTerminalCutoff method, of class SpilScheduleTranslatorFunction.
     */
    @Test()
    public void testGetTerminalCutoffNull() {
        System.out.println("getTerminalCutoffNull");
        ZonedDateTime terminalCutoffDate = spilScheduleTranslator.getTerminalCutoff(null);
        Assert.assertNull("Expected null result ", terminalCutoffDate);
    }

    /**
     * Test of getTerminalCutoff method, of class SpilScheduleTranslatorFunction.
     */
    @Test()
    public void testGetTerminalCutoffNotFound() {
        System.out.println("getTerminalCutoffNotFound");
        ZonedDateTime terminalCutoffDate = spilScheduleTranslator.getTerminalCutoff(
                EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", terminalCutoffDate);
    }

    /**
     * Test of getEstimatedTerminalCutoff method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetEstimatedTerminalCutoffNull() {
        System.out.println("getEstiamtedTerminalCutoffNull");
        ZonedDateTime estimatedTerminalCutoff = spilScheduleTranslator.
                getEstimatedTerminalCutoff(null);
        Assert.assertNull("Expected null result ", estimatedTerminalCutoff);
    }

    /**
     * Test of getEstimatedTerminalCutoff method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetEstimatedTerminalCutoffNotFound() {
        System.out.println("getEstiamtedTerminalCutoffNotFound");
        ZonedDateTime estimatedTerminalCutoff = spilScheduleTranslator.
                getEstimatedTerminalCutoff(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", estimatedTerminalCutoff);
    }

    /**
     * Test of getBkCutoff method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetBkCutoffNull() {
        System.out.println("getBkCutoffNull");
        ZonedDateTime bkCutoff = spilScheduleTranslator.getBkCutoff(null);
        Assert.assertNull("Expected null result ", bkCutoff);
    }

    /**
     * Test of getBkCutoff method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetBkCutoffNotFound() {
        System.out.println("getBkCutoffNotFound");
        ZonedDateTime bkCutoff = spilScheduleTranslator.getBkCutoff(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", bkCutoff);
    }

    /**
     * Test of getSiCutoff method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetSiCutoffNull() {
        System.out.println("getSiCutoffNull");
        ZonedDateTime siCutoff = spilScheduleTranslator.getSiCutoff(null);
        Assert.assertNull("Expected null result ", siCutoff);
    }

    /**
     * Test of getSiCutoff method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetSiCutoffNotFound() {
        System.out.println("getSiCutoffNotFound");
        ZonedDateTime siCutoff = spilScheduleTranslator.getSiCutoff(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", siCutoff);
    }

    /**
     * Test of getHazBkCutoff method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetHazBkCutoffNull() {
        System.out.println("getHazBkCutoffNull");
        ZonedDateTime hazBkCutoff = spilScheduleTranslator.getHazBkCutoff(null);
        Assert.assertNull("Expected null result ", hazBkCutoff);
    }

    /**
     * Test of getHazBkCutoff method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetHazBkCutoffNotFound() {
        System.out.println("getHazBkCutoffNotFound");
        ZonedDateTime hazBkCutoff = spilScheduleTranslator.getHazBkCutoff(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", hazBkCutoff);
    }

    /**
     * Test of getVgmCutoff method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetVgmCutoffNull() {
        System.out.println("getVgmCutoffNull");
        ZonedDateTime vgmCutoff = spilScheduleTranslator.getVgmCutoff(null);
        Assert.assertNull("Expected null result ", vgmCutoff);
    }

    /**
     * Test of getVgmCutoff method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetVgmCutoffNotFound() {
        System.out.println("getVgmCutoffNotFound");
        ZonedDateTime vgmCutoff = spilScheduleTranslator.getVgmCutoff(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", vgmCutoff);
    }

    /**
     * Test of getReeferCutoff method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetReeferCutoffNull() {
        System.out.println("getReeferCutoffNull");
        ZonedDateTime reeferCutoff = spilScheduleTranslator.getReeferCutoff(null);
        Assert.assertNull("Expected null result ", reeferCutoff);
    }

    /**
     * Test of getReeferCutoff method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetReeferCutoffNotFound() {
        System.out.println("getReeferCutoffNotFound");
        ZonedDateTime reeferCutoff = spilScheduleTranslator.getReeferCutoff(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", reeferCutoff);
    }

    /**
     * Test of getTotalDuration method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetTotalDurationNull() {
        System.out.println("getTotalDurationNull");
        Integer totalDuration = spilScheduleTranslator.getTotalDuration(null);
        Assert.assertNull("Expected null result ", totalDuration);
    }

    /**
     * Test of getTotalDuration method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetTotalDurationNotFound() {
        System.out.println("getTotalDurationNotFound");
        Integer totalDuration = spilScheduleTranslator.getTotalDuration(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", totalDuration);
    }

    /**
     * Test of getTotalDuration method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetTotalDurationSuccess() {
        System.out.println("getTotalDurationSuccess");
        int totalDuration = spilScheduleTranslator.getTotalDuration(getScheduleMap());
        Assert.assertEquals("Expected result - 1", 1, totalDuration);
    }

    /**
     * Test of getScheduleType method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetScheduleTypeNull() {
        System.out.println("getScheduleTypeNull");
        String scheduleType = spilScheduleTranslator.getScheduleType(null);
        Assert.assertNull("Expected null result ", scheduleType);
    }

    /**
     * Test of getScheduleType method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetScheduleTypeNotFound() {
        System.out.println("getScheduleTypeNotFound");
        String scheduleType = spilScheduleTranslator.getScheduleType(EMPTY_HASH_MAP);
        Assert.assertEquals("Expected direct only result ", ScheduleType.DIRECT.getType(),
                scheduleType);
    }

    /**
     * Test of getTransportLegs method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetTransportLegsNull() {
        System.out.println("getTransportLegsNull");
        List<Map<String, Object>> transportLegs = spilScheduleTranslator.getTransportLegs(null);
        Assert.assertEquals("Expected empty result ", 0, transportLegs.size());
    }

    /**
     * Test of getTransportLegs method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetTransportLegsSuccess() {
        System.out.println("getTransportLegsSuccess");
        Map<String, Object> scheduleMap = getScheduleMap();
        List<Map<String, Object>> expectedLegs = new ArrayList<>();
        List<Map<String, Object>> transportLegs = spilScheduleTranslator.getTransportLegs(
                scheduleMap);
        Assert.assertEquals("Expected legs to match ", expectedLegs, transportLegs);
    }

    /**
     * Test of getTransportLegTranslator method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetTransportLegTranslator() {
        System.out.println("getTransportLegTranslator");
        TransportLegTranslatorFunction transportLegTranslator = spilScheduleTranslator.
                getTransportLegTranslatorFunction();
        Assert.assertTrue("Expected SpilTransportLegTranslator implementation ",
                transportLegTranslator instanceof TransportLegTranslatorFunction);
    }

    /**
     * Test of getTerminalCutoff method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetTerminaCutoffNull() {
        System.out.println("getTerminalCutoffNull");
        ZonedDateTime terminalCutoff = spilScheduleTranslator.getTerminalCutoff(null);
        Assert.assertNull("Expected null result ", terminalCutoff);
    }

    /**
     * Test of getTerminalCutoff method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetTerminaCutoffNotFound() {
        System.out.println("getTerminalCutoffNotFound");
        ZonedDateTime terminalCutoff = spilScheduleTranslator.getTerminalCutoff(EMPTY_HASH_MAP);
        Assert.assertNull("Expected null result ", terminalCutoff);
    }

    /**
     * Test of getTerminalCutOff method, of class SpilScheduleTranslatorFunction.
     */
    @Test
    public void testGetTerminalCutOffSuccess() {
        System.out.println("getTerminalCutOffSuccess");
        Map<String, Object> scheduleMap = getScheduleMap();
        ZonedDateTime expected = ZonedDateTime.parse("05/06/2018 18:00", DateTimeFormatter.
                ofPattern(SPIL_SCHEDULE_DATE_PATTERN.getAttribute()).withZone(ZoneId.of(
                ZONE_ID_UTC.getAttribute())));
        ZonedDateTime terminalCutOff = spilScheduleTranslator.getTerminalCutoff(scheduleMap);
        Assert.assertEquals("Expected Terminal CutOff to be 05/06/2018 18:00", expected,
                terminalCutOff);
    }

    public Map<String, Object> getResultPayload() {
        String scheduleMapString = "{\n" +
                "  \"data\": [\n" +
                "    {\n" +
                "      \"services\": [\n" +
                "        {\n" +
                "          \"bkCutoff\": \"05/06/2018 06:00 PM\",\n" +
                "          \"vgmCutoff\": null,\n" +
                "          \"originTerminal\": \"Berlian\",\n" +
                "          \"vesselName\": \"Teluk Berau\",\n" +
                "          \"terminalCutoff\": \"05/06/2018 18:00\",\n" +
                "          \"siCutoff\": \"05/06/2018 18:00\",\n" +
                "          \"voyageNumber\": \"28/2018\",\n" +
                "          \"destinationTerminal\": \"Banjarmasin Port\",\n" +
                "          \"serviceName\": \"Surabaya - Banjarmasin\",\n" +
                "          \"reeferCutoff\": null,\n" +
                "          \"imoNumber\": \"9563976\",\n" +
                "          \"hazBkCutoff\": null,\n" +
                "          \"scac\": \"SPNU\",\n" +
                "          \"originUnloc\": \"IDSUB\",\n" +
                "          \"transitDuration\": \"1\",\n" +
                "          \"carrierName\": \"SPIL\",\n" +
                "          \"legs\": null,\n" +
                "          \"destinationArrivalDate\": \"05/06/2018 18:00\",\n" +
                "          \"originDepartureDate\": \"05/06/2018 18:00\",\n" +
                "          \"destinationUnloc\": \"IDBDJ\"\n" +
                "        }\n" +
                "      ]\n" +
                "    }\n" +
                "  ],\n" +
                "  \"isSuccess\": \"yes\",\n" +
                "  \"msg\": \"success\"\n" +
                "}";
        Map<String, Object> schedule = null;
        try {
            schedule = spilScheduleTranslatorMockUp.getObjectMapper().readValue(
                    scheduleMapString, Map.class);
        } catch (IOException ex) {
            Logger.getLogger(SpilScheduleTranslatorFunctionTest.class.getName()).
                    log(Level.SEVERE, null, ex);
            throw new RuntimeException("Initialization exception loading Spil response data.");
        }
        return schedule;
    }

    public Map<String, Object> getScheduleMap() {
        String scheduleMapString = "{\n" +
                "          \"bkCutoff\": \"05/06/2018 18:00\",\n" +
                "          \"vgmCutoff\": null,\n" +
                "          \"originTerminal\": \"Berlian\",\n" +
                "          \"vesselName\": \"Teluk Berau\",\n" +
                "          \"terminalCutoff\": \"05/06/2018 18:00\",\n" +
                "          \"siCutoff\": \"05/06/2018 18:00\",\n" +
                "          \"voyageNumber\": \"28/2018\",\n" +
                "          \"destinationTerminal\": \"Banjarmasin Port\",\n" +
                "          \"serviceName\": \"Surabaya - Banjarmasin\",\n" +
                "          \"reeferCutoff\": null,\n" +
                "          \"imoNumber\": \"9563976\",\n" +
                "          \"hazBkCutoff\": null,\n" +
                "          \"scac\": \"SPNU\",\n" +
                "          \"originUnloc\": \"IDSUB\",\n" +
                "          \"transitDuration\": \"1\",\n" +
                "          \"carrierName\": \"SPIL\",\n" +
                "          \"legs\": null,\n" +
                "          \"destinationArrivalDate\": \"05/06/2018 18:00\",\n" +
                "          \"originDepartureDate\": \"05/06/2018 18:00\",\n" +
                "          \"destinationUnloc\": \"IDBDJ\"\n" +
                "        }";
        Map<String, Object> schedule = null;
        try {
            schedule = spilScheduleTranslatorMockUp.getObjectMapper().readValue(
                    scheduleMapString, Map.class);
        } catch (IOException ex) {
            Logger.getLogger(SpilScheduleTranslatorFunctionTest.class.getName()).
                    log(Level.SEVERE, null, ex);
            throw new RuntimeException("Initialization exception loading Spil Lines response data.");
        }
        return schedule;
    }
}
