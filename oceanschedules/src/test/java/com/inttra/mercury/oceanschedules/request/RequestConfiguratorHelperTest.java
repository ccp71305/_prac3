package com.inttra.mercury.oceanschedules.request;

import static com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria.DESTINATION_PORT;
import static com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria.ORIGIN_PORT;
import static com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria.WEEKS_OUT;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class for RequestConfiguratorHelper
 *
 */
@RunWith(JMockit.class)
public class RequestConfiguratorHelperTest {

    /**
     * Test of extractOriginUnlocCodes, of class RequestConfiguratorHelper.
     * null
     */
    @Test
    public void testExtractOriginUnlocCodesNull() {
        System.out.println("testExtractOriginUnlocCodesNull");
        Set<String> unLocCodes = RequestConfiguratorHelper.extractOriginUnlocCodes(null);
        Assert.assertEquals("Expected empty set", 0, unLocCodes.size());
    }

    /**
     * Test of extractOriginUnlocCodes, of class RequestConfiguratorHelper.
     * success
     */
    @Test
    public void testExtractOriginUnlocCodesSuccess() {
        System.out.println("testExtractOriginUnlocCodesSuccess");
        Map<String, Object> requestParameters = new HashMap<>();
        requestParameters.put(ORIGIN_PORT.getAttribute(), "myOriginPort");
        Set<String> unLocCodes = RequestConfiguratorHelper.
                extractOriginUnlocCodes(requestParameters);
        Assert.assertEquals("Expected origin unloc code equal to myOriginPort ", "myOriginPort",
                unLocCodes.iterator().next());
    }

    /**
     * Test of extractDestinationUnlocCodes, of class RequestConfiguratorHelper.
     * null
     */
    @Test
    public void testExtractDestinationUnlocCodesNull() {
        System.out.println("testExtractDestinationUnlocCodesNull");
        Set<String> unLocCodes = RequestConfiguratorHelper.extractDestinationUnlocCodes(null);
        Assert.assertEquals("Expected empty set", 0, unLocCodes.size());
    }

    /**
     * Test of extractDestinationUnlocCodes, of class RequestConfiguratorHelper.
     * success
     */
    @Test
    public void testExtractDestinationUnlocCodesSuccess() {
        System.out.println("testExtractDestinationUnlocCodesSuccess");
        Map<String, Object> requestParameters = new HashMap<>();
        requestParameters.put(ORIGIN_PORT.getAttribute(), "myDestinationPort");
        Set<String> unLocCodes = RequestConfiguratorHelper.
                extractOriginUnlocCodes(requestParameters);
        Assert.assertEquals("Expected destination unloc code equal to myDestinationPort ",
                "myDestinationPort", unLocCodes.iterator().next());
    }

    /**
     * Test of extractUnlocCodes, of class RequestConfiguratorHelper.
     * null all
     */
    @Test
    public void testExtractUnlocCodesNullAll() {
        System.out.println("testExtractUnlocCodesNullAll");
        Set<String> extractedUnlocCodes = RequestConfiguratorHelper.extractUnlocCodes(null, null);
        Assert.assertEquals("Expected empty set", 0, extractedUnlocCodes.size());
    }

    /**
     * Test of extractUnlocCodes, of class RequestConfiguratorHelper.
     * fail non-unloc parameter
     */
    @Test
    public void testExtractUnlocCodesFailNonUnlocParameter() {
        System.out.println("testExtractUnlocCodesFailNonUnlocParameter");
        Map<String, Object> requestParameters = new HashMap<>();
        requestParameters.put(WEEKS_OUT.getAttribute(), "myWeeksOut");
        Set<String> extractedUnlocCodes = RequestConfiguratorHelper.extractUnlocCodes(
                requestParameters, WEEKS_OUT);
        Assert.assertEquals("Expected empty set", 0, extractedUnlocCodes.size());
    }

    /**
     * Test of extractUnlocCodes, of class RequestConfiguratorHelper.
     * success origin
     */
    @Test
    public void testExtractUnlocCodesSuccessOrigin() {
        System.out.println("testExtractUnlocCodesSuccessOrigin");
        Map<String, Object> requestParameters = new HashMap<>();
        requestParameters.put(ORIGIN_PORT.getAttribute(), "myOriginPort");
        Set<String> extractedUnlocCodes = RequestConfiguratorHelper.extractUnlocCodes(
                requestParameters, ORIGIN_PORT);
        Assert.assertEquals("Expected origin unloc code equal to myOriginPort ",
                "myOriginPort", extractedUnlocCodes.iterator().next());
    }

