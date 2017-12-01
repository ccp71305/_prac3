package com.inttra.mercury.oceanschedules.request;

import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.rto.SearchDateType;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import mockit.Deencapsulation;
import mockit.integration.junit4.JMockit;
import static org.hamcrest.CoreMatchers.is;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class for WeccLinesScheduleRequestConfigurator
 */
@RunWith(JMockit.class)
public class WeccLinesScheduleRequestConfiguratorTest {

    private WeccLinesScheduleRequestConfiguratorMockUp weccLinesScheduleRequestConfiguratorMockUp;
    private WeccLinesScheduleRequestConfigurator weccLinesScheduleRequestConfigurator;

    public WeccLinesScheduleRequestConfiguratorTest() {
    }

    @Before
    public void setUp() {
        weccLinesScheduleRequestConfigurator = new WeccLinesScheduleRequestConfigurator();
        weccLinesScheduleRequestConfiguratorMockUp =
                new WeccLinesScheduleRequestConfiguratorMockUp();
    }

    /**
     * Test of apply method, of class WeccLinesScheduleRequestConfigurator.
     * null all
     */
    @Test
    public void testApplyNullAll() {
        System.out.println("testApplyNullAll");
        weccLinesScheduleRequestConfiguratorMockUp.initializeApplySuccessMockUp();

        Set<ServiceDiscoveryConfig> result = weccLinesScheduleRequestConfigurator.apply(null, null);
        Assert.assertEquals("Expected successful result from mock ", "USEWR", result.iterator().
                next().getQueryParams().get("originPort").toString());
    }

    /**
     * Test of apply method, of class WeccLinesScheduleRequestConfigurator.
     * success
     */
    @Test
    public void testApplySuccess() {
        System.out.println("testApplySuccess");
        weccLinesScheduleRequestConfiguratorMockUp.initializeApplySuccessMockUp();
        ServiceDiscoveryConfig ServiceDiscoveryConfig = weccLinesScheduleRequestConfiguratorMockUp.
                getInttraFallBackResource();
        Map<String, Object> requestedQueryParams = weccLinesScheduleRequestConfiguratorMockUp.
                getAllRequiredRequestParameters();

        Set<ServiceDiscoveryConfig> result = weccLinesScheduleRequestConfigurator.apply(
                ServiceDiscoveryConfig, requestedQueryParams);
        Assert.assertEquals("Expected successful result from mock ", "USEWR", result.iterator().
                next().getQueryParams().get("originPort").toString());
    }

    /**
     * Test of extractOriginUnlocCodes, of class WeccLinesScheduleRequestConfigurator.
     * null all
     */
    @Test
    public void testExtractOriginUnlocCodesNullAll() {
        System.out.println("testExtractOriginUnlocCodesNullAll");
        weccLinesScheduleRequestConfiguratorMockUp.initializeExtractUnlocCodesSuccessMockUp();

        Set<String> result = Deencapsulation.invoke(weccLinesScheduleRequestConfigurator,
                "extractOriginUnlocCodes",
                new Class<?>[]{Map.class}, (Object) null);
        Assert.assertEquals("Expected USEWR returned as resolved unloc code", "USEWR", result.
                iterator().next());
    }

    /**
     * Test of extractOriginUnlocCodes, of class WeccLinesScheduleRequestConfigurator.
     * success
     */
    @Test
    public void testExtractOriginUnlocCodesSuccess() {
        System.out.println("testExtractOriginUnlocCodesSuccess");
        weccLinesScheduleRequestConfiguratorMockUp.initializeExtractUnlocCodesSuccessMockUp();
        Map<String, Object> requestedQueryParams = weccLinesScheduleRequestConfiguratorMockUp.
                getAllRequiredRequestParameters();

        Set<String> result = Deencapsulation.invoke(weccLinesScheduleRequestConfigurator,
                "extractOriginUnlocCodes",
                new Class<?>[]{Map.class}, requestedQueryParams);
        Assert.assertEquals("Expected USEWR returned as resolved unloc code", "USEWR", result.
                iterator().next());
    }

    /**
     * Test of extractDestinationUnlocCodes, of class WeccLinesScheduleRequestConfigurator.
     * null all
     */
    @Test
    public void testExtractDestinationUnlocCodesNullAll() {
        System.out.println("testExtractDestinationUnlocCodesNullAll");
        weccLinesScheduleRequestConfiguratorMockUp.initializeExtractUnlocCodesSuccessMockUp();

        Set<String> result = Deencapsulation.invoke(weccLinesScheduleRequestConfigurator,
                "extractDestinationUnlocCodes",
                new Class<?>[]{Map.class}, (Object) null);
        Assert.assertEquals("Expected destination unloc to be USEWR ", "USEWR", result.iterator().
                next().toString());
    }

