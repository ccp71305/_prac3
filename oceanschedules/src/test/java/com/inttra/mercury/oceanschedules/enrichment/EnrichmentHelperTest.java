package com.inttra.mercury.oceanschedules.enrichment;

import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.rto.TransportLeg;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.GeographyIdentifier;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.LocationIdentifierAssociation;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.LocationIdentifierType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;


import com.inttra.mercury.oceanschedules.util.ScheduleSearchEnrichmentFields;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test class for EnrichmentHelper
 * 
 */
public class EnrichmentHelperTest {
    
    private EnrichmentHelper enrichmentHelper;
    
    public EnrichmentHelperTest() {
    }
    
    @Before
    public void setUp() {
        enrichmentHelper = new EnrichmentHelper();
    }
    
    
    /**
     * Test of extractScheduleUnLocCodes method, of class EnrichmentHelper.
     * null
     */
    @Test
    public void testExtractScheduleUnLocCodesNull() {
        System.out.println("testExtractScheduleUnLocCodesNull");
        Set<String> expected = new HashSet<>();
        Set<String> result = EnrichmentHelper.extractScheduleUnLocCodes(null);
        assertEquals(expected, result);
    }
    
    /**
     * Test of extractScheduleUnLocCodes method, of class EnrichmentHelper.
     * success
     */
    @Test
    public void testExtractScheduleUnLocCodesSuccess() {
        System.out.println("testExtractScheduleUnLocCodesSuccess");
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setOriginUnloc("originUnLocCode");
        schedule.setDestinationUnloc("destinationUnLocCode");
        scheduleData.add(schedule);
        
        Set<String> expUnLocCodes = new HashSet();
        expUnLocCodes.add("originUnLocCode");
        expUnLocCodes.add("destinationUnLocCode");
        
        Set<String> result = EnrichmentHelper.extractScheduleUnLocCodes(scheduleData);
        assertEquals(expUnLocCodes, result);
    }
    
    /**
     * Test of extractScheduleUnLocCodes method, of class EnrichmentHelper.
     * success unique
     */
    @Test
    public void testExtractScheduleUnLocCodesSuccessUnique() {
        System.out.println("testExtractScheduleUnLocCodesSuccessUnique");
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setOriginUnloc("unLocCode");
        schedule.setDestinationUnloc("unLocCode");
        scheduleData.add(schedule);
        
        Set<String> expUnLocCodes = new HashSet();
        expUnLocCodes.add("unLocCode");
        
        Set<String> result = EnrichmentHelper.extractScheduleUnLocCodes(scheduleData);
        assertEquals(expUnLocCodes, result);
    }

    /**
     * Test of applyDestinationEnrichment method, of class EnrichmentHelper.
     * null all
     */
    @Test(expected = NullPointerException.class)
    public void testApplyDestinationEnrichmentNullAll() throws NullPointerException {
        System.out.println("testApplyDestinationEnrichmentNullAll");
        EnrichmentHelper.applyDestinationEnrichment(null, null);
    }
    
    /**
     * Test of applyDestinationEnrichment method, of class EnrichmentHelper.
     * success
     */
    @Test
    public void testApplyDestinationEnrichment() {
        System.out.println("testApplyDestinationEnrichment");
        Schedule schedule = new Schedule();
        Geography geography = getGeography();
        
        Schedule expectedSchedule = new Schedule();
        expectedSchedule.setDestinationCityName(geography.getLocationName());
        expectedSchedule.setDestinationCountry(geography.getCountryName());
        expectedSchedule.setDestinationSubdivision(geography.getSubdivisionName());
        
        EnrichmentHelper.applyDestinationEnrichment(schedule, geography);
        assertEquals(expectedSchedule, schedule);
    }

    /**
     * Test of applyOriginEnrichment method, of class EnrichmentHelper.
     * null all
     */
    @Test(expected = NullPointerException.class)
    public void testApplyOriginEnrichmentNullAll() throws NullPointerException {
        System.out.println("testApplyOriginEnrichmentNullAll");
        EnrichmentHelper.applyDestinationEnrichment(null, null);
    }
    
    /**
     * Test of applyOriginEnrichment method, of class EnrichmentHelper.
     * success
     */
    @Test
    public void testApplyOriginEnrichment() {
        System.out.println("testApplyOriginEnrichment");
        Schedule schedule = new Schedule();
        Geography geography = getGeography();
        
        Schedule expectedSchedule = new Schedule();
        expectedSchedule.setOriginCityName(geography.getLocationName());
        expectedSchedule.setOriginCountry(geography.getCountryName());
        expectedSchedule.setOriginSubdivision(geography.getSubdivisionName());
        
        EnrichmentHelper.applyOriginEnrichment(schedule, geography);
        assertEquals(expectedSchedule, schedule);
    }

    /**
     * Test of extractTransportLegUnLocCodes method, of class EnrichmentHelper.
     * null
     */
    @Test
    public void testExtractTransportLegUnLocCodesNull() {
        System.out.println("testExtractTransportLegUnLocCodesNull");
        Set<String> expUnLocCodes = new HashSet();
        
        Set<String> result = EnrichmentHelper.extractTransportLegUnLocCodes(null);
        assertEquals(expUnLocCodes, result);
    }
    
