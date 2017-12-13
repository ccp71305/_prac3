package com.inttra.mercury.oceanschedules.request;

import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import mockit.Deencapsulation;
import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class for HamburgSudScheduleRequestConfigurator
 */
@RunWith(JMockit.class)
public class HamburgSudScheduleRequestConfiguratorTest {

    private HamburgSudScheduleRequestConfiguratorMockUp hamburgSudScheduleRequestConfiguratorMockUp;
    private HamburgSudScheduleRequestConfigurator hamburgSudScheduleRequestConfigurator;

    public HamburgSudScheduleRequestConfiguratorTest() {
    }

    @Before
    public void setUp() {
        hamburgSudScheduleRequestConfigurator = new HamburgSudScheduleRequestConfigurator();
        hamburgSudScheduleRequestConfiguratorMockUp =
                new HamburgSudScheduleRequestConfiguratorMockUp();
    }

    /**
     * Test of apply method, of class HamburgSudScheduleRequestConfigurator.
     * null all
     */
    @Test
    public void testApplyNullAll() {
        System.out.println("testApplyNullAll");
        hamburgSudScheduleRequestConfiguratorMockUp.initializeApplySuccessMockUp();

        Set<ServiceDiscoveryConfig> result = hamburgSudScheduleRequestConfigurator.apply(null, null);
        Assert.assertEquals("Expected successful result from mock ", "USEWR", result.iterator().
                next().getQueryParams().get("from").toString());
    }

    /**
     * Test of apply method, of class HamburgSudScheduleRequestConfigurator.
     * success
     */
    @Test
    public void testApplySuccess() {
        System.out.println("testApplySuccess");
        hamburgSudScheduleRequestConfiguratorMockUp.initializeApplySuccessMockUp();
        ServiceDiscoveryConfig ServiceDiscoveryConfig = hamburgSudScheduleRequestConfiguratorMockUp.
                getInttraFallBackResource();
        Map<String, Object> requestedQueryParams = hamburgSudScheduleRequestConfiguratorMockUp.
                getAllRequiredRequestParameters();

        Set<ServiceDiscoveryConfig> result = hamburgSudScheduleRequestConfigurator.apply(
                ServiceDiscoveryConfig, requestedQueryParams);
        Assert.assertEquals("Expected successful result from mock ", "USEWR", result.iterator().
                next().getQueryParams().get("from").toString());
    }

    /**
     * Test of mapSearchDateParameter, of class HamburgSudScheduleRequestConfigurator.
     * success
     */
    @Test
    public void testMapSearchDateParameterSuccess() {
        System.out.println("testMapSearchDateParameterSuccess");
        Map<String, Object> requestedQueryParams = hamburgSudScheduleRequestConfiguratorMockUp.
                getAllRequiredRequestParameters();
        Map<String, Object> hamburgSudRequestParameters = new HashMap<>();

        Deencapsulation.invoke(hamburgSudScheduleRequestConfigurator, "mapSearchDateParameter",
                new Class<?>[]{Map.class, Map.class}, requestedQueryParams,
                hamburgSudRequestParameters);
        Assert.assertEquals(
                "Expected mapped date for hamburg sud searchDate query param of 2017-07-07T00:00:00Z ",
                "2017-07-07T00:00:00Z", hamburgSudRequestParameters.get("searchDate"));
    }

    /**
     * Test of mapSearchDateParameter, of class HamburgSudScheduleRequestConfigurator.
     * null request params
     */
    @Test
    public void testMapSearchDateParameterNullRequestParam() {
        System.out.println("testMapSearchDateParameterNullRequestParam");
        Map<String, Object> requestedQueryParams = null;
        Map<String, Object> hamburgSudRequestParameters = new HashMap<>();

        Deencapsulation.invoke(hamburgSudScheduleRequestConfigurator, "mapSearchDateParameter",
                new Class<?>[]{Map.class, Map.class}, requestedQueryParams,
                hamburgSudRequestParameters);
        Object searchDate = hamburgSudRequestParameters.get("searchDate");
        Assert.assertEquals("Expected searchDate not mapped ", null, searchDate);
    }

    /**
     * Test of mapSearchDateParameter, of class HamburgSudScheduleRequestConfigurator.
     * no search date param
     */
    @Test
    public void testMapSearchDateParameterNoSearchDateParam() {
        System.out.println("testMapSearchDateParameterSuccess");
        Map<String, Object> requestedQueryParams = hamburgSudScheduleRequestConfiguratorMockUp.
                getAllRequiredRequestParameters();
        requestedQueryParams.remove(ScheduleSearchRequiredCriteria.SEARCH_DATE.getAttribute());
        Map<String, Object> hamburgSudRequestParameters = new HashMap<>();

        Deencapsulation.invoke(hamburgSudScheduleRequestConfigurator, "mapSearchDateParameter",
                new Class<?>[]{Map.class, Map.class}, requestedQueryParams,
                hamburgSudRequestParameters);
        Object searchDate = hamburgSudRequestParameters.get("searchDate");
        Assert.assertEquals("Expected searchDate not mapped ", null, searchDate);
    }