    /**
     * Test of extractUnlocCodes, of class RequestConfiguratorHelper.
     * success destination
     */
    @Test
    public void testExtractUnlocCodesSuccessDestination() {
        System.out.println("testExtractUnlocCodesSuccessDestination");
        Map<String, Object> requestParameters = new HashMap<>();
        requestParameters.put(DESTINATION_PORT.getAttribute(), "myDestinationPort");
        Set<String> extractedUnlocCodes = RequestConfiguratorHelper.extractUnlocCodes(
                requestParameters, DESTINATION_PORT);
        Assert.assertEquals("Expected destination unloc code equal to myDestinationPort ",
                "myDestinationPort", extractedUnlocCodes.iterator().next());
    }

    /**
     * Test of setScacCode, of class RequestConfiguratorHelper.
     * success
     */
    @Test(expected = NullPointerException.class)
    public void testSetScacCodeNullAll() throws NullPointerException {
        System.out.println("testSetScacCodeNullAll");
        RequestConfiguratorHelper.setScacCode(null, null, null);
    }

    /**
     * Test of setScacCode, of class RequestConfiguratorHelper.
     * success
     */
    @Test
    public void testSetScacCodeSuccess() {
        System.out.println("testSetScacCodeSuccess");
        Map<String, Object> requestParameters = new HashMap<>();
        RequestConfiguratorHelper.setScacCode("scacParameter", "myScacCode", requestParameters);
        Assert.assertEquals("Expected scac code equal to myScacCode ", "myScacCode",
                requestParameters.get("scacParameter"));
    }

    /**
     * Test of buildHandledRequestParameters, of class RequestConfiguratorHelper.
     * null all
     */
    @Test(expected = NullPointerException.class)
    public void testBuildHandledRequestParametersNullAll() throws NullPointerException {
        System.out.println("testBuildHandledRequestParametersNullAll");
        RequestConfiguratorHelper.buildHandledRequestParameters(null, null, null);
    }

    /**
     * Test of buildHandledRequestParameters, of class RequestConfiguratorHelper.
     * success origin
     */
    @Test
    public void testBuildHandledRequestParametersSuccessOrigin() {
        System.out.println("testBuildHandledRequestParametersSuccessOrigin");
        Map<String, Object> requestParameters = new HashMap<>();
        Map<String, Object> clonedRequestParameters = RequestConfiguratorHelper.
                buildHandledRequestParameters(requestParameters, "myOrigin", null);
        Assert.assertEquals("Expected origin port equal to myOrigin ", "myOrigin",
                clonedRequestParameters.get(ORIGIN_PORT.getAttribute()));
    }

    /**
     * Test of buildHandledRequestParameters, of class RequestConfiguratorHelper.
     * success destination
     */
    @Test
    public void testBuildHandledRequestParametersSuccessDestination() {
        System.out.println("testBuildHandledRequestParametersSuccessDestination");
        Map<String, Object> requestParameters = new HashMap<>();
        Map<String, Object> clonedRequestParameters = RequestConfiguratorHelper.
                buildHandledRequestParameters(requestParameters, null, "myDestination");
        Assert.assertEquals("Expected myDestination port equal to myDestination ", "myDestination",
                clonedRequestParameters.get(DESTINATION_PORT.getAttribute()));
    }

    /**
     * Test of buildHandledRequestParameters, of class RequestConfiguratorHelper.
     * success all origin
     */
    @Test
    public void testBuildHandledRequestParametersSuccessAllOrigin() {
        System.out.println("testBuildHandledRequestParametersSuccessAllOrigin");
        Map<String, Object> requestParameters = new HashMap<>();
        Map<String, Object> clonedRequestParameters = RequestConfiguratorHelper.
                buildHandledRequestParameters(requestParameters, "myOrigin", "myDestination");
        Assert.assertEquals("Expected myOrigin port equal to myOrigin ", "myOrigin",
                clonedRequestParameters.get(ORIGIN_PORT.getAttribute()));
    }

    /**
     * Test of buildHandledRequestParameters, of class RequestConfiguratorHelper.
     * success all destination
     */
    @Test
    public void testBuildHandledRequestParametersSuccessAllDestination() {
        System.out.println("testBuildHandledRequestParametersSuccessAllDestination");
        Map<String, Object> requestParameters = new HashMap<>();
        Map<String, Object> clonedRequestParameters = RequestConfiguratorHelper.
                buildHandledRequestParameters(requestParameters, "myOrigin", "myDestination");
        Assert.assertEquals("Expected myDestination port equal to myDestination ", "myDestination",
                clonedRequestParameters.get(DESTINATION_PORT.getAttribute()));
    }
}
