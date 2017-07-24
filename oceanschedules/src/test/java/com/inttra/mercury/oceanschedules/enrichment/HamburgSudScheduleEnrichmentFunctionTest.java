package com.inttra.mercury.oceanschedules.enrichment;

import com.google.common.collect.Lists;
import com.inttra.mercury.oceanschedules.client.GeographyClient;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.rto.TransportLeg;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import mockit.Deencapsulation;
import mockit.Mocked;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class for HamburgSudScheduleEnrichmentFunction
 */
public class HamburgSudScheduleEnrichmentFunctionTest {
    
    private HamburgSudScheduleEnrichmentFunction hamburgSudScheduleEnrichmentFunction;
    
    @Mocked
    private GeographyClient geographyClient;
    
    public HamburgSudScheduleEnrichmentFunctionTest() {
    }
    
    @Before
    public void setUp() {
        hamburgSudScheduleEnrichmentFunction = new HamburgSudScheduleEnrichmentFunction(geographyClient);
    }
    
    /**
     * Test of accept method, of class HamburgSudScheduleEnrichmentFunction.
     * null
     */
    @Test
    public void testAcceptNull() {
        System.out.println("testAcceptNull");
        List<Schedule> scheduleData = null;
        Map<String, Object> requestQueryParams = null;
        hamburgSudScheduleEnrichmentFunction.accept(scheduleData, requestQueryParams);
        Assert.assertNull(scheduleData);
    }
    
    /**
     * Test of updateScheduleOrigin method, of class HamburgSudScheduleEnrichmentFunction.
     * null
     */
    @Test
    public void testUpdateScheduleOriginNull() {
        System.out.println("testUpdateScheduleOriginNull");
        Schedule schedule = null;
        TransportLeg transportLeg = null;
        Deencapsulation.invoke(hamburgSudScheduleEnrichmentFunction, "updateScheduleOrigin",
                new Class<?>[] {Schedule.class, TransportLeg.class}, schedule, transportLeg);
        Assert.assertNull(schedule);
    }
    
    /**
     * Test of updateScheduleOrigin method, of class HamburgSudScheduleEnrichmentFunction.
     * success
     */
    @Test
    public void testUpdateScheduleOriginSuccess() {
        System.out.println("testUpdateScheduleOriginSuccess");
        ZonedDateTime now = ZonedDateTime.now();
        Schedule schedule = new Schedule();
        TransportLeg transportLeg = getDepartureTransportLeg(now);
        
        Schedule expectedSchedule = new Schedule();
        expectedSchedule.setOriginUnloc("departureUnLoc");
        expectedSchedule.setOriginCountry("departureCountry");
        expectedSchedule.setOriginCityName("departureCityName");
        expectedSchedule.setOriginTerminal("departureTerminal");
        expectedSchedule.setOriginDepartureDate(now);
        expectedSchedule.setOriginSubdivision("departureSubdivision");
        
        Deencapsulation.invoke(hamburgSudScheduleEnrichmentFunction, "updateScheduleOrigin",
                new Class<?>[] {Schedule.class, TransportLeg.class}, schedule, transportLeg);
        Assert.assertEquals(expectedSchedule, schedule);
    }

    /**
     * Test of updateScheduleDestination method, of class HamburgSudScheduleEnrichmentFunction.
     * null
     */
    @Test
    public void testUpdateScheduleDestinationNull() {
        System.out.println("testUpdateScheduleOriginNull");
        Schedule schedule = null;
        TransportLeg transportLeg = null;
        Deencapsulation.invoke(hamburgSudScheduleEnrichmentFunction, "updateScheduleDestination",
                new Class<?>[] {Schedule.class, TransportLeg.class}, schedule, transportLeg);
        Assert.assertNull(schedule);
    }
    
    /**
     * Test of updateScheduleDestination method, of class HamburgSudScheduleEnrichmentFunction.
     * success
     */
    @Test
    public void testUpdateScheduleDestinationSuccess() {
        System.out.println("testUpdateScheduleDestinationSuccess");
        ZonedDateTime now = ZonedDateTime.now();
        Schedule schedule = new Schedule();
        TransportLeg transportLeg = getArrivalTransportLeg(now);
        
        Schedule expectedSchedule = new Schedule();
        expectedSchedule.setDestinationUnloc("arrivalUnLoc");
        expectedSchedule.setDestinationCountry("arrivalCountry");
        expectedSchedule.setDestinationCityName("arrivalCityName");
        expectedSchedule.setDestinationTerminal("arrivalTerminal");
        expectedSchedule.setDestinationArrivalDate(now);
        expectedSchedule.setDestinationSubdivision("arrivalSubdivision");
        
        Deencapsulation.invoke(hamburgSudScheduleEnrichmentFunction, "updateScheduleDestination",
                new Class<?>[] {Schedule.class, TransportLeg.class}, schedule, transportLeg);
        Assert.assertEquals(expectedSchedule, schedule);
    }
    
    private TransportLeg getDepartureTransportLeg(ZonedDateTime now) {
        TransportLeg transportLeg = new TransportLeg();
        transportLeg.setDepartureUnloc("departureUnLoc");
        transportLeg.setDepartureCountry("departureCountry");
        transportLeg.setDepartureDate(now);
        transportLeg.setDepartureSubdivision("departureSubdivision");
        transportLeg.setDepartureCityName("departureCityName");
        transportLeg.setDepartureTerminal("departureTerminal");
        return transportLeg;
    }
    
    private TransportLeg getArrivalTransportLeg(ZonedDateTime now) {
        TransportLeg transportLeg = new TransportLeg();
        transportLeg.setArrivalUnloc("arrivalUnLoc");
        transportLeg.setArrivalCountry("arrivalCountry");
        transportLeg.setArrivalDate(now);
        transportLeg.setArrivalSubdivision("arrivalSubdivision");
        transportLeg.setArrivalCityName("arrivalCityName");
        transportLeg.setArrivalTerminal("arrivalTerminal");
        return transportLeg;
    }
}
