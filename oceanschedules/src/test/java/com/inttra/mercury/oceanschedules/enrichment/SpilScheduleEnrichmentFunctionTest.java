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
 * Test class for SpilScheduleEnrichmentFunction class
 *
 */
@RunWith(JMockit.class)
public class SpilScheduleEnrichmentFunctionTest {

    private SpilScheduleEnrichmentFunction spilScheduleEnrichmentFunction;
    private SpilScheduleEnrichmentFunctionMockUp spilScheduleEnrichmentFunctionMockUp;

    @Mocked
    private GeographyClient geographyClient;

    @Mocked
    private CutoffOffsetService cutoffOffsetService;

    public SpilScheduleEnrichmentFunctionTest() {
    }

    @Before
    public void setUp() {
        spilScheduleEnrichmentFunction = new SpilScheduleEnrichmentFunction(
                geographyClient, cutoffOffsetService);
        spilScheduleEnrichmentFunctionMockUp =
                new SpilScheduleEnrichmentFunctionMockUp();
    }

    /**
     * Test of accept method, of class SpilScheduleEnrichmentFunction.
     * null all
     */
    @Test(expected = NullPointerException.class)
    public void testAcceptNullAll() throws NullPointerException {
        System.out.println("testAcceptNullAll");
        spilScheduleEnrichmentFunction.accept(null, null);
    }

    /**
     * Test of accept method, of class SpilScheduleEnrichmentFunction.
     * null scheduleData
     */
    @Test()
    public void testAcceptNullScheduleData() {
        System.out.println("testAcceptNullScheduleData");
        List<Schedule> scheduleData = null;
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        spilScheduleEnrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);
        Assert.assertNull("scheduleData should be unchanged.", scheduleData);
    }

    /**
     * Test of accept method, of class SpilScheduleEnrichmentFunction.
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

        spilScheduleEnrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);
    }

    /**
     * Test of accept method, of class SpilScheduleEnrichmentFunction.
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

        spilScheduleEnrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);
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
        spilScheduleEnrichmentFunctionMockUp.
                initializeApplyGeographyEnrichmentSuccessMockUp();
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setOriginUnloc("myUnLocCode");
        scheduleData.add(schedule);
        Map<String, Object> requestQueryParams = null;
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setHandledRequestParameters(requestQueryParams);

        spilScheduleEnrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);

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
        spilScheduleEnrichmentFunctionMockUp.
                initializeApplyGeographyEnrichmentSuccessMockUp();
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setOriginUnloc("myUnLocCode");
        scheduleData.add(schedule);
        Map<String, Object> requestQueryParams = null;
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setHandledRequestParameters(requestQueryParams);

        spilScheduleEnrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);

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
        spilScheduleEnrichmentFunctionMockUp.
                initializeApplyGeographyEnrichmentSuccessMockUp();
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setOriginUnloc("myUnLocCode");
        scheduleData.add(schedule);
        Map<String, Object> requestQueryParams = null;
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setHandledRequestParameters(requestQueryParams);

        spilScheduleEnrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);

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
        spilScheduleEnrichmentFunctionMockUp.
                initializeApplyGeographyEnrichmentSuccessMockUp();
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setDestinationUnloc("myUnLocCode");
        scheduleData.add(schedule);
        Map<String, Object> requestQueryParams = null;
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setHandledRequestParameters(requestQueryParams);

        spilScheduleEnrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);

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
        spilScheduleEnrichmentFunctionMockUp.
                initializeApplyGeographyEnrichmentSuccessMockUp();
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setDestinationUnloc("myUnLocCode");
        scheduleData.add(schedule);
        Map<String, Object> requestQueryParams = null;
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setHandledRequestParameters(requestQueryParams);

        spilScheduleEnrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);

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
        spilScheduleEnrichmentFunctionMockUp.
                initializeApplyGeographyEnrichmentSuccessMockUp();
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setDestinationUnloc("myUnLocCode");
        scheduleData.add(schedule);
        Map<String, Object> requestQueryParams = null;
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setHandledRequestParameters(requestQueryParams);

        spilScheduleEnrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);

        Assert.assertEquals("Expected \"mySubdivisionName\" value to be mapped ",
                "mySubdivisionName", schedule.getDestinationSubdivision());
    }

    /**
     * Test of accept method, of class SpilScheduleEnrichmentFunction.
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

        spilScheduleEnrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);
        Assert.assertNull("No enrichment should be applied.", scheduleData.get(0).
                getTerminalCutoff());
    }

    /**
     * Test of accept method, of class SpilScheduleEnrichmentFunction.
     * success terminalCutoff enriched
     */
    @Test()
    public void testAcceptSuccessTerminalCutoffEnriched() {
        System.out.println("testAcceptSuccessTerminalCutoffEnriched");
        spilScheduleEnrichmentFunctionMockUp.initializeApplyCutOffOffsetTerminalSuccessMockUp();
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setScac("myScac");
        schedule.setOriginDepartureDate(ZonedDateTime.parse("2016-01-03T00:00:00Z",
                DateTimeFormatter.ISO_DATE_TIME));
        scheduleData.add(schedule);
        Map<String, Object> requestQueryParams = null;
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setHandledRequestParameters(requestQueryParams);

        spilScheduleEnrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);
        Assert.assertEquals("Expected estimatedTerminalCutoff value to be 2016-01-01T00:00:00Z",
                ZonedDateTime.parse("2016-01-01T00:00:00Z", DateTimeFormatter.ISO_DATE_TIME),
                schedule.getEstimatedTerminalCutoff());
    }

    @Test()
    public void testTerminalCutOffEnriched() {
        System.out.println("testTerminalCutOffEnriched");
        spilScheduleEnrichmentFunctionMockUp.initializeApplyCutOffOffsetTerminalSuccessMockUp();
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setScac("myScac");
        schedule.setOriginDepartureDate(ZonedDateTime.parse("2016-01-03T00:00:00Z",
                DateTimeFormatter.ISO_DATE_TIME));
        schedule.setBkCutoff(ZonedDateTime.parse("2016-01-03T00:00:00Z",
                DateTimeFormatter.ISO_DATE_TIME));
        scheduleData.add(schedule);
        Map<String, Object> requestQueryParams = null;
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setHandledRequestParameters(requestQueryParams);

        spilScheduleEnrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);
        Assert.assertEquals("Expected terminalCutoff value to be 2016-01-03T00:00:00Z",
                ZonedDateTime.parse("2016-01-03T00:00:00Z", DateTimeFormatter.ISO_DATE_TIME),
                schedule.getTerminalCutoff());
    }
}
