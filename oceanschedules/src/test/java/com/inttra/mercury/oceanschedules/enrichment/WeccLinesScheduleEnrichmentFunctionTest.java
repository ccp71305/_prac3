package com.inttra.mercury.oceanschedules.enrichment;

import com.inttra.mercury.oceanschedules.client.networkservices.geography.GeographyClient;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.service.CutoffOffsetService;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class for WeccLinesScheduleEnrichmentFunction class
 *
 */
@RunWith(JMockit.class)
public class WeccLinesScheduleEnrichmentFunctionTest {

    private WeccLinesScheduleEnrichmentFunction weccLinesScheduleEnrichmentFunction;
    private WeccLinesScheduleEnrichmentFunctionMockUp weccLinesScheduleEnrichmentFunctionMockUp;

    @Mocked
    private GeographyClient geographyClient;

    @Mocked
    private CutoffOffsetService cutoffOffsetService;

    public WeccLinesScheduleEnrichmentFunctionTest() {
    }

    @Before
    public void setUp() {
        weccLinesScheduleEnrichmentFunction = new WeccLinesScheduleEnrichmentFunction(
                geographyClient, cutoffOffsetService);
        weccLinesScheduleEnrichmentFunctionMockUp =
                new WeccLinesScheduleEnrichmentFunctionMockUp();
    }

    /**
     * Test of accept method, of class WeccLinesScheduleEnrichmentFunction.
     * null all
     */
    @Test(expected = NullPointerException.class)
    public void testAcceptNullAll() throws NullPointerException {
        System.out.println("testAcceptNullAll");
        weccLinesScheduleEnrichmentFunction.accept(null, null);
    }

