package com.inttra.mercury.oceanschedules.enrichment;

import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.enrichment.type.GeographyEnricher;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.rto.TransportLeg;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.Geography;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 *
 *
 */
@RunWith(JMockit.class)
public class GeographyEnricherTest {

    /**
     * Test method applyGeographyEnrichment, of class ElasticSearchScheduleEnrichmentFunction
     * null
     */
    @Test
    public void testApplyGeographyEnrichmentNull() {
        System.out.println("testApplyGeographyEnrichmentNull");
        List<Schedule> scheduleData = null;
        executeApplyGeographyEnrichment(null, null);
        Assert.assertNull(scheduleData);
    }

    /**
     * Test method applyGeographyEnrichment, of class ElasticSearchScheduleEnrichmentFunction
     * success origin countryName mapped
     */
    @Test
    public void testApplyGeographyEnrichmentSuccessCountryNameOrigin() {
        System.out.println("testApplyGeographyEnrichmentSuccessCountryNameOrigin");
        List<Schedule> scheduleData = createScheduleWithLegs("someUnLocCode");
        executeApplyGeographyEnrichment(scheduleData, "someUnLocCode");

        Assert.assertEquals("Expected \"myCountry\" value to be mapped ", "myCountry",
                scheduleData.get(0).getOriginCountry());
    }

    /**
     * Test method applyGeographyEnrichment, of class ElasticSearchScheduleEnrichmentFunction
     * success origin cityName mapped
     */
    @Test
    public void testApplyGeographyEnrichmentSuccessCityNameOrigin() {
        System.out.println("testApplyGeographyEnrichmentSuccessCityNameOrigin");
        List<Schedule> scheduleData = createScheduleWithLegs("someUnLocCode");
        executeApplyGeographyEnrichment(scheduleData, "someUnLocCode");

        Assert.assertEquals("Expected \"myLocation\" value to be mapped ", "myLocation",
                scheduleData.get(0).getOriginCityName());
    }

    /**
     * Test method applyGeographyEnrichment, of class ElasticSearchScheduleEnrichmentFunction
     * success origin subdivision mapped
     */
    @Test
    public void testApplyGeographyEnrichmentSuccessSubdivisionOrigin() {
        System.out.println("testApplyGeographyEnrichmentSuccessSubdivisionOrigin");
        List<Schedule> scheduleData = createScheduleWithLegs("someUnLocCode");
        executeApplyGeographyEnrichment(scheduleData, "someUnLocCode");

        Assert.assertEquals("Expected \"mySubdivision\" value to be mapped ",
                "mySubdivision", scheduleData.get(0).getOriginSubdivision());
    }

    /**
     * Test method applyGeographyEnrichment, of class ElasticSearchScheduleEnrichmentFunction
     * success destination countryName mapped
     */
    @Test
    public void testApplyGeographyEnrichmentSuccessCountryNameDestination() {
        System.out.println("testApplyGeographyEnrichmentSuccessCountryNameDestination");
        List<Schedule> scheduleData = createScheduleWithLegs("someUnLocCode");
        executeApplyGeographyEnrichment(scheduleData, "someUnLocCode");

        Assert.assertEquals("Expected \"myCountry\" value to be mapped ", "myCountry",
                scheduleData.get(0).getDestinationCountry());
    }

    /**
     * Test method applyGeographyEnrichment, of class ElasticSearchScheduleEnrichmentFunction
     * success destination cityName mapped
     */
    @Test
    public void testApplyGeographyEnrichmentSuccessCityNameDestination() {
        System.out.println("testApplyGeographyEnrichmentSuccessCityNameDestination");
        List<Schedule> scheduleData = createScheduleWithLegs("someUnLocCode");
        executeApplyGeographyEnrichment(scheduleData, "someUnLocCode");

        Assert.assertEquals("Expected \"myLocation\" value to be mapped ", "myLocation",
                scheduleData.get(0).getDestinationCityName());
    }

