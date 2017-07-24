package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.oceanschedules.rto.Schedule;
import java.util.List;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*; 

/**
 * Test class for EnrichmentService
 * 
 */
public class EnrichmentServiceTest {
    
    public EnrichmentServiceTest() {
    }
    
    @Before
    public void setUp() {
    }
    
    /**
     * Test of enrichScheduleData method, of class EnrichmentService.
     */
    @Test
    public void testEnrichScheduleData() {
        System.out.println("enrichScheduleData");
        String apiOwner = "";
        List<Schedule> scheduleData = null;
        Map<String, Object> requestQueryParams = null;
        EnrichmentService instance = null;
        instance.enrichScheduleData(apiOwner, scheduleData, requestQueryParams);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
