package com.inttra.mercury.oceanschedules.translator;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.util.InttraScheduleDataResponse;
import com.inttra.mercury.oceanschedules.util.ScheduleType;
import java.io.File;
import java.io.IOException;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mockit.Deencapsulation;
import mockit.integration.junit4.JMockit;
import static org.hamcrest.CoreMatchers.instanceOf;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * test class for DefaultScheduleTranslator
 *
 */
@RunWith(JMockit.class)
public class ElasticSearchScheduleTranslatorFunctionTest {

    private ElasticSearchScheduleTranslatorMockUp scheduleTranslatorMockUp;
    private ElasticSearchScheduleTranslatorFunction defaultScheduleTranslator;
    private ObjectMapper objectMapper;

    public ElasticSearchScheduleTranslatorFunctionTest() {
    }

    @Before
    public void setUp() {
        defaultScheduleTranslator = new ElasticSearchScheduleTranslatorFunction();
        scheduleTranslatorMockUp = new ElasticSearchScheduleTranslatorMockUp();
        objectMapper = scheduleTranslatorMockUp.getObjectMapper();
    }

    /**
     * Test of getScac method, of class DefaultScheduleTranslator. success
     */
    @Test
    public void testGetScac() {
        System.out.println("getScac");
        try {
            Map elasticScheduleHit = objectMapper.readValue(new File(scheduleTranslatorMockUp.
                    getElasticPayloadHitJsonFilePath()), Map.class);
            String scac = defaultScheduleTranslator.getScac(elasticScheduleHit);
            Assert.assertEquals("Expected scac code with populated carrier id = 12", "12", scac);
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }

    /**
     * Test of getCarrierName method, of class DefaultScheduleTranslator. success
     */
    @Test
    public void testGetCarrierName() {
        System.out.println("getCarrierName");
        try {
            Map elasticScheduleHit = objectMapper.readValue(new File(scheduleTranslatorMockUp.
                    getElasticPayloadHitJsonFilePath()), Map.class);
            String carrierName = defaultScheduleTranslator.getCarrierName(elasticScheduleHit);
            Assert.assertEquals("Expected carrier name = ANL CONTAINER LINE", "ANL CONTAINER LINE",
                    carrierName);
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }

    /**
     * Test of getServiceName method, of class DefaultScheduleTranslator. success
     */
    @Test
    public void testGetServiceName() {
        System.out.println("getServiceName");
        try {
            Map elasticScheduleHit = objectMapper.readValue(new File(scheduleTranslatorMockUp.
                    getElasticPayloadHitJsonFilePath()), Map.class);
            String serviceName = defaultScheduleTranslator.getServiceName(elasticScheduleHit);
            Assert.assertEquals("Expected service name = ANLCL VESSEL SCHEDULES for INDAMANL",
                    "ANLCL VESSEL SCHEDULES for INDAMANL", serviceName);
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }

    /**
     * Test of getVesselName method, of class DefaultScheduleTranslator. success
     */
    @Test
    public void testGetVesselName() {
        System.out.println("getVesselName");
        try {
            Map elasticScheduleHit = objectMapper.readValue(new File(scheduleTranslatorMockUp.
                    getElasticPayloadHitJsonFilePath()), Map.class);
            String vesselName = defaultScheduleTranslator.getVesselName(elasticScheduleHit);
            Assert.assertEquals("Expected vessel name = CMA CGM NERVAL", "CMA CGM NERVAL",
                    vesselName);
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }

    /**
     * Test of getVoyageNumber method, of class DefaultScheduleTranslator. success
     */
    @Test
    public void testGetVoyageNumber() {
        System.out.println("getVoyageNumber");
        try {
            Map elasticScheduleHit = objectMapper.readValue(new File(scheduleTranslatorMockUp.
                    getElasticPayloadHitJsonFilePath()), Map.class);
            String voyageNumber = defaultScheduleTranslator.getVoyageNumber(elasticScheduleHit);
            Assert.assertEquals("Expected voyage number = 222INE", "222INE", voyageNumber);
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }

    /**
     * Test of getImoNumber method, of class DefaultScheduleTranslator. success
     */
    @Test
    public void testGetImoNumber() {
        System.out.println("getImoNumber");
        try {
            Map elasticScheduleHit = objectMapper.readValue(new File(scheduleTranslatorMockUp.
                    getElasticPayloadHitJsonFilePath()), Map.class);
            String imoNumber = defaultScheduleTranslator.getImoNumber(elasticScheduleHit);
            Assert.assertEquals("Expected imo number = 9406623", "9406623", imoNumber);
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }

    /**
     * Test of getOriginUnloc method, of class DefaultScheduleTranslator. success
     */
    @Test
    public void testGetOriginUnloc() {
        System.out.println("getOriginUnloc");
        try {
            Map elasticScheduleHit = objectMapper.readValue(new File(scheduleTranslatorMockUp.
                    getElasticPayloadHitJsonFilePath()), Map.class);
            String originUnloc = defaultScheduleTranslator.getOriginUnloc(elasticScheduleHit);
            Assert.assertEquals("Expected origin un location code = USNYC", "USNYC", originUnloc);
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }

    /**
     * Test of getOriginCountry method, of class DefaultScheduleTranslator. success
     */
    @Test
    public void testGetOriginCountry() {
        System.out.println("getOriginCountry");
        try {
            Map elasticScheduleHit = objectMapper.readValue(new File(scheduleTranslatorMockUp.
                    getElasticPayloadHitJsonFilePath()), Map.class);
            String originCountry = defaultScheduleTranslator.getOriginCountry(elasticScheduleHit);
            Assert.assertEquals("Expected null ", null, originCountry);
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }

    /**
     * Test of getOriginCityName method, of class DefaultScheduleTranslator. success
     */
    @Test
    public void testGetOriginCityName() {
        System.out.println("getOriginCityName");
        try {
            Map elasticScheduleHit = objectMapper.readValue(new File(scheduleTranslatorMockUp.
                    getElasticPayloadHitJsonFilePath()), Map.class);
            String originCityName = defaultScheduleTranslator.getOriginCityName(elasticScheduleHit);
            Assert.assertEquals("Expected null ", null, originCityName);
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }

    /**
     * Test of getOriginSubdivision method, of class DefaultScheduleTranslator. success
     */
    @Test
    public void testGetOriginSubdivision() {
        System.out.println("getOriginSubdivision");
        try {
            Map elasticScheduleHit = objectMapper.readValue(new File(scheduleTranslatorMockUp.
                    getElasticPayloadHitJsonFilePath()), Map.class);
            String originSubdivision = defaultScheduleTranslator.getOriginSubdivision(
                    elasticScheduleHit);
            Assert.assertEquals("Expected null ", null, originSubdivision);
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }

    /**
     * Test of getOriginTerminal method, of class DefaultScheduleTranslator. success
     */
    @Test
    public void testGetOriginTerminal() {
        System.out.println("getOriginTerminal");
        try {
            Map elasticScheduleHit = objectMapper.readValue(new File(scheduleTranslatorMockUp.
                    getElasticPayloadHitJsonFilePath()), Map.class);
            String originTerminal = defaultScheduleTranslator.getOriginTerminal(elasticScheduleHit);
            Assert.assertEquals("Expected null ", null, originTerminal);
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }

    /**
     * Test of getDestinationUnloc method, of class DefaultScheduleTranslator. success
     */
    @Test
    public void testGetDestinationUnloc() {
        System.out.println("getDestinationUnloc");
        try {
            Map elasticScheduleHit = objectMapper.readValue(new File(scheduleTranslatorMockUp.
                    getElasticPayloadHitJsonFilePath()), Map.class);
            String destinationUnloc = defaultScheduleTranslator.getDestinationUnloc(
                    elasticScheduleHit);
            Assert.assertEquals("Expected destination un location code = INNSA", "INNSA",
                    destinationUnloc);
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }

    /**
     * Test of getDestinationCountry method, of class DefaultScheduleTranslator. success
     */
    @Test
    public void testGetDestinationCountry() {
        System.out.println("getDestinationCountry");
        try {
            Map elasticScheduleHit = objectMapper.readValue(new File(scheduleTranslatorMockUp.
                    getElasticPayloadHitJsonFilePath()), Map.class);
            String destinationCountry = defaultScheduleTranslator.getDestinationCountry(
                    elasticScheduleHit);
            Assert.assertEquals("Expected null ", null, destinationCountry);
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }

    /**
     * Test of getDestinationSubdivision method, of class DefaultScheduleTranslator. success
     */
    @Test
    public void testGetDestinationSubdivision() {
        System.out.println("getDestinationSubdivision");
        try {
            Map elasticScheduleHit = objectMapper.readValue(new File(scheduleTranslatorMockUp.
                    getElasticPayloadHitJsonFilePath()), Map.class);
            String destinationSubdivision = defaultScheduleTranslator.getDestinationSubdivision(
                    elasticScheduleHit);
            Assert.assertEquals("Expected null ", null, destinationSubdivision);
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }

    /**
     * Test of getDestinationCityName method, of class DefaultScheduleTranslator. success
     */
    @Test
    public void testGetDestinationCityName() {
        System.out.println("getDestinationCityName");
        try {
            Map elasticScheduleHit = objectMapper.readValue(new File(scheduleTranslatorMockUp.
                    getElasticPayloadHitJsonFilePath()), Map.class);
            String destinationCityName = defaultScheduleTranslator.getDestinationCityName(
                    elasticScheduleHit);
            Assert.assertEquals("Expected null ", null, destinationCityName);
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }

    /**
     * Test of getDestinationTerminal method, of class DefaultScheduleTranslator. success
     */
    @Test
    public void testGetDestinationTerminal() {
        System.out.println("getDestinationTerminal");
        try {
            Map elasticScheduleHit = objectMapper.readValue(new File(scheduleTranslatorMockUp.
                    getElasticPayloadHitJsonFilePath()), Map.class);
            String destinationTerminal = defaultScheduleTranslator.getDestinationTerminal(
                    elasticScheduleHit);
            Assert.assertEquals("Expected null ", null, destinationTerminal);
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }

    /**
     * Test of getOriginDepartureDate method, of class DefaultScheduleTranslator. success
     */
    @Test
    public void testGetOriginDepartureDate() {
        System.out.println("getOriginDepartureDate");
        try {
            Map elasticScheduleHit = objectMapper.readValue(new File(scheduleTranslatorMockUp.
                    getElasticPayloadHitJsonFilePath()), Map.class);
            ZonedDateTime originDepartureDate = defaultScheduleTranslator.getOriginDepartureDate(
                    elasticScheduleHit);
            Assert.assertEquals("Expected date format 2017-07-05T18:00Z[UTC] ",
                    "2017-07-05T18:00Z[UTC]", originDepartureDate.toString());
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }

    /**
     * Test of getDestinationArrivalDate method, of class DefaultScheduleTranslator. success
     */
    @Test
    public void testGetDestinationArrivalDate() {
        System.out.println("getDestinationArrivalDate");
        try {
            Map elasticScheduleHit = objectMapper.readValue(new File(scheduleTranslatorMockUp.
                    getElasticPayloadHitJsonFilePath()), Map.class);
            ZonedDateTime destinationArrivalDate = defaultScheduleTranslator.
                    getDestinationArrivalDate(elasticScheduleHit);
            Assert.assertEquals("Expected date format 2017-08-06T04:30Z[UTC] ",
                    "2017-08-06T04:30Z[UTC]", destinationArrivalDate.toString());
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }

    /**
     * Test of getTerminalCutoff method, of class DefaultScheduleTranslator. success
     */
    @Test
    public void testGetTerminalCutoff() {
        System.out.println("getTerminalCutoff");
        try {
            Map elasticScheduleHit = objectMapper.readValue(new File(scheduleTranslatorMockUp.
                    getElasticPayloadHitJsonFilePath()), Map.class);
            ZonedDateTime terminalCutoff = defaultScheduleTranslator.getTerminalCutoff(
                    elasticScheduleHit);
            Assert.assertEquals("Expected null ", null, terminalCutoff);
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }

    /**
     * Test of getEstimatedTerminalCutoff method, of class DefaultScheduleTranslator. success
     */
    @Test
    public void testGetEstimatedTerminalCutoff() {
        System.out.println("getTerminalCutoff");
        try {
            Map elasticScheduleHit = objectMapper.readValue(new File(scheduleTranslatorMockUp.
                    getElasticPayloadHitJsonFilePath()), Map.class);
            ZonedDateTime estimatedTerminalCutoff = defaultScheduleTranslator.
                    getEstimatedTerminalCutoff(elasticScheduleHit);
            Assert.assertEquals("Expected null ", null, estimatedTerminalCutoff);
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }

    /**
     * Test of getBkCutoff method, of class DefaultScheduleTranslator. success
     */
    @Test
    public void testGetBkCutoff() {
        System.out.println("getBkCutoff");
        try {
            Map elasticScheduleHit = objectMapper.readValue(new File(scheduleTranslatorMockUp.
                    getElasticPayloadHitJsonFilePath()), Map.class);
            ZonedDateTime bkCutoff = defaultScheduleTranslator.getBkCutoff(elasticScheduleHit);
            Assert.assertEquals("Expected null ", null, bkCutoff);
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }

    /**
     * Test of getSiCutoff method, of class DefaultScheduleTranslator. success
     */
    @Test
    public void testGetSiCutoff() {
        System.out.println("getSiCutoff");
        try {
            Map elasticScheduleHit = objectMapper.readValue(new File(scheduleTranslatorMockUp.
                    getElasticPayloadHitJsonFilePath()), Map.class);
            ZonedDateTime siCutoff = defaultScheduleTranslator.getSiCutoff(elasticScheduleHit);
            Assert.assertEquals("Expected null ", null, siCutoff);
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }

    /**
     * Test of getHazBkCutoff method, of class DefaultScheduleTranslator. success
     */
    @Test
    public void testGetHazBkCutoff() {
        System.out.println("getHazBkCutoff");
        try {
            Map elasticScheduleHit = objectMapper.readValue(new File(scheduleTranslatorMockUp.
                    getElasticPayloadHitJsonFilePath()), Map.class);
            ZonedDateTime hazBkCutoff = defaultScheduleTranslator.getHazBkCutoff(elasticScheduleHit);
            Assert.assertEquals("Expected null ", null, hazBkCutoff);
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }

    /**
     * Test of getVgmCutoff method, of class DefaultScheduleTranslator. success
     */
    @Test
    public void testGetVgmCutoff() {
        System.out.println("getVgmCutoff");
        try {
            Map elasticScheduleHit = objectMapper.readValue(new File(scheduleTranslatorMockUp.
                    getElasticPayloadHitJsonFilePath()), Map.class);
            ZonedDateTime vgmCutoff = defaultScheduleTranslator.getVgmCutoff(elasticScheduleHit);
            Assert.assertEquals("Expected null ", null, vgmCutoff);
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }

    /**
     * Test of getReeferCutoff method, of class DefaultScheduleTranslator. success
     */
    @Test
    public void testGetReeferCutoff() {
        System.out.println("getReeferCutoff");
        try {
            Map elasticScheduleHit = objectMapper.readValue(new File(scheduleTranslatorMockUp.
                    getElasticPayloadHitJsonFilePath()), Map.class);
            ZonedDateTime reeferCutoff = defaultScheduleTranslator.getReeferCutoff(
                    elasticScheduleHit);
            Assert.assertEquals("Expected null ", null, reeferCutoff);
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }

    /**
     * Test of getTotalDuration method, of class DefaultScheduleTranslator. success
     */
    @Test
    public void testGetTotalDuration() {
        System.out.println("getTotalDuration");
        try {
            Map<String, Object> elasticScheduleHit = objectMapper.readValue(new File(
                    scheduleTranslatorMockUp.getElasticPayloadHitJsonFilePath()), Map.class);
            int duration = defaultScheduleTranslator.getTotalDuration(elasticScheduleHit);
            Assert.assertEquals("Expected 33 ", 33, duration);
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }

    /**
     * Test of getTotalDuration method, of class DefaultScheduleTranslator. Test departure date >
     * arrival date from elastic search
     */
    @Test
    public void testGetInvalidTotalDuration() {
        System.out.println("getInvalidTotalDuration");
        try {
            Map<String, Object> elasticScheduleHit = objectMapper.readValue(new File(
                    scheduleTranslatorMockUp.getElasticPayloadInvalidDatesFilePath()), Map.class);
            Integer duration = defaultScheduleTranslator.getTotalDuration(elasticScheduleHit);
            Assert.assertNull("Expected null value ", duration);
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }

    /**
     * Test of getTotalDuration method, of class DefaultScheduleTranslator. Test null departure date
     * will cause null return value
     */
    @Test
    public void testGetNullTotalDuration() {
        System.out.println("getLongTotalDuration");
        try {
            Map<String, Object> elasticScheduleHit = objectMapper.readValue(new File(
                    scheduleTranslatorMockUp.getElasticPayloadNullDatesFilePath()), Map.class);
            Integer duration = defaultScheduleTranslator.getTotalDuration(elasticScheduleHit);
            Assert.assertNull("Expected null value ", duration);
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }

    /**
     * Test of getTotalDuration method, of class DefaultScheduleTranslator. Test arrival date much
     * larger than departure date Although this is not a real-world test, just making sure app can
     * handle large values
     */
    @Test
    public void testGetLongTotalDuration() {
        System.out.println("getLongTotalDuration");
        try {
            Map<String, Object> elasticScheduleHit = objectMapper.readValue(new File(
                    scheduleTranslatorMockUp.getElasticPayloadLongDateFilePath()), Map.class);
            Integer duration = defaultScheduleTranslator.getTotalDuration(elasticScheduleHit);
            Assert.assertEquals("Expected 1337186 ", 1337186, duration.intValue());
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }

    /**
     * Test of getTotalDuration method, of class DefaultScheduleTranslator. Test leap year values
     * for departure date and arrival date Although this is not a real-world test, just making sure
     * app can handle leap year
     */
    @Test
    public void testGetLeapYearTotalDuration() {
        System.out.println("getLongTotalDuration");
        try {
            Map<String, Object> elasticScheduleHit = objectMapper.readValue(new File(
                    scheduleTranslatorMockUp.getElasticPayloadLeapYearFilePath()), Map.class);
            Integer duration = defaultScheduleTranslator.getTotalDuration(elasticScheduleHit);
            Assert.assertEquals("Expected 1462 ", 1462, duration.intValue());
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }

    /**
     * Test of getScheduleType method, of class DefaultScheduleTranslator. success
     */
    @Test
    public void testGetScheduleType() {
        System.out.println("getScheduleType");
        try {
            Map elasticScheduleHit = objectMapper.readValue(new File(scheduleTranslatorMockUp.
                    getElasticPayloadHitJsonFilePath()), Map.class);
            String scheduleType = defaultScheduleTranslator.getScheduleType(elasticScheduleHit);
            Assert.assertEquals("Expected scheduleType = unspecified ", ScheduleType.TRANSSHIPMENT.
                    getType(), scheduleType);
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }

    /**
     * Test of getTransportLegs method, of class DefaultScheduleTranslator. success
     */
    @Test
    public void testGetTransportLegs() {
        System.out.println("getTransportLegs");
        try {
            Map<String, Object> elasticScheduleHit = objectMapper.readValue(new File(
                    scheduleTranslatorMockUp.
                            getElasticPayloadHitJsonFilePath()), Map.class);
            Map<String, Object> sourceAttribute =
                    (Map<String, Object>) elasticScheduleHit.
                            get(InttraScheduleDataResponse.SOURCE.getAttribute());
            List<Map<String, Object>> expectedLegs =
                    (ArrayList<Map<String, Object>>) sourceAttribute.get(
                            InttraScheduleDataResponse.LEGS.getAttribute());
            List<Map<String, Object>> transportLegs = defaultScheduleTranslator.getTransportLegs(
                    elasticScheduleHit);
            Assert.assertEquals("Expected legs to match ", expectedLegs, transportLegs);
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }

    /**
     * Test of getTransportLegTranslator method, of class DefaultScheduleTranslator. success
     */
    @Test
    public void testGetTransportLegTranslator() {
        System.out.println("getTransportLegTranslator");
        TransportLegTranslatorFunction transportLegTranslator =
                defaultScheduleTranslator.getTransportLegTranslatorFunction();
        Assert.assertThat("Expected translator is an instance of DefaultTransportLegTranslator ",
                transportLegTranslator, instanceOf(TransportLegTranslatorFunction.class));
    }

    /**
     * Test of getSourceAttribute method, of class DefaultScheduleTranslator. null schedule hit
     */
    @Test
    public void testGetSourceAttributeNullScheduleHit() {
        System.out.println("testGetSourceAttributeNullScheduleHit");
        Map elasticScheduleHit = null;
        Map map = Deencapsulation.invoke(defaultScheduleTranslator, "getSourceAttribute",
                new Class<?>[]{Map.class}, elasticScheduleHit);
        Assert.assertEquals("Expected null ", null, map);
    }

    /**
     * Test of getSourceAttribute method, of class DefaultScheduleTranslator. empty schedule hit
     */
    @Test
    public void testGetSourceAttributeEmptyScheduleHit() {
        System.out.println("testGetSourceAttributeEmptyScheduleHit");
        Map elasticScheduleHit = new HashMap<>();
        Map map = Deencapsulation.invoke(defaultScheduleTranslator, "getSourceAttribute",
                new Class<?>[]{Map.class}, elasticScheduleHit);
        Assert.assertEquals("Expected null ", null, map);
    }

    /**
     * Test of getSourceAttribute method, of class DefaultScheduleTranslator. success
     */
    @Test
    public void testGetSourceAttributeSuccess() {
        System.out.println("getSourceAttributeSuccess");
        try {
            Map elasticScheduleHit = objectMapper.readValue(new File(scheduleTranslatorMockUp.
                    getElasticPayloadHitJsonFilePath()), Map.class);
            Map map = Deencapsulation.invoke(defaultScheduleTranslator, "getSourceAttribute",
                    new Class<?>[]{Map.class}, elasticScheduleHit);
            Assert.assertEquals("Expected source object to match ", elasticScheduleHit.get(
                    InttraScheduleDataResponse.SOURCE.getAttribute()), map);
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }

    /**
     * Test of extractAttributeFromSourceAttribute, of class DefaultScheduleTranslator. null all
     */
    @Test
    public void testExtractAttributeFromSourceAttributeNullAll() {
        System.out.println("testExtractAttributeFromSourceAttributeNullAll");
        String attribute = Deencapsulation.invoke(defaultScheduleTranslator,
                "extractAttributeFromSourceAttribute", new Class<?>[]{Map.class, String.class},
                (Object) null, (Object) null);
        Assert.assertEquals("Expected null attribute ", null, attribute);
    }

    /**
     * Test of extractAttributeFromSourceAttribute, of class DefaultScheduleTranslator. null
     * scheduleHit
     */
    @Test
    public void testExtractAttributeFromSourceAttributeNullScheduleHit() {
        System.out.println("testExtractAttributeFromSourceAttributeNullScheduleHit");
        String attribute = Deencapsulation.invoke(defaultScheduleTranslator,
                "extractAttributeFromSourceAttribute", new Class<?>[]{Map.class, String.class},
                (Object) null, "@version");
        Assert.assertEquals("Expected null attribute ", null, attribute);
    }

    /**
     * Test of extractAttributeFromSourceAttribute, of class DefaultScheduleTranslator. null
     * attribute
     */
    @Test
    public void testExtractAttributeFromSourceAttributeNullAttribute() {
        System.out.println("testExtractAttributeFromSourceAttributeNullAttribute");
        try {
            Map elasticScheduleHit = objectMapper.readValue(new File(scheduleTranslatorMockUp.
                    getElasticPayloadHitJsonFilePath()), Map.class);
            String attribute = Deencapsulation.invoke(defaultScheduleTranslator,
                    "extractAttributeFromSourceAttribute", new Class<?>[]{Map.class, String.class},
                    elasticScheduleHit, (Object) null);
            Assert.assertEquals("Expected null attribute ", null, attribute);
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }

    /**
     * Test of extractAttributeFromSourceAttribute, of class DefaultScheduleTranslator. success
     */
    @Test
    public void testExtractAttributeFromSourceAttributeSuccess() {
        System.out.println("testExtractAttributeFromSourceAttributeSuccess");
        try {
            Map elasticScheduleHit = objectMapper.readValue(new File(scheduleTranslatorMockUp.
                    getElasticPayloadHitJsonFilePath()), Map.class);
            String attribute = Deencapsulation.invoke(defaultScheduleTranslator,
                    "extractAttributeFromSourceAttribute", new Class<?>[]{Map.class, String.class},
                    elasticScheduleHit, "@version");
            Assert.assertEquals("Expected hit @version to match ", "1", attribute);
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }
}