    /**
     * Test of extractDestinationUnlocCodes, of class WeccLinesScheduleRequestConfigurator.
     * success
     */
    @Test
    public void testExtractDestinationUnlocCodesSuccess() {
        System.out.println("testExtractDestinationUnlocCodesSuccess");
        weccLinesScheduleRequestConfiguratorMockUp.initializeExtractUnlocCodesSuccessMockUp();
        Map<String, Object> requestedQueryParams = weccLinesScheduleRequestConfiguratorMockUp.
                getAllRequiredRequestParameters();

        Set<String> result = Deencapsulation.invoke(weccLinesScheduleRequestConfigurator,
                "extractDestinationUnlocCodes",
                new Class<?>[]{Map.class}, requestedQueryParams);
        Assert.assertEquals("Expected INNSA returned as resolved unloc code", "USEWR", result.
                iterator().next());
    }

    /**
     * Test of extractUnlocCodes, of class WeccLinesScheduleRequestConfigurator.
     * null all
     */
    @Test
    public void testExtractUnlocCodesNullAll() {
        System.out.println("testExtractUnlocCodesNullAll");
        Set<String> result = Deencapsulation.invoke(weccLinesScheduleRequestConfigurator,
                "extractUnlocCodes",
                new Class<?>[]{Map.class, ScheduleSearchRequiredCriteria.class}, (Object) null,
                (Object) null);
        Assert.assertEquals("Expected empty list returned ", 0, result.size());
    }

    /**
     * Test of extractUnlocCodes, of class WeccLinesScheduleRequestConfigurator.
     * success origin port
     */
    @Test
    public void testExtractUnlocCodesSuccessOriginPort() {
        System.out.println("testExtractUnlocCodesSuccess");
        Map<String, Object> requestedQueryParams = weccLinesScheduleRequestConfiguratorMockUp.
                getAllRequiredRequestParameters();
        requestedQueryParams.put(ScheduleSearchRequiredCriteria.ORIGIN_PORT.getAttribute(), "USEWR");

        Set<String> result = Deencapsulation.invoke(weccLinesScheduleRequestConfigurator,
                "extractUnlocCodes",
                new Class<?>[]{Map.class, ScheduleSearchRequiredCriteria.class},
                requestedQueryParams, ScheduleSearchRequiredCriteria.ORIGIN_PORT);
        Assert.assertEquals("Expected single scac USEWR returned ", "USEWR", result.iterator().
                next());
    }

    /**
     * Test of extractUnlocCodes, of class WeccLinesScheduleRequestConfigurator.
     * success multiple origin ports
     */
    @Test
    public void testExtractUnlocCodesSuccessMultipleOriginPorts() {
        System.out.println("testExtractUnlocCodesSuccessMultipleOriginPorts");
        Map<String, Object> requestedQueryParams = weccLinesScheduleRequestConfiguratorMockUp.
                getAllRequiredRequestParameters();
        requestedQueryParams.put(ScheduleSearchRequiredCriteria.ORIGIN_PORT.getAttribute(),
                "USEWR,USUYU");

        Set<String> expected = new HashSet<>();
        expected.add("USEWR");
        expected.add("USUYU");

        Set<String> result = Deencapsulation.invoke(weccLinesScheduleRequestConfigurator,
                "extractUnlocCodes",
                new Class<?>[]{Map.class, ScheduleSearchRequiredCriteria.class},
                requestedQueryParams, ScheduleSearchRequiredCriteria.ORIGIN_PORT);
        Assert.assertThat("Expected multiple scacs USEWR and USUYU returned ", expected, is(result));
    }

    /**
     * Test of extractUnlocCodes, of class WeccLinesScheduleRequestConfigurator.
     * success destination port
     */
    @Test
    public void testExtractUnlocCodesSuccessDestinationPort() {
        System.out.println("testExtractUnlocCodesSuccessDestinationPort");
        Map<String, Object> requestedQueryParams = weccLinesScheduleRequestConfiguratorMockUp.
                getAllRequiredRequestParameters();
        requestedQueryParams.put(ScheduleSearchRequiredCriteria.DESTINATION_PORT.getAttribute(),
                "INNSA");

        Set<String> result = Deencapsulation.invoke(weccLinesScheduleRequestConfigurator,
                "extractUnlocCodes",
                new Class<?>[]{Map.class, ScheduleSearchRequiredCriteria.class},
                requestedQueryParams, ScheduleSearchRequiredCriteria.DESTINATION_PORT);
        Assert.assertEquals("Expected single scac INNSA returned ", "INNSA", result.iterator().
                next());
    }

