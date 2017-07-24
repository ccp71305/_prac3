package com.inttra.mercury.oceanschedules.enrichment;

import com.inttra.mercury.oceanschedules.rto.Schedule;
import java.util.List;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test class for ElasticSearchScheduleEnrichmentFunction
 *
 */
public class ElasticSearchScheduleEnrichmentFunctionTest {
    
    public ElasticSearchScheduleEnrichmentFunctionTest() {
    }
    
    @Before
    public void setUp() {
    }
    
    /**
     * Test of accept method, of class ElasticSearchScheduleEnrichmentFunction.
     */
    @Test
    public void testAccept() {
        System.out.println("accept");
        List<Schedule> scheduleData = null;
        Map<String, Object> requestQueryParams = null;
        ElasticSearchScheduleEnrichmentFunction instance = null;
        instance.accept(scheduleData, requestQueryParams);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
