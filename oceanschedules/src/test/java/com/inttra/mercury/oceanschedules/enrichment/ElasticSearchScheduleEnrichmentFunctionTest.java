package com.inttra.mercury.oceanschedules.enrichment;

import com.inttra.mercury.oceanschedules.client.GeographyClient;
import com.inttra.mercury.oceanschedules.rto.CutoffOffset;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.service.CutoffOffsetService;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.inttra.mercury.oceanschedules.util.TimeAttribute;
import mockit.Deencapsulation;
import org.junit.Before;
import org.junit.Test;
import mockit.Mocked;
import org.junit.Assert;

/**
 * Test class for ElasticSearchScheduleEnrichmentFunction
 */
public class ElasticSearchScheduleEnrichmentFunctionTest {

    private ElasticSearchScheduleEnrichmentFunction elasticSearchScheduleEnrichmentFunction;
    private ElasticSearchScheduleEnrichmentFunctionMockUp elasticSearchScheduleEnrichmentFunctionMockUp;

    @Mocked
    private GeographyClient geographyClient;

    @Mocked
    private CutoffOffsetService cutoffOffsetService;

    public ElasticSearchScheduleEnrichmentFunctionTest() {
    }

    @Before
    public void setUp() {
        elasticSearchScheduleEnrichmentFunction = new ElasticSearchScheduleEnrichmentFunction(geographyClient, cutoffOffsetService);
        elasticSearchScheduleEnrichmentFunctionMockUp = new ElasticSearchScheduleEnrichmentFunctionMockUp();
    }

    /**
     * Test method applyGeographyEnrichment, of class ElasticSearchScheduleEnrichmentFunction
     * null
     */
    @Test
    public void testApplyGeographyEnrichmentNull() {
        System.out.println("testApplyGeographyEnrichmentNull");
        List<Schedule> scheduleData = null;
        Map<String, Object> requestQueryParams = null;
        EnrichmentParameters enrichmentParameters = new EnrichmentParameters();
        enrichmentParameters.setRequestQueryParams(requestQueryParams);

        elasticSearchScheduleEnrichmentFunction.accept(scheduleData, enrichmentParameters);

        Assert.assertNull(scheduleData);
    }

    /**
     * Test method applyGeographyEnrichment, of class ElasticSearchScheduleEnrichmentFunction
     * success origin countryName mapped
     */
    @Test
    public void testApplyGeographyEnrichmentSuccessCountryNameOrigin() {
        System.out.println("testApplyGeographyEnrichmentSuccessCountryNameOrigin");
        elasticSearchScheduleEnrichmentFunctionMockUp.initializeApplyGeographyEnrichmentSuccessMockUp();
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setOriginUnloc("myUnLocCode");
        scheduleData.add(schedule);
        Map<String, Object> requestQueryParams = null;
        EnrichmentParameters enrichmentParameters = new EnrichmentParameters();
        enrichmentParameters.setRequestQueryParams(requestQueryParams);

        elasticSearchScheduleEnrichmentFunction.accept(scheduleData, enrichmentParameters);

        Assert.assertEquals("Expected \"myCountryName\" value to be mapped ", "myCountryName", schedule.getOriginCountry());
    }

    /**
     * Test method applyGeographyEnrichment, of class ElasticSearchScheduleEnrichmentFunction
     * success origin cityName mapped
     */
    @Test
    public void testApplyGeographyEnrichmentSuccessCityNameOrigin() {
        System.out.println("testApplyGeographyEnrichmentSuccessCityNameOrigin");
        elasticSearchScheduleEnrichmentFunctionMockUp.initializeApplyGeographyEnrichmentSuccessMockUp();
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setOriginUnloc("myUnLocCode");
        scheduleData.add(schedule);
        Map<String, Object> requestQueryParams = null;
        EnrichmentParameters enrichmentParameters = new EnrichmentParameters();
        enrichmentParameters.setRequestQueryParams(requestQueryParams);

        elasticSearchScheduleEnrichmentFunction.accept(scheduleData, enrichmentParameters);

        Assert.assertEquals("Expected \"myCityName\" value to be mapped ", "myCityName", schedule.getOriginCityName());
    }

    /**
     * Test method applyGeographyEnrichment, of class ElasticSearchScheduleEnrichmentFunction
     * success origin subdivision mapped
     */
    @Test
    public void testApplyGeographyEnrichmentSuccessSubdivisionOrigin() {
        System.out.println("testApplyGeographyEnrichmentSuccessSubdivisionOrigin");
        elasticSearchScheduleEnrichmentFunctionMockUp.initializeApplyGeographyEnrichmentSuccessMockUp();
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setOriginUnloc("myUnLocCode");
        scheduleData.add(schedule);
        Map<String, Object> requestQueryParams = null;
        EnrichmentParameters enrichmentParameters = new EnrichmentParameters();
        enrichmentParameters.setRequestQueryParams(requestQueryParams);

        elasticSearchScheduleEnrichmentFunction.accept(scheduleData, enrichmentParameters);

        Assert.assertEquals("Expected \"mySubdivisionName\" value to be mapped ", "mySubdivisionName", schedule.getOriginSubdivision());
    }