    /**
     * Test of extractUnlocCodes, of class WeccLinesScheduleRequestConfigurator.
     * success multiple destination ports
     */
    @Test
    public void testExtractUnlocCodesSuccessMultipleDestinationPorts() {
        System.out.println("testExtractUnlocCodesSuccessMultipleDestinationPorts");
        Map<String, Object> requestedQueryParams = weccLinesScheduleRequestConfiguratorMockUp.
                getAllRequiredRequestParameters();
        requestedQueryParams.put(ScheduleSearchRequiredCriteria.DESTINATION_PORT.getAttribute(),
                "INNSA,INNMB");

        Set<String> expected = new HashSet<>();
        expected.add("INNSA");
        expected.add("INNMB");

        Set<String> result = Deencapsulation.invoke(weccLinesScheduleRequestConfigurator,
                "extractUnlocCodes",
                new Class<?>[]{Map.class, ScheduleSearchRequiredCriteria.class},
                requestedQueryParams, ScheduleSearchRequiredCriteria.DESTINATION_PORT);
        Assert.assertThat("Expected multiple scacs INNSA and INNMB returned ", expected, is(result));
    }

    /**
     * Test of mapSearchDateParameter, of class WeccLinesScheduleRequestConfigurator.
     * success
     */
    @Test
    public void testMapSearchDateParameterSuccess() {
        System.out.println("testMapSearchDateParameterSuccess");
        Map<String, Object> requestedQueryParams = weccLinesScheduleRequestConfiguratorMockUp.
                getAllRequiredRequestParameters();
        Map<String, Object> weccLinesRequestParameters = new HashMap<>();

        Deencapsulation.invoke(weccLinesScheduleRequestConfigurator, "mapSearchDateParameter",
                new Class<?>[]{Map.class, Map.class}, requestedQueryParams,
                weccLinesRequestParameters);
        Assert.assertEquals(
                "Expected mapped date for wecc lines searchDate query param of 2017-07-07 ",
                "2017-07-07", weccLinesRequestParameters.get("searchDate"));
    }

    /**
     * Test of mapSearchDateParameter, of class WeccLinesScheduleRequestConfigurator.
     * null request params
     */
    @Test
    public void testMapSearchDateParameterNullRequestParam() {
        System.out.println("testMapSearchDateParameterNullRequestParam");
        Map<String, Object> requestedQueryParams = null;
        Map<String, Object> weccLinesRequestParameters = new HashMap<>();

        Deencapsulation.invoke(weccLinesScheduleRequestConfigurator, "mapSearchDateParameter",
                new Class<?>[]{Map.class, Map.class}, requestedQueryParams,
                weccLinesRequestParameters);
        Object searchDate = weccLinesRequestParameters.get("searchDate");
        Assert.assertEquals("Expected searchDate not mapped ", null, searchDate);
    }

    /**
     * Test of mapSearchDateParameter, of class WeccLinesScheduleRequestConfigurator.
     * no search date param
     */
    @Test
    public void testMapSearchDateParameterNoSearchDateParam() {
        System.out.println("testMapSearchDateParameterSuccess");
        Map<String, Object> requestedQueryParams = weccLinesScheduleRequestConfiguratorMockUp.
                getAllRequiredRequestParameters();
        requestedQueryParams.remove(ScheduleSearchRequiredCriteria.SEARCH_DATE.getAttribute());
        Map<String, Object> weccLinesRequestParameters = new HashMap<>();

        Deencapsulation.invoke(weccLinesScheduleRequestConfigurator, "mapSearchDateParameter",
                new Class<?>[]{Map.class, Map.class}, requestedQueryParams,
                weccLinesRequestParameters);
        Object searchDate = weccLinesRequestParameters.get("searchDate");
        Assert.assertEquals("Expected searchDate not mapped ", null, searchDate);
    }