    /**
     * Test of accept method, of class WeccLinesScheduleEnrichmentFunction.
     * null scheduleData
     */
    @Test()
    public void testAcceptNullScheduleData() {
        System.out.println("testAcceptNullScheduleData");
        List<Schedule> scheduleData = null;
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        weccLinesScheduleEnrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);
        Assert.assertNull("scheduleData should be unchanged.", scheduleData);
    }

    /**
     * Test of accept method, of class WeccLinesScheduleEnrichmentFunction.
     * null serviceDiscoveryConfig and originCityName not enriched
     */
    @Test(expected = NullPointerException.class)
    public void testAcceptNullServiceDiscoveryConfigOriginCityNameNotEnriched() throws
            NullPointerException {
        System.out.println("testAcceptNullServiceDiscoveryConfigOriginCityNameNotEnriched");
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setScac("myScac");
        scheduleData.add(schedule);
        ServiceDiscoveryConfig serviceDiscoveryConfig = null;

        weccLinesScheduleEnrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);
    }

    /**
     * Test of accept method, of class WeccLinesScheduleEnrichmentFunction.
     * null serviceDiscoveryConfig and destinationCityName not enriched
     */
    @Test(expected = NullPointerException.class)
    public void testAcceptNullServiceDiscoveryConfigDestinationCityNameNotEnriched() throws
            NullPointerException {
        System.out.println("testAcceptNullServiceDiscoveryConfigOriginCityNameNotEnriched");
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setScac("myScac");
        scheduleData.add(schedule);
        ServiceDiscoveryConfig serviceDiscoveryConfig = null;

        weccLinesScheduleEnrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);
        Assert.assertNull("No enrichment should be applied.", scheduleData.get(0).
                getDestinationCityName());
    }

    /**
     * Test method applyGeographyEnrichment, of class ElasticSearchScheduleEnrichmentFunction
     * success origin countryName mapped
     */
    @Test
    public void testApplyGeographyEnrichmentSuccessCountryNameOrigin() {
        System.out.println("testApplyGeographyEnrichmentSuccessCountryNameOrigin");
        weccLinesScheduleEnrichmentFunctionMockUp.
                initializeApplyGeographyEnrichmentSuccessMockUp();
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setOriginUnloc("myUnLocCode");
        scheduleData.add(schedule);
        Map<String, Object> requestQueryParams = null;
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setHandledRequestParameters(requestQueryParams);

        weccLinesScheduleEnrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);

        Assert.assertEquals("Expected \"myCountryName\" value to be mapped ", "myCountryName",
                schedule.getOriginCountry());
    }

    /**
     * Test method applyGeographyEnrichment, of class ElasticSearchScheduleEnrichmentFunction
     * success origin cityName mapped
     */
    @Test
    public void testApplyGeographyEnrichmentSuccessCityNameOrigin() {
        System.out.println("testApplyGeographyEnrichmentSuccessCityNameOrigin");
        weccLinesScheduleEnrichmentFunctionMockUp.
                initializeApplyGeographyEnrichmentSuccessMockUp();
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setOriginUnloc("myUnLocCode");
        scheduleData.add(schedule);
        Map<String, Object> requestQueryParams = null;
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setHandledRequestParameters(requestQueryParams);

        weccLinesScheduleEnrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);

        Assert.assertEquals("Expected \"myCityName\" value to be mapped ", "myCityName", schedule.
                getOriginCityName());
    }

    /**
     * Test method applyGeographyEnrichment, of class ElasticSearchScheduleEnrichmentFunction
     * success origin subdivision mapped
     */
    @Test
    public void testApplyGeographyEnrichmentSuccessSubdivisionOrigin() {
        System.out.println("testApplyGeographyEnrichmentSuccessSubdivisionOrigin");
        weccLinesScheduleEnrichmentFunctionMockUp.
                initializeApplyGeographyEnrichmentSuccessMockUp();
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setOriginUnloc("myUnLocCode");
        scheduleData.add(schedule);
        Map<String, Object> requestQueryParams = null;
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setHandledRequestParameters(requestQueryParams);

        weccLinesScheduleEnrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);

        Assert.assertEquals("Expected \"mySubdivisionName\" value to be mapped ",
                "mySubdivisionName", schedule.getOriginSubdivision());
    }

    /**
     * Test method applyGeographyEnrichment, of class ElasticSearchScheduleEnrichmentFunction
     * success destination countryName mapped
     */
    @Test
    public void testApplyGeographyEnrichmentSuccessCountryNameDestination() {
        System.out.println("testApplyGeographyEnrichmentSuccessCountryNameDestination");
        weccLinesScheduleEnrichmentFunctionMockUp.
                initializeApplyGeographyEnrichmentSuccessMockUp();
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setDestinationUnloc("myUnLocCode");
        scheduleData.add(schedule);
        Map<String, Object> requestQueryParams = null;
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setHandledRequestParameters(requestQueryParams);

        weccLinesScheduleEnrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);

        Assert.assertEquals("Expected \"myCountryName\" value to be mapped ", "myCountryName",
                schedule.getDestinationCountry());
    }

    /**
     * Test method applyGeographyEnrichment, of class ElasticSearchScheduleEnrichmentFunction
     * success destination cityName mapped
     */
    @Test
    public void testApplyGeographyEnrichmentSuccessCityNameDestination() {
        System.out.println("testApplyGeographyEnrichmentSuccessCityNameDestination");
        weccLinesScheduleEnrichmentFunctionMockUp.
                initializeApplyGeographyEnrichmentSuccessMockUp();
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setDestinationUnloc("myUnLocCode");
        scheduleData.add(schedule);
        Map<String, Object> requestQueryParams = null;
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setHandledRequestParameters(requestQueryParams);

        weccLinesScheduleEnrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);

        Assert.assertEquals("Expected \"myCityName\" value to be mapped ", "myCityName", schedule.
                getDestinationCityName());
    }

    /**
     * Test method applyGeographyEnrichment, of class ElasticSearchScheduleEnrichmentFunction
     * success destination subdivision mapped
     */
    @Test
    public void testApplyGeographyEnrichmentSuccessSubdivisionDestination() {
        System.out.println("testApplyGeographyEnrichmentSuccessSubdivisionDestination");
        weccLinesScheduleEnrichmentFunctionMockUp.
                initializeApplyGeographyEnrichmentSuccessMockUp();
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setDestinationUnloc("myUnLocCode");
        scheduleData.add(schedule);
        Map<String, Object> requestQueryParams = null;
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setHandledRequestParameters(requestQueryParams);

        weccLinesScheduleEnrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);

        Assert.assertEquals("Expected \"mySubdivisionName\" value to be mapped ",
                "mySubdivisionName", schedule.getDestinationSubdivision());
    }

    /**
     * Test of accept method, of class WeccLinesScheduleEnrichmentFunction.
     * null serviceDiscoveryConfig and terminalCutoff not enriched
     */
    @Test(expected = NullPointerException.class)
    public void testAcceptNullServiceDiscoveryConfigTerminalCutoffNotEnriched() throws
            NullPointerException {
        System.out.println("testAcceptNullServiceDiscoveryConfigTerminalCutoffNotEnriched");
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setScac("myScac");
        scheduleData.add(schedule);
        ServiceDiscoveryConfig serviceDiscoveryConfig = null;

        weccLinesScheduleEnrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);
        Assert.assertNull("No enrichment should be applied.", scheduleData.get(0).
                getTerminalCutoff());
    }

    /**
     * Test of accept method, of class WeccLinesScheduleEnrichmentFunction.
     * success terminalCutoff enriched
     */
    @Test()
    public void testAcceptSuccessTerminalCutoffEnriched() {
        System.out.println("testAcceptSuccessTerminalCutoffEnriched");
        weccLinesScheduleEnrichmentFunctionMockUp.initializeApplyCutOffOffsetTerminalSuccessMockUp();
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setScac("myScac");
        schedule.setOriginDepartureDate(ZonedDateTime.parse("2016-01-03T00:00:00Z",
                DateTimeFormatter.ISO_DATE_TIME));
        scheduleData.add(schedule);
        Map<String, Object> requestQueryParams = null;
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setHandledRequestParameters(requestQueryParams);

        weccLinesScheduleEnrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);
        Assert.assertEquals("Expected estimatedTerminalCutoff value to be 2016-01-01T00:00:00Z",
                ZonedDateTime.parse("2016-01-01T00:00:00Z", DateTimeFormatter.ISO_DATE_TIME),
                schedule.getEstimatedTerminalCutoff());
    }
}