    /**
     * Test of mapDateQualifierParameter, of class HamburgSudScheduleRequestConfigurator.
     * null request params
     */
    @Test
    public void testMapDateQualifierParameterNullRequestParam() {
        System.out.println("testMapDateQualifierParameterNullRequestParam");
        Map<String, Object> requestedQueryParams = null;
        Map<String, Object> hamburgSudRequestParameters = new HashMap<>();

        Deencapsulation.invoke(hamburgSudScheduleRequestConfigurator, "mapDateQualifierParameter",
                new Class<?>[]{Map.class, Map.class}, requestedQueryParams,
                hamburgSudRequestParameters);
        Object dateQualifier = hamburgSudRequestParameters.get("dateQualifier");
        Assert.assertEquals("Expected dateQualifier not mapped ", null, dateQualifier);
    }

    /**
     * Test of mapDateQualifierParameter, of class HamburgSudScheduleRequestConfigurator.
     * no search date type
     */
    @Test
    public void testMapDateQualifierParameterNoSearchDateTypeParam() {
        System.out.println("testMapDateQualifierParameterNoSearchDateTypeParam");
        Map<String, Object> requestedQueryParams = hamburgSudScheduleRequestConfiguratorMockUp.
                getAllRequiredRequestParameters();
        requestedQueryParams.remove(ScheduleSearchRequiredCriteria.SEARCH_DATE_TYPE.getAttribute());
        Map<String, Object> hamburgSudRequestParameters = new HashMap<>();

        Deencapsulation.invoke(hamburgSudScheduleRequestConfigurator, "mapDateQualifierParameter",
                new Class<?>[]{Map.class, Map.class}, requestedQueryParams,
                hamburgSudRequestParameters);
        Object dateQualifier = hamburgSudRequestParameters.get("dateQualifier");
        Assert.assertEquals("Expected dateQualifier not mapped ", null, dateQualifier);
    }

    /**
     * Test of mapEquipmentType, of class HamburgSudScheduleRequestConfigurator.
     * success
     */
    @Test
    public void testMapEquipmentTypeSuccess() {
        System.out.println("testMapEquipmentTypeSuccess");
        Map<String, Object> hamburgSudRequestParameters = new HashMap<>();

        Deencapsulation.invoke(hamburgSudScheduleRequestConfigurator, "mapEquipmentType",
                new Class<?>[]{Map.class}, hamburgSudRequestParameters);
        Assert.assertEquals("Expected equipmentType equal to GeneralPurpose ", "GeneralPurpose",
                hamburgSudRequestParameters.get("equipmentType"));
    }

    /**
     * Test of mapEquipmentType, of class HamburgSudScheduleRequestConfigurator.
     * null all
     */
    @Test(expected = NullPointerException.class)
    public void testMapEquipmentTypeNullAll() throws NullPointerException {
        System.out.println("testMapEquipmentTypeNullAll");
        Deencapsulation.invoke(hamburgSudScheduleRequestConfigurator, "mapEquipmentType",
                new Class<?>[]{Map.class}, (Object) null);
        Assert.fail("Expected NullPointerException");
    }

    /**
     * Test of mapCargoType, of class HamburgSudScheduleRequestConfigurator.
     * success
     */
    @Test
    public void testMapCargoTypeSuccess() {
        System.out.println("testMapCargoTypeSuccess");
        Map<String, Object> hamburgSudRequestParameters = new HashMap<>();

        Deencapsulation.invoke(hamburgSudScheduleRequestConfigurator, "mapCargoType",
                new Class<?>[]{Map.class}, hamburgSudRequestParameters);
        Assert.assertEquals("Expected cargoType equal to General ", "General",
                hamburgSudRequestParameters.get("cargoType"));
    }

    /**
     * Test of mapCargoType, of class HamburgSudScheduleRequestConfigurator.
     * null all
     */
    @Test(expected = NullPointerException.class)
    public void testMapCargoTypeNullAll() throws NullPointerException {
        System.out.println("testMapCargoTypeNullAll");
        Deencapsulation.invoke(hamburgSudScheduleRequestConfigurator, "mapCargoType",
                new Class<?>[]{Map.class}, (Object) null);
        Assert.fail("Expected NullPointerException");
    }