    /**
     * Test of mapSearchDateTypeParameter, of class WeccLinesScheduleRequestConfigurator.
     * success byArrival
     */
    @Test
    public void testMapSearchDateTypeParameterSuccessByArrival() {
        System.out.println("testMapSearchDateTypeParameterSuccessByArrival");
        Map<String, Object> requestedQueryParams = weccLinesScheduleRequestConfiguratorMockUp.
                getAllRequiredRequestParameters();
        requestedQueryParams.put(ScheduleSearchRequiredCriteria.SEARCH_DATE_TYPE.getAttribute(),
                SearchDateType.ByArrivalDate);
        Map<String, Object> weccLinesRequestParameters = new HashMap<>();

        Deencapsulation.invoke(weccLinesScheduleRequestConfigurator, "mapSearchDateTypeParameter",
                new Class<?>[]{Map.class, Map.class}, requestedQueryParams,
                weccLinesRequestParameters);
        Assert.assertEquals("Expected mapped searchDateType of ByArrivalDate ", "ByArrivalDate",
                weccLinesRequestParameters.get("searchDateType").toString());
    }

    /**
     * Test of mapSearchDateTypeParameter, of class WeccLinesScheduleRequestConfigurator.
     * success byDeparture
     */
    @Test
    public void testMapSearchDateTypeParameterSuccessByDeparture() {
        System.out.println("testMapDateQualifierParameterSuccessByDeparture");
        Map<String, Object> requestedQueryParams = weccLinesScheduleRequestConfiguratorMockUp.
                getAllRequiredRequestParameters();
        requestedQueryParams.put(ScheduleSearchRequiredCriteria.SEARCH_DATE_TYPE.getAttribute(),
                SearchDateType.ByDepartureDate);
        Map<String, Object> weccLinesRequestParameters = new HashMap<>();

        Deencapsulation.invoke(weccLinesScheduleRequestConfigurator, "mapSearchDateTypeParameter",
                new Class<?>[]{Map.class, Map.class}, requestedQueryParams,
                weccLinesRequestParameters);
        Assert.assertEquals("Expected mapped searchDateType of ByDepartureDate ",
                "ByDepartureDate", weccLinesRequestParameters.get("searchDateType").toString());
    }

    /**
     * Test of mapSearchDateTypeParameter, of class WeccLinesScheduleRequestConfigurator.
     * null request params
     */
    @Test
    public void testMapSearchDateTypeParameterNullRequestParam() {
        System.out.println("testMapDateQualifierParameterNullRequestParam");
        Map<String, Object> requestedQueryParams = null;
        Map<String, Object> weccLinesRequestParameters = new HashMap<>();

        Deencapsulation.invoke(weccLinesScheduleRequestConfigurator, "mapSearchDateTypeParameter",
                new Class<?>[]{Map.class, Map.class}, requestedQueryParams,
                weccLinesRequestParameters);
        Object searchDateType = weccLinesRequestParameters.get("searchDateType");
        Assert.assertEquals("Expected searchDateType not mapped ", null, searchDateType);
    }

    /**
     * Test of mapSearchDateTypeParameter, of class WeccLinesScheduleRequestConfigurator.
     * no search date type
     */
    @Test
    public void testMapSearchDateTypeParameterNoSearchDateTypeParam() {
        System.out.println("testMapSearchDateTypeParameterNoSearchDateTypeParam");
        Map<String, Object> requestedQueryParams = weccLinesScheduleRequestConfiguratorMockUp.
                getAllRequiredRequestParameters();
        requestedQueryParams.remove(ScheduleSearchRequiredCriteria.SEARCH_DATE_TYPE.getAttribute());
        Map<String, Object> weccLinesRequestParameters = new HashMap<>();

        Deencapsulation.invoke(weccLinesScheduleRequestConfigurator, "mapSearchDateTypeParameter",
                new Class<?>[]{Map.class, Map.class}, requestedQueryParams,
                weccLinesRequestParameters);
        Object searchDateType = weccLinesRequestParameters.get("searchDateType");
        Assert.assertEquals("Expected searchDateType not mapped ", null, searchDateType);
    }

    /**
     * Test of setScacCode, of class WeccLinesScheduleRequestConfigurator.
     * success
     */
    @Test
    public void testSetScacCodeSuccess() {
        System.out.println("testSetScacCodeSuccess");
        Map<String, Object> weccLinesRequestParameters = new HashMap<>();

        Deencapsulation.invoke(weccLinesScheduleRequestConfigurator, "setScacCode",
                new Class<?>[]{String.class, Map.class}, "sudu", weccLinesRequestParameters);
        Assert.assertEquals("Expected scac code equal to sudu ", "sudu", weccLinesRequestParameters.
                get("scac"));
    }

