package com.inttra.mercury.oceanschedules.enrichment;

import com.inttra.mercury.oceanschedules.client.GeographyClient;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.rto.CutoffOffset;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.rto.TransportLeg;
import com.inttra.mercury.oceanschedules.service.CutoffOffsetService;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import mockit.Deencapsulation;
import mockit.Mocked;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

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
        elasticSearchScheduleEnrichmentFunction = new ElasticSearchScheduleEnrichmentFunction(
                geographyClient, cutoffOffsetService);
        elasticSearchScheduleEnrichmentFunctionMockUp =
                new ElasticSearchScheduleEnrichmentFunctionMockUp();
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
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setHandledRequestParameters(requestQueryParams);
        elasticSearchScheduleEnrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);
        Assert.assertNull(scheduleData);
    }

    /**
     * Test method applyGeographyEnrichment, of class ElasticSearchScheduleEnrichmentFunction
     * success origin countryName mapped
     */
    @Test
    public void testApplyGeographyEnrichmentSuccessCountryNameOrigin() {
        System.out.println("testApplyGeographyEnrichmentSuccessCountryNameOrigin");
        elasticSearchScheduleEnrichmentFunctionMockUp.
                initializeApplyGeographyEnrichmentSuccessMockUp();
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setOriginUnloc("myUnLocCode");
        scheduleData.add(schedule);
        Map<String, Object> requestQueryParams = null;
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setHandledRequestParameters(requestQueryParams);

        elasticSearchScheduleEnrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);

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
        elasticSearchScheduleEnrichmentFunctionMockUp.
                initializeApplyGeographyEnrichmentSuccessMockUp();
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setOriginUnloc("myUnLocCode");
        scheduleData.add(schedule);
        Map<String, Object> requestQueryParams = null;
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setHandledRequestParameters(requestQueryParams);

        elasticSearchScheduleEnrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);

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
        elasticSearchScheduleEnrichmentFunctionMockUp.
                initializeApplyGeographyEnrichmentSuccessMockUp();
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setOriginUnloc("myUnLocCode");
        scheduleData.add(schedule);
        Map<String, Object> requestQueryParams = null;
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setHandledRequestParameters(requestQueryParams);

        elasticSearchScheduleEnrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);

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
        elasticSearchScheduleEnrichmentFunctionMockUp.
                initializeApplyGeographyEnrichmentSuccessMockUp();
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setDestinationUnloc("myUnLocCode");
        scheduleData.add(schedule);
        Map<String, Object> requestQueryParams = null;
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setHandledRequestParameters(requestQueryParams);

        elasticSearchScheduleEnrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);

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
        elasticSearchScheduleEnrichmentFunctionMockUp.
                initializeApplyGeographyEnrichmentSuccessMockUp();
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setDestinationUnloc("myUnLocCode");
        scheduleData.add(schedule);
        Map<String, Object> requestQueryParams = null;
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setHandledRequestParameters(requestQueryParams);

        elasticSearchScheduleEnrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);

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
        elasticSearchScheduleEnrichmentFunctionMockUp.
                initializeApplyGeographyEnrichmentSuccessMockUp();
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setDestinationUnloc("myUnLocCode");
        scheduleData.add(schedule);
        Map<String, Object> requestQueryParams = null;
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setHandledRequestParameters(requestQueryParams);

        elasticSearchScheduleEnrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);

        Assert.assertEquals("Expected \"mySubdivisionName\" value to be mapped ",
                "mySubdivisionName", schedule.getDestinationSubdivision());
    }

    @Test
    public void testApplyCutOffOffsetTerminalNull() {
        System.out.println("testApplyCutOffOffsetTerminalNull");
        List<Schedule> scheduleData = null;
        Map<String, Object> requestQueryParams = null;
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setHandledRequestParameters(requestQueryParams);

        elasticSearchScheduleEnrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);

        Assert.assertNull(scheduleData);
    }

    @Test
    public void testApplyCutOffOffsetTerminalSuccessTerminalCutOff() {
        System.out.println("testApplyCutOffOffsetTerminalSuccessTerminalCutOff");
        elasticSearchScheduleEnrichmentFunctionMockUp.
                initializeApplyCutOffOffsetTerminalSuccessMockUp();
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setScac("scac1");
        schedule.setOriginUnloc("myUnLocCode");
        scheduleData.add(schedule);

        Deencapsulation.invoke(elasticSearchScheduleEnrichmentFunction, "applyCutOffOffsetTerminal",
                new Class<?>[]{List.class}, scheduleData);

        Assert.assertEquals("Expected estimatedTerminalCutoff value to be 2016-01-01T00:00:00Z",
                ZonedDateTime.parse("2016-01-01T00:00:00Z", DateTimeFormatter.ISO_DATE_TIME),
                schedule.getEstimatedTerminalCutoff());
    }

    @Test
    public void testSetTerminalCutOffOffsetSuccess() {
        System.out.println("testSetTerminalCutOffOffsetSuccess");
        Schedule schedule = new Schedule();
        CutoffOffset cutoffOffset = new CutoffOffset();
        schedule.setOriginDepartureDate(ZonedDateTime.parse("2016-01-03T00:00:00Z",
                DateTimeFormatter.ISO_DATE_TIME));
        cutoffOffset.setTerminalCutoff(2);

        Deencapsulation.invoke(elasticSearchScheduleEnrichmentFunction,
                "setEstimatedTerminalCutoffOffset", new Class<?>[]{Schedule.class,
                    CutoffOffset.class}, schedule, cutoffOffset);

        Assert.assertEquals("Expected estimatedTerminalCutoff value to be 2016-01-01T00:00:00Z",
                ZonedDateTime.parse("2016-01-01T00:00:00Z", DateTimeFormatter.ISO_DATE_TIME),
                schedule.getEstimatedTerminalCutoff());
    }

    /**
     * Test method applyGeographyEnrichment, Schedule With Legs - Country Pass
     * success origin countryName mapped
     */
    @Test
    public void testApplyGeographyEnrichmentWithLegsCountryPass() {
        List<Schedule> scheduleData = executeApplyGeographyEnrichment("myUnLocCode");

        Assert.assertEquals("myCountryName", scheduleData.get(0).getLegs().get(0).
                getDepartureCountry());
        Assert.assertEquals("myCountryName", scheduleData.get(0).getLegs().get(0).
                getArrivalCountry());
    }

    /**
     * Test method applyGeographyEnrichment, Schedule With Legs - Country Fail
     * success origin countryName mapped
     */
    @Test
    public void testApplyGeographyEnrichmentWithLegsCountryFail() {
        List<Schedule> scheduleData = executeApplyGeographyEnrichment("otherUnLocCode");

        Assert.assertEquals(null, scheduleData.get(0).getLegs().get(0).getDepartureCityName());
        Assert.assertEquals(null, scheduleData.get(0).getLegs().get(0).getArrivalCityName());
    }

    /**
     * Test method applyGeographyEnrichment, Schedule With Legs - City Name Pass
     * success origin countryName mapped
     */
    @Test
    public void testApplyGeographyEnrichmentWithLegsCityNamePass() {
        List<Schedule> scheduleData = executeApplyGeographyEnrichment("myUnLocCode");

        Assert.assertEquals("myCityName", scheduleData.get(0).getLegs().get(0).
                getDepartureCityName());
        Assert.assertEquals("myCityName", scheduleData.get(0).getLegs().get(0).getArrivalCityName());
    }

    /**
     * Test method applyGeographyEnrichment, Schedule With Legs - City Name Fail
     * success origin countryName mapped
     */
    @Test
    public void testApplyGeographyEnrichmentWithLegsCityNameFail() {
        List<Schedule> scheduleData = executeApplyGeographyEnrichment("otherUnLocCode");

        Assert.assertEquals(null, scheduleData.get(0).getLegs().get(0).getDepartureCityName());
        Assert.assertEquals(null, scheduleData.get(0).getLegs().get(0).getArrivalCityName());
    }

    private List<Schedule> executeApplyGeographyEnrichment(String unloc) {
        elasticSearchScheduleEnrichmentFunctionMockUp.
                initializeApplyGeographyEnrichmentSuccessMockUp();
        List<Schedule> scheduleData = createScheduleWithLegs(unloc);

        Map<String, Object> requestQueryParams = null;
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setHandledRequestParameters(requestQueryParams);

        elasticSearchScheduleEnrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);
        return scheduleData;
    }

    private List<Schedule> createScheduleWithLegs(String unloc) {
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setOriginUnloc("notMyCode");

        TransportLeg leg = new TransportLeg();
        leg.setArrivalUnloc(unloc);
        leg.setDepartureUnloc(unloc);

        List<TransportLeg> legs = new ArrayList<>();
        legs.add(leg);

        schedule.setLegs(legs);
        scheduleData.add(schedule);

        return scheduleData;
    }
}
