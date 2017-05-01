package com.inttra.mercury.oceanschedules.util;

import java.util.List;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import junit.framework.Assert;
import mockit.Deencapsulation;
import mockit.integration.junit4.JMockit;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Unit tests for the ScheduleSearchHelper class
 * 
 */
@RunWith(JMockit.class)
public class ScheduleSearchHelperTest {
    
    private final ScheduleSearchHelper scheduleSearchHelper;
    
    public ScheduleSearchHelperTest() {
        scheduleSearchHelper = new ScheduleSearchHelper();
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
     * Test of resolveRequestedScacCodes method, of class ScheduleSearchHelper.
     * null values
     */
    @Test
    public void testResolveRequestedScacCodesNullAll() {
        System.out.println("resolveRequestedScacCodesNullAll");
        List<String> result = Deencapsulation.invoke(scheduleSearchHelper, "resolveRequestedScacCodes", MultivaluedMap.class);
        Assert.assertEquals("Expected result to contain all scac codes ", ScacCode.values().length, result.size());
    }
    
    /**
     * Test of resolveRequestedScacCodes method, of class ScheduleSearchHelper.
     * success with valid scac
     */
    @Test
    public void testResolveRequestedScacCodesSuccessWithValidScac() {
        System.out.println("testResolveRequestedScacCodesSuccess");
        List<String> result = Deencapsulation.invoke(scheduleSearchHelper, "resolveRequestedScacCodes", populateValidFilterMap());
        Assert.assertEquals("Expected result to contain scac code \"scac1001\" ", ScacCode.SCAC1001.getCode().toLowerCase(), result.get(0));
    }
    
    /**
     * Test of resolveRequestedScacCodes method, of class ScheduleSearchHelper.
     * success with invalid scac
     */
    @Test
    public void testResolveRequestedScacCodesSuccessWithInValidScac() {
        System.out.println("testResolveRequestedScacCodesSuccess");
        List<String> result = Deencapsulation.invoke(scheduleSearchHelper, "resolveRequestedScacCodes", populateInvalidFilterMap());
        Assert.assertEquals("Expected result to be null", null, result);
    }
    
    /**
     * Test of resolveRequestedScacCodes method, of class ScheduleSearchHelper.
     * success no scac filter
     */
    @Test
    public void testResolveRequestedScacCodesSuccessWithNoScac() {
        System.out.println("testResolveRequestedScacCodesSuccess");
        List<String> result = Deencapsulation.invoke(scheduleSearchHelper, "resolveRequestedScacCodes", populateNoScacFilterMap());
        Assert.assertEquals("Expected result to contain all scac codes ", ScacCode.values().length, result.size());
    }
    
    /**
     * Test of resolveRequestedScacCodes method, of class ScheduleSearchHelper.
     * success null scac code
     */
    @Test
    public void testResolveRequestedScacCodesSuccessWithNullScac() {
        System.out.println("testResolveRequestedScacCodesSuccess");
        List<String> result = Deencapsulation.invoke(scheduleSearchHelper, "resolveRequestedScacCodes", populateNullFilterMapValues());
        Assert.assertEquals("Expected result to contain all scac codes ", ScacCode.values().length, result.size());
    }
    
    private MultivaluedMap<String, String> populateValidFilterMap() {
        MultivaluedMap<String, String> mvmap = new MultivaluedHashMap();
        mvmap.add("scac", "scac1001");
        return mvmap;
    }
    
    private MultivaluedMap<String, String> populateInvalidFilterMap() {
        MultivaluedMap<String, String> mvmap = new MultivaluedHashMap();
        mvmap.add("scac", "xyzabc");
        return mvmap;
    }
    
    private MultivaluedMap<String, String> populateNoScacFilterMap() {
        MultivaluedMap<String, String> mvmap = new MultivaluedHashMap();
        mvmap.add("arrival", "xyzabc");
        mvmap.add("dest", "xyzabc");
        return mvmap;
    }
    
    private MultivaluedMap<String, String> populateNullFilterMapValues() {
        MultivaluedMap<String, String> mvmap = new MultivaluedHashMap();
        mvmap.add("scac", null);
        return mvmap;
    }
}