    /**
     * Test of setScacCode, of class WeccLinesScheduleRequestConfigurator.
     * null all
     */
    @Test(expected = NullPointerException.class)
    public void testSetScacCodeNullAll() throws NullPointerException {
        System.out.println("testSetScacCodeNullAll");
        Deencapsulation.invoke(weccLinesScheduleRequestConfigurator, "setScacCode",
                new Class<?>[]{String.class, Map.class}, (Object) null, (Object) null);
        Assert.fail("Expected NullPointerException");
    }

    /**
     * Test of setScacCode, of class WeccLinesScheduleRequestConfigurator.
     * null hamburg sud query params
     */
    @Test(expected = NullPointerException.class)
    public void testSetScacCodeNullWeccLinesQueryParams() throws NullPointerException {
        System.out.println("testSetScacCodeNullWeccLinesQueryParams");
        Deencapsulation.invoke(weccLinesScheduleRequestConfigurator, "setScacCode",
                new Class<?>[]{String.class, Map.class}, "sudu", (Object) null);
        Assert.fail("Expected NullPointerException");
    }

    /**
     * Test of setOriginPortParameter, of class WeccLinesScheduleRequestConfigurator.
     * success
     */
    @Test
    public void testSetFromParameterSuccess() {
        System.out.println("testSetFromParameterSuccess");
        Map<String, Object> weccLinesRequestParameters = new HashMap<>();

        Deencapsulation.invoke(weccLinesScheduleRequestConfigurator, "setOriginPortParameter",
                new Class<?>[]{String.class, Map.class}, "USEWR", weccLinesRequestParameters);
        Assert.assertEquals("Expected from unloc equal to usewr ", "usewr",
                weccLinesRequestParameters.get("originPort"));
    }

    /**
     * Test of setOriginPortParameter, of class WeccLinesScheduleRequestConfigurator.
     * null all
     */
    @Test(expected = NullPointerException.class)
    public void testSetFromParameterNullAll() throws NullPointerException {
        System.out.println("testSetFromParameterNullAll");
        Deencapsulation.invoke(weccLinesScheduleRequestConfigurator, "setOriginPortParameter",
                new Class<?>[]{String.class, Map.class}, (Object) null, (Object) null);
        Assert.fail("Expected NullPointerException");
    }

    /**
     * Test of setOriginPortParameter, of class WeccLinesScheduleRequestConfigurator.
     * null hamburg sud query params
     */
    @Test(expected = NullPointerException.class)
    public void testSetFromParameterNullWeccLinesQueryParams() throws NullPointerException {
        System.out.println("testSetFromParameterNullWeccLinesQueryParams");
        Deencapsulation.invoke(weccLinesScheduleRequestConfigurator, "setOriginPortParameter",
                new Class<?>[]{String.class, Map.class}, "USEWR", (Object) null);
        Assert.fail("Expected NullPointerException");
    }

    /**
     * Test of setToParameter, of class WeccLinesScheduleRequestConfigurator.
     * success
     */
    @Test
    public void testSetToParameterSuccess() {
        System.out.println("testSetToParameterSuccess");
        Map<String, Object> weccLinesRequestParameters = new HashMap<>();

        Deencapsulation.invoke(weccLinesScheduleRequestConfigurator, "setDestinationPortParameter",
                new Class<?>[]{String.class, Map.class}, "INNSA", weccLinesRequestParameters);
        Assert.assertEquals("Expected from unloc equal to innsa ", "innsa",
                weccLinesRequestParameters.get("destinationPort"));
    }

    /**
     * Test of setToParameter, of class WeccLinesScheduleRequestConfigurator.
     * null all
     */
    @Test(expected = NullPointerException.class)
    public void testSetToParameterNullAll() throws NullPointerException {
        System.out.println("testSetToParameterNullAll");
        Deencapsulation.invoke(weccLinesScheduleRequestConfigurator, "setDestinationPortParameter",
                new Class<?>[]{String.class, Map.class}, (Object) null, (Object) null);
        Assert.fail("Expected NullPointerException");
    }

    /**
     * Test of setToParameter, of class WeccLinesScheduleRequestConfigurator.
     * null hamburg sud query params
     */
    @Test(expected = NullPointerException.class)
    public void testSetToParameterNullWeccLinesQueryParams() throws NullPointerException {
        System.out.println("testSetToParameterNullWeccLinesQueryParams");
        Deencapsulation.invoke(weccLinesScheduleRequestConfigurator, "setDestinationPortParameter",
                new Class<?>[]{String.class, Map.class}, "INNSA", (Object) null);
        Assert.fail("Expected NullPointerException");
    }
}