    /**
     * Test method applyGeographyEnrichment, of class ElasticSearchScheduleEnrichmentFunction
     * success destination subdivision mapped
     */
    @Test
    public void testApplyGeographyEnrichmentSuccessSubdivisionDestination() {
        System.out.println("testApplyGeographyEnrichmentSuccessSubdivisionDestination");
        List<Schedule> scheduleData = createScheduleWithLegs("someUnLocCode");
        executeApplyGeographyEnrichment(scheduleData, "someUnLocCode");

        Assert.assertEquals("Expected \"mySubdivision\" value to be mapped ",
                "mySubdivision", scheduleData.get(0).getDestinationSubdivision());
    }

    /**
     * Test method applyGeographyEnrichment, Schedule With Legs - Country Pass
     * success origin countryName mapped
     */
    @Test
    public void testApplyGeographyEnrichmentWithLegsCountryPass() {
        List<Schedule> scheduleData = createScheduleWithLegs("someUnLocCode");
        TransportLeg transportLeg = scheduleData.get(0).getLegs().get(0);
        executeApplyGeographyEnrichment(scheduleData, "someUnLocCode");

        Assert.assertEquals("myCountry", transportLeg.getDepartureCountry());
        Assert.assertEquals("myCountry", transportLeg.getArrivalCountry());
    }

    /**
     * Test method applyGeographyEnrichment, Schedule With Legs - Country Fail
     * success origin countryName mapped
     */
    @Test
    public void testApplyGeographyEnrichmentWithLegsCountryFail() {
        List<Schedule> scheduleData = createScheduleWithLegs("someUnLocCode");
        TransportLeg transportLeg = scheduleData.get(0).getLegs().get(0);
        transportLeg.setDepartureUnloc(null);
        transportLeg.setArrivalUnloc(null);
        executeApplyGeographyEnrichment(scheduleData, "someUnLocCode");

        Assert.assertEquals(null, transportLeg.getDepartureCityName());
        Assert.assertEquals(null, transportLeg.getArrivalCityName());
    }

    /**
     * Test method applyGeographyEnrichment, Schedule With Legs - City Name Pass
     * success origin countryName mapped
     */
    @Test
    public void testApplyGeographyEnrichmentWithLegsCityNamePass() {
        List<Schedule> scheduleData = createScheduleWithLegs("someUnLocCode");
        TransportLeg transportLeg = scheduleData.get(0).getLegs().get(0);
        executeApplyGeographyEnrichment(scheduleData, "someUnLocCode");

        Assert.assertEquals("myLocation", transportLeg.getDepartureCityName());
        Assert.assertEquals("myLocation", transportLeg.getArrivalCityName());
    }

    /**
     * Test method applyGeographyEnrichment, Schedule With Legs - City Name Fail
     * success origin countryName mapped
     */
    @Test
    public void testApplyGeographyEnrichmentWithLegsCityNameFail() {
        List<Schedule> scheduleData = createScheduleWithLegs("someUnLocCode");
        TransportLeg transportLeg = scheduleData.get(0).getLegs().get(0);
        transportLeg.setDepartureUnloc(null);
        transportLeg.setArrivalUnloc(null);
        executeApplyGeographyEnrichment(scheduleData, "someUnLocCode");

        Assert.assertEquals(null, transportLeg.getDepartureCityName());
        Assert.assertEquals(null, transportLeg.getArrivalCityName());
    }

    private void executeApplyGeographyEnrichment(List<Schedule> scheduleData, String unloc) {
        Map<String, Object> requestQueryParams = null;
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setHandledRequestParameters(requestQueryParams);
        Map<String, Geography> unLocCodeMap = new HashMap<>();
        unLocCodeMap.put(unloc, buildGeography(unloc));
        GeographyEnricher.applyGeographyEnrichment(scheduleData, unLocCodeMap);
    }

    private Geography buildGeography(String unloc) {
        Geography geography = new Geography();
        geography.setUnLocode(unloc);
        geography.setCountryName("myCountry");
        geography.setSubdivisionName("mySubdivision");
        geography.setLocationName("myLocation");
        return geography;
    }

    private List<Schedule> createScheduleWithLegs(String unloc) {
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setOriginUnloc(unloc);
        schedule.setDestinationUnloc(unloc);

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