    /**
     * Test of extractTransportLegUnLocCodes method, of class EnrichmentHelper.
     * success
     */
    @Test
    public void testExtractTransportLegUnLocCodes() {
        System.out.println("testExtractTransportLegUnLocCodes");
        List<Schedule> scheduleData = getScheduleDataWithTransportLegUnLocCodes();
        
        Set<String> expUnLocCodes = new HashSet();
        expUnLocCodes.add("departureUnlocCode");
        expUnLocCodes.add("arrivalUnlocCode");
        
        Set<String> result = EnrichmentHelper.extractTransportLegUnLocCodes(scheduleData);
        assertEquals(expUnLocCodes, result);
    }

    /**
     * Test of applyDepartureEnrichment method, of class EnrichmentHelper.
     * null
     */
    @Test(expected = NullPointerException.class)
    public void testApplyDepartureEnrichmentNull() throws NullPointerException {
        System.out.println("testApplyDepartureEnrichmentNull");
        EnrichmentHelper.applyDepartureEnrichment(null, null);
    }
    
    /**
     * Test of applyDepartureEnrichment method, of class EnrichmentHelper.
     * success
     */
    @Test
    public void testApplyDepartureEnrichmentSuccess() {
        System.out.println("testApplyDepartureEnrichmentSuccess");
        TransportLeg transportLeg = new TransportLeg();
        Geography geography = getGeography();
        
        TransportLeg expectedTransportLeg = new TransportLeg();
        expectedTransportLeg.setDepartureCityName(geography.getLocationName());
        expectedTransportLeg.setDepartureCountry(geography.getCountryName());
        expectedTransportLeg.setDepartureSubdivision(geography.getSubdivisionName());
        
        EnrichmentHelper.applyDepartureEnrichment(transportLeg, geography);
        assertEquals(expectedTransportLeg, transportLeg);
    }

    /**
     * Test of applyArrivalEnrichment method, of class EnrichmentHelper.
     * null
     */
    @Test(expected = NullPointerException.class)
    public void testApplyArrivalEnrichmentNull() throws NullPointerException {
        System.out.println("testApplyArrivalEnrichmentNull");
        EnrichmentHelper.applyArrivalEnrichment(null, null);
    }
    
    /**
     * Test of applyArrivalEnrichment method, of class EnrichmentHelper.
     * success
     */
    @Test
    public void testApplyArrivalEnrichmentSuccess() {
        System.out.println("testApplyArrivalEnrichmentSuccess");
        TransportLeg transportLeg = new TransportLeg();
        Geography geography = getGeography();
        
        TransportLeg expectedTransportLeg = new TransportLeg();
        expectedTransportLeg.setArrivalCityName(geography.getLocationName());
        expectedTransportLeg.setArrivalCountry(geography.getCountryName());
        expectedTransportLeg.setArrivalSubdivision(geography.getSubdivisionName());
        
        EnrichmentHelper.applyArrivalEnrichment(transportLeg, geography);
        assertEquals(expectedTransportLeg, transportLeg);
    }

    /**
     * Test of setAlternateUnloc method, of class EnrichmentHelper.
     * success
     */
    @Test
    public void testSetAlternateUnlocSuccess() {
        Map<String, Object> requestQueryParams = new HashMap<>();
        Geography origin =  getGeographyWithAlternateIds("CNSHA", "ABCDE","12345");
        requestQueryParams.put( ScheduleSearchEnrichmentFields.ORIGIN_GEOGRAPHY.getAttribute(),origin);

        Geography location1 =  getGeography();
        Geography location2 =  getGeographyWithAlternateIds("DDDDD", "A", "B");
        Map<String, Geography> source = new HashMap<>();
        source.put("ABCDE", location1);
        source.put("DDDDD", location2);
        EnrichmentHelper.setAlternateUnloc(source,requestQueryParams);

        assertEquals("ABCDE key should use CHSHA geography", source.get("ABCDE").getLocationName(), origin.getLocationName());
        assertEquals("DDDDD key should use DDDDD geography", source.get("DDDDD").getLocationName(), location2.getLocationName());

    }

    private Geography getGeographyWithAlternateIds(String unloc, String associationID, String prevId ) {
        Geography geography = new Geography();
        geography.setUnLocode(unloc);
        geography.setCountryName("myCountry");
        geography.setLocationName(unloc + "-CityName");
        geography.setSubdivisionName("mySubdivisionName");

        List<LocationIdentifierAssociation> locationIdentifierAssociations = new ArrayList<>();
        LocationIdentifierAssociation locationIdentifierAssociation = new LocationIdentifierAssociation();
        locationIdentifierAssociation.setValue(associationID);
        locationIdentifierAssociations.add(locationIdentifierAssociation);
        geography.setIdentifierAssociations(locationIdentifierAssociations);

        List<GeographyIdentifier<LocationIdentifierType>> ids = new ArrayList<>();
        GeographyIdentifier<LocationIdentifierType> id = new GeographyIdentifier<>();
        id.setValue(prevId);
        ids.add(id);
        geography.setIdentifiers(ids);

        return geography;
    }

    private Geography getGeography() {
        Geography geography = new Geography();
        geography.setCountryName("myCountry");
        geography.setLocationName("myCityName");
        geography.setSubdivisionName("mySubdivisionName");
        return geography;
    }
    
    private List<Schedule> getScheduleDataWithTransportLegUnLocCodes() {
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        List<TransportLeg> legs = new ArrayList<>();
        TransportLeg transportLeg = new TransportLeg();
        transportLeg.setDepartureUnloc("departureUnlocCode");
        transportLeg.setArrivalUnloc("arrivalUnlocCode");
        legs.add(transportLeg);
        schedule.setLegs(legs);
        scheduleData.add(schedule);
        return scheduleData;
    }
}
