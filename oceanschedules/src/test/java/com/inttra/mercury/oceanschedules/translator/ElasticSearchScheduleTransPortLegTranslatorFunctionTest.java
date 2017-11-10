package com.inttra.mercury.oceanschedules.translator;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.util.InttraScheduleDataResponse;
import com.inttra.mercury.oceanschedules.util.InttraScheduleLegResponse;
import com.inttra.mercury.oceanschedules.util.TimeAttribute;
import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.io.IOException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * test class for DefaultScheduleTranslator
 *
 */
@RunWith(JMockit.class)
public class ElasticSearchScheduleTransPortLegTranslatorFunctionTest {

    private ElasticSearchScheduleTranslatorMockUp scheduleTranslatorMockUp;
    private ElasticSearchScheduleTranslatorFunction defaultScheduleTranslator;
    private ElasticSearchTransportLegTranslatorFunction defaultScheduleLegTranslator;
    private ObjectMapper objectMapper;
    private Map<String, Object> elasticScheduleHit;
    private Map<String, Object> validScheduleMap;
    private List<Map<String, Object>>  validScheduleLegsMap;
    private Map<String, Object> validScheduleLegMap;

    public ElasticSearchScheduleTransPortLegTranslatorFunctionTest() {
    }

    @Before
    public void setUp() {
        defaultScheduleTranslator = new ElasticSearchScheduleTranslatorFunction();
        scheduleTranslatorMockUp = new ElasticSearchScheduleTranslatorMockUp();
        defaultScheduleLegTranslator = new ElasticSearchTransportLegTranslatorFunction();
        objectMapper = scheduleTranslatorMockUp.getObjectMapper();
        try {
            elasticScheduleHit = objectMapper.readValue(new File(scheduleTranslatorMockUp.
                    getElasticPayloadHitJsonFilePath()), Map.class);
            validScheduleMap = (Map<String, Object>)elasticScheduleHit.get(InttraScheduleDataResponse.SOURCE.getAttribute());
            validScheduleLegsMap = (ArrayList<Map<String, Object>>) validScheduleMap.get(
                    InttraScheduleDataResponse.LEGS.getAttribute());
            validScheduleLegMap = validScheduleLegsMap.get(0);
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }

    }

    /**
     * Test of getSequence method - pass
     */
    @Test
    public void testGetSequencePass() {
        Integer seq = defaultScheduleLegTranslator.getSequence(validScheduleLegMap);
        Assert.assertEquals("Expected sequence to be 1", new Integer(1), seq);
    }

    /**
     * Test of getSequence method - fail
     */
    @Test
    public void testGetSequenceFail() {
        validScheduleLegMap.put(InttraScheduleLegResponse.SEQUENCE.getAttribute(),null);
        Integer seq = defaultScheduleLegTranslator.getSequence(validScheduleLegMap);
        Assert.assertEquals("Expected sequence to be null", null, seq);
    }

    /**
     * Test of getDepartureDate method - Pass
     */
    @Test
    public void testGetDepartureDatePass() {
        String dateString = "2017-09-10 11:00:00.0";
        ZonedDateTime expectedDate =  ZonedDateTime.parse(dateString,
                DateTimeFormatter.ofPattern(TimeAttribute.SCHEDULE_DATE_PATTERN.getAttribute())
                        .withZone(ZoneId.of(TimeAttribute.ZONE_ID_UTC.getAttribute())));

        validScheduleLegMap.put(InttraScheduleLegResponse.LOAD_DEPARTURE_DATE.getAttribute(),dateString);
        ZonedDateTime dt = defaultScheduleLegTranslator.getDepartureDate(validScheduleLegMap);
        Assert.assertEquals("Expected load dates to match", expectedDate, dt);
    }

    /**
     * Test of getDepartureDate method - Fail
     */
    @Test
    public void testGetDepartureDateFail() {
        validScheduleLegMap.put(InttraScheduleLegResponse.LOAD_DEPARTURE_DATE.getAttribute(), null);
        ZonedDateTime dt = defaultScheduleLegTranslator.getDepartureDate(validScheduleLegMap);
        Assert.assertEquals("Expected load dates to match", null, dt);
    }

    /**
     * Test of getTransshipmentIndicator method - Pass
     */
    @Test
    public void testGetTransshipmentIndicatorPass() {
        Map<String, Object> leg1 = validScheduleLegsMap.get(0);
        Map<String, Object> leg2 = validScheduleLegsMap.get(1);
        Boolean leg1isTranshipment = defaultScheduleLegTranslator.getTransshipmentIndicator(leg1);
        Boolean leg2isTranshipment = defaultScheduleLegTranslator.getTransshipmentIndicator(leg2);
        Assert.assertEquals(Boolean.FALSE, leg1isTranshipment);
        Assert.assertEquals(Boolean.TRUE, leg2isTranshipment);
    }

    /**
     * Test of getTransshipmentIndicator method - Fail
     */
    @Test
    public void testGetTransshipmentIndicatorFail() {
        validScheduleLegMap.put(InttraScheduleLegResponse.SEQUENCE.getAttribute(), null);
        Boolean isTranshipment = defaultScheduleLegTranslator.getTransshipmentIndicator(validScheduleLegMap);
        Assert.assertEquals("Expected transhipment to be null", null, isTranshipment);
    }

    /**
     * Test of getTransitDuration method - Pass
     */
    @Test
    public void testGetTransitDurationPass() {
        String departureDateString = "2017-09-10 11:00:00.0";
        ZonedDateTime departureDate =  ZonedDateTime.parse(departureDateString,
                DateTimeFormatter.ofPattern(TimeAttribute.SCHEDULE_DATE_PATTERN.getAttribute())
                        .withZone(ZoneId.of(TimeAttribute.ZONE_ID_UTC.getAttribute())));

        String arrivalDateString = "2017-09-12 00:00:00.0";
        ZonedDateTime arrivalDate =  ZonedDateTime.parse(arrivalDateString,
                DateTimeFormatter.ofPattern(TimeAttribute.SCHEDULE_DATE_PATTERN.getAttribute())
                        .withZone(ZoneId.of(TimeAttribute.ZONE_ID_UTC.getAttribute())));
        int expected_days = Long.valueOf(ChronoUnit.DAYS.between(departureDate, arrivalDate) + 1).intValue();

        validScheduleLegMap.put(InttraScheduleLegResponse.LOAD_DEPARTURE_DATE.getAttribute(),departureDateString);
        validScheduleLegMap.put(InttraScheduleLegResponse.DESTINATION_ARRIVAL_DATE.getAttribute(),arrivalDateString);
        int  days = defaultScheduleLegTranslator.getTransitDuration(validScheduleLegMap);
        Assert.assertEquals("Expected duration to match", expected_days, days);
    }

    /**
     * Test of getTransitDuration method - Fail
     */
    @Test
    public void testGetTransitDurationFail() {
        validScheduleLegMap.put(InttraScheduleLegResponse.LOAD_DEPARTURE_DATE.getAttribute(),null);
        Integer  days = defaultScheduleLegTranslator.getTransitDuration(validScheduleLegMap);
        Assert.assertEquals("Expected duration to be null", null, days);
    }
}