    /**
     * Test method applyGeographyEnrichment, of class ElasticSearchScheduleEnrichmentFunction
     * success destination countryName mapped
     */
    @Test
    public void testApplyGeographyEnrichmentSuccessCountryNameDestination() {
        System.out.println("testApplyGeographyEnrichmentSuccessCountryNameDestination");
        elasticSearchScheduleEnrichmentFunctionMockUp.initializeApplyGeographyEnrichmentSuccessMockUp();
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setDestinationUnloc("myUnLocCode");
        scheduleData.add(schedule);
        Map<String, Object> requestQueryParams = null;
        EnrichmentParameters enrichmentParameters = new EnrichmentParameters();
        enrichmentParameters.setRequestQueryParams(requestQueryParams);

        elasticSearchScheduleEnrichmentFunction.accept(scheduleData, enrichmentParameters);

        Assert.assertEquals("Expected \"myCountryName\" value to be mapped ", "myCountryName", schedule.getDestinationCountry());
    }

    /**
     * Test method applyGeographyEnrichment, of class ElasticSearchScheduleEnrichmentFunction
     * success destination cityName mapped
     */
    @Test
    public void testApplyGeographyEnrichmentSuccessCityNameDestination() {
        System.out.println("testApplyGeographyEnrichmentSuccessCityNameDestination");
        elasticSearchScheduleEnrichmentFunctionMockUp.initializeApplyGeographyEnrichmentSuccessMockUp();
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setDestinationUnloc("myUnLocCode");
        scheduleData.add(schedule);
        Map<String, Object> requestQueryParams = null;
        EnrichmentParameters enrichmentParameters = new EnrichmentParameters();
        enrichmentParameters.setRequestQueryParams(requestQueryParams);

        elasticSearchScheduleEnrichmentFunction.accept(scheduleData, enrichmentParameters);

        Assert.assertEquals("Expected \"myCityName\" value to be mapped ", "myCityName", schedule.getDestinationCityName());
    }

    /**
     * Test method applyGeographyEnrichment, of class ElasticSearchScheduleEnrichmentFunction
     * success destination subdivision mapped
     */
    @Test
    public void testApplyGeographyEnrichmentSuccessSubdivisionDestination() {
        System.out.println("testApplyGeographyEnrichmentSuccessSubdivisionDestination");
        elasticSearchScheduleEnrichmentFunctionMockUp.initializeApplyGeographyEnrichmentSuccessMockUp();
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setDestinationUnloc("myUnLocCode");
        scheduleData.add(schedule);
        Map<String, Object> requestQueryParams = null;
        EnrichmentParameters enrichmentParameters = new EnrichmentParameters();
        enrichmentParameters.setRequestQueryParams(requestQueryParams);


        elasticSearchScheduleEnrichmentFunction.accept(scheduleData, enrichmentParameters);

        Assert.assertEquals("Expected \"mySubdivisionName\" value to be mapped ", "mySubdivisionName", schedule.getDestinationSubdivision());
    }

    @Test
    public void testApplyCutOffOffsetTerminalNull() {
        System.out.println("testApplyCutOffOffsetTerminalNull");
        List<Schedule> scheduleData = null;
        Map<String, Object> requestQueryParams = null;
        EnrichmentParameters enrichmentParameters = new EnrichmentParameters();
        enrichmentParameters.setRequestQueryParams(requestQueryParams);

        elasticSearchScheduleEnrichmentFunction.accept(scheduleData, enrichmentParameters);

        Assert.assertNull(scheduleData);
    }

    @Test
    public void testApplyCutOffOffsetTerminalSuccessTerminalCutOff() {
        System.out.println("testApplyCutOffOffsetTerminalSuccessTerminalCutOff");
        elasticSearchScheduleEnrichmentFunctionMockUp.initializeApplyCutOffOffsetTerminalSuccessMockUp();
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setScac("scac1");
        schedule.setOriginUnloc("myUnLocCode");
        scheduleData.add(schedule);

        Deencapsulation.invoke(elasticSearchScheduleEnrichmentFunction, "applyCutOffOffsetTerminal", new Class<?>[]{List.class}, scheduleData);

        Assert.assertEquals("Expected estimatedTerminalCutoff value to be 2016-01-01T00:00:00Z", ZonedDateTime.parse("2016-01-01T00:00:00Z", DateTimeFormatter.ISO_DATE_TIME), schedule.getEstimatedTerminalCutoff());
    }

    @Test
    public void testSetTerminalCutOffOffsetSuccess() {
        System.out.println("testSetTerminalCutOffOffsetSuccess");
        Schedule schedule = new Schedule();
        CutoffOffset cutoffOffset = new CutoffOffset();
        schedule.setOriginDepartureDate(ZonedDateTime.parse("2016-01-03T00:00:00Z", DateTimeFormatter.ISO_DATE_TIME));
        cutoffOffset.setTerminalCutoff(2);

        Deencapsulation.invoke(elasticSearchScheduleEnrichmentFunction, "setEstimatedTerminalCutoffOffset", new Class<?>[]{Schedule.class, CutoffOffset.class}, schedule, cutoffOffset);

        Assert.assertEquals("Expected estimatedTerminalCutoff value to be 2016-01-01T00:00:00Z", ZonedDateTime.parse("2016-01-01T00:00:00Z", DateTimeFormatter.ISO_DATE_TIME), schedule.getEstimatedTerminalCutoff());
    }
}
