package com.inttra.mercury.oceanschedules.util;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.Geography;
import junit.framework.Assert;
import mockit.Deencapsulation;
import mockit.integration.junit4.JMockit;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/**
 * Unit tests for the ScheduleSearchHelper class
 */
@RunWith(JMockit.class)
public class ScheduleSearchHelperTest {

    private final ScheduleSearchHelper scheduleSearchHelper;

    public ScheduleSearchHelperTest() {
        scheduleSearchHelper = new ScheduleSearchHelper();
    }

    /**
     * Test of splitScacCodeStringToUppercase method, of class ScheduleSearchHelper.
     * null values
     */
    @Test
    public void testSplitScacCodeStringToUppercaseNullAll() {
        System.out.println("testSplitScacCodeStringToUppercaseNullAll");
        List<String> result = Deencapsulation.invoke(scheduleSearchHelper, "splitScacCodeStringToUppercase", String.class);
        Assert.assertEquals("Expected result to be null ", null, result);
    }

    /**
     * Test of splitScacCodeStringToUppercase method, of class ScheduleSearchHelper.
     * success with invalid scac
     */
    @Test
    public void testSplitScacCodeStringToUppercaseSuccessWithInValidScac() {
        System.out.println("testSplitScacCodeStringToUppercaseSuccessWithInValidScac");
        List<String> result = Deencapsulation.invoke(scheduleSearchHelper, "splitScacCodeStringToUppercase", "scacXXXXXXXX1001");
        Assert.assertEquals("Expected result to be \"SCACXXXXXXXX1001\" ", "SCACXXXXXXXX1001", result.get(0));
    }

    /**
     * Test of splitScacCodeStringToUppercase method, of class ScheduleSearchHelper.
     * success no scac filter
     */
    @Test
    public void testSplitScacCodeStringToUppercaseSuccessWithNoScac() {
        System.out.println("testSplitScacCodeStringToUppercaseSuccessWithNoScac");
        List<String> result = Deencapsulation.invoke(scheduleSearchHelper, "splitScacCodeStringToUppercase", "");
        Assert.assertEquals("Expected result to be null ", null, result);
    }

    /**
     * Test of splitScacCodeStringToUppercase method, of class ScheduleSearchHelper.
     * success null scac code
     */
    @Test
    public void testSplitScacCodeStringToUppercaseSuccessWithNullScac() {
        System.out.println("testSplitScacCodeStringToUppercaseSuccessWithNullScac");
        List<String> result = Deencapsulation.invoke(scheduleSearchHelper, "splitScacCodeStringToUppercase", String.class);
        Assert.assertEquals("Expected result to be null ", null, result);
    }

    @Test
    public void testEnforceDatePatternSuccess() {
        System.out.println("testEnforceDatePatternSuccess");
        boolean checkDate = Deencapsulation.invoke(scheduleSearchHelper, "enforceDatePattern", new Class<?>[]{String.class, TimeAttribute.class}, "2017-02-02T00:00:00Z", TimeAttribute.HAMBURG_SUD_DATE_PATTERN);
        Assert.assertEquals("Expects flag to be true", true, checkDate);
    }

    @Test
    public void testGetQueryParameterValuePass() {
        Map<String, Object> requestQueryParams = createRequestQueryParams();
        String k1 = "key1";
        String k2 = "key2";

        String v1 = ScheduleSearchHelper.getQueryParameterValue(requestQueryParams,k1,String.class );
        Geography v2 = ScheduleSearchHelper.getQueryParameterValue(requestQueryParams,k2,Geography.class );

        assertEquals("Value 1 should be a String Object", v1.getClass(), String.class);
        assertEquals("Value 2 should be a Geography", v2.getClass(), Geography.class);
    }

    @Test
    public void testGetQueryParameterValueFail() {
        Map<String, Object> requestQueryParams = createRequestQueryParams();
        String k1 = "key1";
        String k2 = "key2";

        Geography v1 = ScheduleSearchHelper.getQueryParameterValue(requestQueryParams,k1,Geography.class );
        String v2 = ScheduleSearchHelper.getQueryParameterValue(requestQueryParams,k2,String.class );

        assertNull("Value 1 should be null since wrong class type was used", v1);
        assertNull("Value 2 should be null since wrong class type was used", v2);
    }

    @Test
    public void testEnforceDatePatternFail() {
        System.out.println("testEnforceDatePatternFail");
        boolean checkDate = Deencapsulation.invoke(scheduleSearchHelper, "enforceDatePattern", new Class<?>[]{String.class, TimeAttribute.class}, "2017-02-02 00:00", TimeAttribute.HAMBURG_SUD_DATE_PATTERN);
        Assert.assertEquals("Expects flag to be false", false, checkDate);
    }


    private Map<String, Object> createRequestQueryParams() {
        Map<String, Object> requestQueryParams = new HashMap<>();
        requestQueryParams.put( "key1","test");
        requestQueryParams.put( "key2",new Geography());
        return requestQueryParams;
    }
}
