package com.inttra.mercury.oceanschedules.util;

import java.util.List;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import junit.framework.Assert;
import mockit.Deencapsulation;
import mockit.integration.junit4.JMockit;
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
    
    /**
     * Test of resolveRequestedScacCodes method, of class ScheduleSearchHelper.
     * null values
     */
    @Test
    public void testResolveRequestedScacCodesNullAll() {
        System.out.println("resolveRequestedScacCodesNullAll");
        List<String> result = Deencapsulation.invoke(scheduleSearchHelper, "resolveRequestedScacCodes", String.class);
        Assert.assertEquals("Expected result to be null ", null, result);
    }
    
    /**
     * Test of resolveRequestedScacCodes method, of class ScheduleSearchHelper.
     * success with valid scac
     */
    @Test
    public void testResolveRequestedScacCodesSuccessWithValidScac() {
        System.out.println("testResolveRequestedScacCodesSuccess");
        List<String> result = Deencapsulation.invoke(scheduleSearchHelper, "resolveRequestedScacCodes", "scac1001");
        Assert.assertEquals("Expected result to contain scac code \"scac1001\" ", ScacCode.SCAC1001.getCode().toLowerCase(), result.get(0));
    }
    
    /**
     * Test of resolveRequestedScacCodes method, of class ScheduleSearchHelper.
     * success with invalid scac
     */
    @Test
    public void testResolveRequestedScacCodesSuccessWithInValidScac() {
        System.out.println("testResolveRequestedScacCodesSuccess");
        List<String> result = Deencapsulation.invoke(scheduleSearchHelper, "resolveRequestedScacCodes", "scacXXXXXXXX1001");
        Assert.assertEquals("Expected result to be \"scacXXXXXXXX1001\" ", "scacXXXXXXXX1001", result.get(0));
    }
    
    /**
     * Test of resolveRequestedScacCodes method, of class ScheduleSearchHelper.
     * success no scac filter
     */
    @Test
    public void testResolveRequestedScacCodesSuccessWithNoScac() {
        System.out.println("testResolveRequestedScacCodesSuccess");
        List<String> result = Deencapsulation.invoke(scheduleSearchHelper, "resolveRequestedScacCodes", "");
        Assert.assertEquals("Expected result to be null ", null, result);
    }
    
    /**
     * Test of resolveRequestedScacCodes method, of class ScheduleSearchHelper.
     * success null scac code
     */
    @Test
    public void testResolveRequestedScacCodesSuccessWithNullScac() {
        System.out.println("testResolveRequestedScacCodesSuccess");
        List<String> result = Deencapsulation.invoke(scheduleSearchHelper, "resolveRequestedScacCodes", String.class);
        Assert.assertEquals("Expected result to be null ", null, result);
    }
}
