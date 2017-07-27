package com.inttra.mercury.oceanschedules.config;

import com.inttra.mercury.oceanschedules.enrichment.EnrichmentFunction;
import com.inttra.mercury.oceanschedules.request.ApiRequestConfiguratorFunction;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.translator.ScheduleTranslatorFunction;
import com.inttra.mercury.oceanschedules.util.ResourceOwner;
import com.inttra.mercury.oceanschedules.util.SpecialCharacter;
import jersey.repackaged.com.google.common.collect.ImmutableMap;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test class for ApiAggregationStrategy
 *
 */
public class ApiAggregationStrategyTest {
    
    public ApiAggregationStrategyTest() {
    }
    
    @BeforeClass
    public static void setUpClass() {
    }
    
    @AfterClass
    public static void tearDownClass() {
    }
    
    @Before
    public void setUp() {
    }
    
    @After
    public void tearDown() {
    }

    /**
     * Test of buildScheduleFunctionMapKey method, of class ApiAggregationStrategy.
     */
    @Test
    public void testBuildScheduleFunctionMapKeyInttraOwner() {
        System.out.println("buildScheduleFunctionMapKey");
        String owner = ResourceOwner.INTTRA.getOwner();
        String expected = owner + SpecialCharacter.UNDERSCORE.getCharacter() + ServiceLocator.SCHEDULE;
        String result = ApiAggregationStrategy.buildScheduleFunctionMapKey(owner);
        assertEquals(expected, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getApiConfigurationFunctionMap method, of class ApiAggregationStrategy.
     */
    @Test
    public void testGetApiConfigurationFunctionMap() {
        System.out.println("getApiConfigurationFunctionMap");
        ApiAggregationStrategy instance = null;
        ImmutableMap<String, ApiRequestConfiguratorFunction> expResult = null;
        ImmutableMap<String, ApiRequestConfiguratorFunction> result = instance.getApiConfigurationFunctionMap();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getTranslatorFunctionMap method, of class ApiAggregationStrategy.
     */
    @Test
    public void testGetTranslatorFunctionMap() {
        System.out.println("getTranslatorFunctionMap");
        ApiAggregationStrategy instance = null;
        ImmutableMap<String, ScheduleTranslatorFunction> expResult = null;
        ImmutableMap<String, ScheduleTranslatorFunction> result = instance.getTranslatorFunctionMap();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getEnrichmentFunctionMap method, of class ApiAggregationStrategy.
     */
    @Test
    public void testGetEnrichmentFunctionMap() {
        System.out.println("getEnrichmentFunctionMap");
        ApiAggregationStrategy instance = null;
        ImmutableMap<String, EnrichmentFunction> expResult = null;
        ImmutableMap<String, EnrichmentFunction> result = instance.getEnrichmentFunctionMap();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of equals method, of class ApiAggregationStrategy.
     */
    @Test
    public void testEquals() {
        System.out.println("equals");
        Object o = null;
        ApiAggregationStrategy instance = null;
        boolean expResult = false;
        boolean result = instance.equals(o);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of hashCode method, of class ApiAggregationStrategy.
     */
    @Test
    public void testHashCode() {
        System.out.println("hashCode");
        ApiAggregationStrategy instance = null;
        int expResult = 0;
        int result = instance.hashCode();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of toString method, of class ApiAggregationStrategy.
     */
    @Test
    public void testToString() {
        System.out.println("toString");
        ApiAggregationStrategy instance = null;
        String expResult = "";
        String result = instance.toString();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