    /**
     * Test of setLimit, of class HamburgSudScheduleRequestConfigurator.
     * success
     */
    @Test
    public void testSetLimitSuccess() {
        System.out.println("testSetLimitSuccess");
        Map<String, Object> hamburgSudRequestParameters = new HashMap<>();

        Deencapsulation.invoke(hamburgSudScheduleRequestConfigurator, "setLimit",
                new Class<?>[]{Map.class}, hamburgSudRequestParameters);
        Assert.assertTrue("Expected limit equal to 20 ", "20".equals(hamburgSudRequestParameters.
                get("limit").toString()));
    }

    /**
     * Test of setLimit, of class HamburgSudScheduleRequestConfigurator.
     * null all
     */
    @Test(expected = NullPointerException.class)
    public void testSetLimitNullAll() throws NullPointerException {
        System.out.println("testSetLimitNullAll");
        Deencapsulation.invoke(hamburgSudScheduleRequestConfigurator, "setLimit",
                new Class<?>[]{Map.class}, (Object) null);
        Assert.fail("Expected NullPointerException");
    }

    /**
     * Test of setFromParameter, of class HamburgSudScheduleRequestConfigurator.
     * success
     */
    @Test
    public void testSetFromParameterSuccess() {
        System.out.println("testSetFromParameterSuccess");
        Map<String, Object> hamburgSudRequestParameters = new HashMap<>();

        Deencapsulation.invoke(hamburgSudScheduleRequestConfigurator, "setFromParameter",
                new Class<?>[]{String.class, Map.class}, "USEWR", hamburgSudRequestParameters);
        Assert.assertEquals("Expected from unloc equal to usewr ", "usewr",
                hamburgSudRequestParameters.get("from"));
    }

    /**
     * Test of setFromParameter, of class HamburgSudScheduleRequestConfigurator.
     * null all
     */
    @Test(expected = NullPointerException.class)
    public void testSetFromParameterNullAll() throws NullPointerException {
        System.out.println("testSetFromParameterNullAll");
        Deencapsulation.invoke(hamburgSudScheduleRequestConfigurator, "setFromParameter",
                new Class<?>[]{String.class, Map.class}, (Object) null, (Object) null);
        Assert.fail("Expected NullPointerException");
    }

    /**
     * Test of setFromParameter, of class HamburgSudScheduleRequestConfigurator.
     * null hamburg sud query params
     */
    @Test(expected = NullPointerException.class)
    public void testSetFromParameterNullHamburgSudQueryParams() throws NullPointerException {
        System.out.println("testSetFromParameterNullHamburgSudQueryParams");
        Deencapsulation.invoke(hamburgSudScheduleRequestConfigurator, "setFromParameter",
                new Class<?>[]{String.class, Map.class}, "USEWR", (Object) null);
        Assert.fail("Expected NullPointerException");
    }

    /**
     * Test of setToParameter, of class HamburgSudScheduleRequestConfigurator.
     * success
     */
    @Test
    public void testSetToParameterSuccess() {
        System.out.println("testSetToParameterSuccess");
        Map<String, Object> hamburgSudRequestParameters = new HashMap<>();

        Deencapsulation.invoke(hamburgSudScheduleRequestConfigurator, "setToParameter",
                new Class<?>[]{String.class, Map.class}, "INNSA", hamburgSudRequestParameters);
        Assert.assertEquals("Expected from unloc equal to innsa ", "innsa",
                hamburgSudRequestParameters.get("to"));
    }

    /**
     * Test of setToParameter, of class HamburgSudScheduleRequestConfigurator.
     * null all
     */
    @Test(expected = NullPointerException.class)
    public void testSetToParameterNullAll() throws NullPointerException {
        System.out.println("testSetToParameterNullAll");
        Deencapsulation.invoke(hamburgSudScheduleRequestConfigurator, "setToParameter",
                new Class<?>[]{String.class, Map.class}, (Object) null, (Object) null);
        Assert.fail("Expected NullPointerException");
    }

    /**
     * Test of setToParameter, of class HamburgSudScheduleRequestConfigurator.
     * null hamburg sud query params
     */
    @Test(expected = NullPointerException.class)
    public void testSetToParameterNullHamburgSudQueryParams() throws NullPointerException {
        System.out.println("testSetToParameterNullHamburgSudQueryParams");
        Deencapsulation.invoke(hamburgSudScheduleRequestConfigurator, "setToParameter",
                new Class<?>[]{String.class, Map.class}, "INNSA", (Object) null);
        Assert.fail("Expected NullPointerException");
    }
}
