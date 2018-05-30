package com.inttra.mercury.oceanschedules.request.spil;

import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import static com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria.DESTINATION_PORT;
import static com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria.ORIGIN_PORT;
import static com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria.SEARCH_DATE;
import static com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria.WEEKS_OUT;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import junit.framework.Assert;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class for the SpilScheduleRequestConfigurator
 *
 */
@RunWith(JMockit.class)
public class SpilScheduleRequestConfiguratorTest {

    private SpilScheduleRequestConfigurator spilScheduleRequestConfigurator;

    @Before
    public void setup() {
        spilScheduleRequestConfigurator = new SpilScheduleRequestConfigurator();
    }

    public SpilScheduleRequestConfiguratorTest() {
    }

    /**
     * Test of apply method, of class SpilScheduleRequestConfigurator.
     * test null all
     */
    @Test
    public void testApplyNullAll() {
        System.out.println("testApplyNullAll");
        ServiceDiscoveryConfig serviceDiscoveryConfig = null;
        Map<String, Object> requestQueryParameters = null;
        Set<ServiceDiscoveryConfig> result = spilScheduleRequestConfigurator.apply(serviceDiscoveryConfig, requestQueryParameters);
        Assert.assertEquals(0, result.size());
    }

    /**
     * Test of apply method, of class SpilScheduleRequestConfigurator.
     * test null requestQueryParameters
     */
    @Test
    public void testApplyNullRequestQueryParameters() {
        System.out.println("testApplyNullRequestQueryParameters");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        Map<String, Object> requestQueryParameters = null;
        Set<ServiceDiscoveryConfig> result = spilScheduleRequestConfigurator.apply(serviceDiscoveryConfig, requestQueryParameters);
        Assert.assertEquals(0, result.size());
    }

    /**
     * Test of apply method, of class SpilScheduleRequestConfigurator.
     * test null serviceDiscoveryConfig
     */
    @Test
    public void testApplyNullServiceDiscoveryConfig() {
        System.out.println("testApplyNullServiceDiscoveryConfig");
        ServiceDiscoveryConfig serviceDiscoveryConfig = null;
        Map<String, Object> requestQueryParameters = new HashMap<>();
        Set<ServiceDiscoveryConfig> result = spilScheduleRequestConfigurator.apply(serviceDiscoveryConfig, requestQueryParameters);
        Assert.assertEquals(0, result.size());
    }

    /**
     * Test of apply method, of class SpilScheduleRequestConfigurator.
     * test empty all
     */
    @Test
    public void testApplyEmptyAll() {
        System.out.println("testApplyEmptyAll");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        Map<String, Object> requestQueryParameters = new HashMap<>();
        Set<ServiceDiscoveryConfig> result = spilScheduleRequestConfigurator.apply(serviceDiscoveryConfig, requestQueryParameters);
        Assert.assertEquals(0, result.size());
    }

    /**
     * Test of apply method, of class SpilScheduleRequestConfigurator.
     * test single port pair
     */
    @Test
    public void testApplySinglePortPair() {
        System.out.println("testApplySinglePortPair");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        Map<String, Object> requestQueryParameters = new HashMap<>();
        requestQueryParameters.put(ORIGIN_PORT.getAttribute(), "usnyc");
        requestQueryParameters.put(DESTINATION_PORT.getAttribute(), "usfll");
        Set<ServiceDiscoveryConfig> result = spilScheduleRequestConfigurator.apply(serviceDiscoveryConfig, requestQueryParameters);
        Assert.assertEquals(1, result.size());
    }

    /**
     * Test of apply method, of class SpilScheduleRequestConfigurator.
     * test multiple origin ports
     */
    @Test
    public void testApplyMultipleOriginPorts() {
        System.out.println("testApplyMultipleOriginPorts");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        Map<String, Object> requestQueryParameters = new HashMap<>();
        requestQueryParameters.put(ORIGIN_PORT.getAttribute(), "usnyc,usabc");
        requestQueryParameters.put(DESTINATION_PORT.getAttribute(), "usfll");
        Set<ServiceDiscoveryConfig> result = spilScheduleRequestConfigurator.apply(serviceDiscoveryConfig, requestQueryParameters);
        Assert.assertEquals(2, result.size());
    }

    /**
     * Test of apply method, of class SpilScheduleRequestConfigurator.
     * test multiple destination ports
     */
    @Test
    public void testApplyMultipleDestinationPorts() {
        System.out.println("testApplyMultipleDestinationPorts");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        Map<String, Object> requestQueryParameters = new HashMap<>();
        requestQueryParameters.put(ORIGIN_PORT.getAttribute(), "usnyc");
        requestQueryParameters.put(DESTINATION_PORT.getAttribute(), "usfll,usabc");
        Set<ServiceDiscoveryConfig> result = spilScheduleRequestConfigurator.apply(serviceDiscoveryConfig, requestQueryParameters);
        Assert.assertEquals(2, result.size());
    }

    /**
     * Test of apply method, of class SpilScheduleRequestConfigurator.
     * test multiple origin and destination ports
     */
    @Test
    public void testApplyMultipleOriginDestinationPorts() {
        System.out.println("testApplyMultipleOriginAndDestinationPorts");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        Map<String, Object> requestQueryParameters = new HashMap<>();
        requestQueryParameters.put(ORIGIN_PORT.getAttribute(), "usnyc,usabc, usdef");
        requestQueryParameters.put(DESTINATION_PORT.getAttribute(), "usfll,usabc, usdef");
        Set<ServiceDiscoveryConfig> result = spilScheduleRequestConfigurator.apply(serviceDiscoveryConfig, requestQueryParameters);
        Assert.assertEquals(9, result.size());
    }

    /**
     * Test of apply method, of class SpilScheduleRequestConfigurator.
     * test origin without destination port
     */
    @Test
    public void testApplyOriginWithoutDestinationPort() {
        System.out.println("testApplyOriginWithoutDestinationPort");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        Map<String, Object> requestQueryParameters = new HashMap<>();
        requestQueryParameters.put(ORIGIN_PORT.getAttribute(), "usnyc");
        requestQueryParameters.put(DESTINATION_PORT.getAttribute(), "");
        Set<ServiceDiscoveryConfig> result = spilScheduleRequestConfigurator.apply(serviceDiscoveryConfig, requestQueryParameters);
        Assert.assertEquals(1, result.size());
    }

    /**
     * Test of apply method, of class SpilScheduleRequestConfigurator.
     * test destination without origin port
     */
    @Test
    public void testApplyDestinationWithoutOriginPort() {
        System.out.println("testApplyDestinationWithoutOriginPort");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        Map<String, Object> requestQueryParameters = new HashMap<>();
        requestQueryParameters.put(ORIGIN_PORT.getAttribute(), "");
        requestQueryParameters.put(DESTINATION_PORT.getAttribute(), "usfll");
        Set<ServiceDiscoveryConfig> result = spilScheduleRequestConfigurator.apply(serviceDiscoveryConfig, requestQueryParameters);
        Assert.assertEquals(1, result.size());
    }

    /**
     * Test of apply method, of class SpilScheduleRequestConfigurator.
     * test duplicate origin port
     */
    @Test
    public void testApplyDuplicateOriginPort() {
        System.out.println("testApplyDuplicateOriginPort");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        Map<String, Object> requestQueryParameters = new HashMap<>();
        requestQueryParameters.put(ORIGIN_PORT.getAttribute(), "usnyc,usnyc,usnyc");
        requestQueryParameters.put(DESTINATION_PORT.getAttribute(), "usfll");
        Set<ServiceDiscoveryConfig> result = spilScheduleRequestConfigurator.apply(serviceDiscoveryConfig, requestQueryParameters);
        Assert.assertEquals(1, result.size());
    }

    /**
     * Test of apply method, of class SpilScheduleRequestConfigurator.
     * test duplicate destination port
     */
    @Test
    public void testApplyDuplicateDestinationPort() {
        System.out.println("testApplyDuplicateDestinationPort");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        Map<String, Object> requestQueryParameters = new HashMap<>();
        requestQueryParameters.put(ORIGIN_PORT.getAttribute(), "usnyc");
        requestQueryParameters.put(DESTINATION_PORT.getAttribute(), "usfll,usfll,usfll");
        Set<ServiceDiscoveryConfig> result = spilScheduleRequestConfigurator.apply(serviceDiscoveryConfig, requestQueryParameters);
        Assert.assertEquals(1, result.size());
    }

    /**
     * Test of apply method, of class SpilScheduleRequestConfigurator.
     * test uppercase enforcement origin port
     */
    @Test
    public void testApplyUppercaseEnforcementOriginPort() {
        System.out.println("testApplyUppercaseEnforcementOriginPort");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        Map<String, Object> requestQueryParameters = new HashMap<>();
        requestQueryParameters.put(ORIGIN_PORT.getAttribute(), "usnyc");
        requestQueryParameters.put(DESTINATION_PORT.getAttribute(), "usfll");
        Set<ServiceDiscoveryConfig> result = spilScheduleRequestConfigurator.apply(serviceDiscoveryConfig, requestQueryParameters);
        SpilRequestBody spilRequestBody = (SpilRequestBody) result.iterator().next().getPayload();
        Assert.assertEquals("USNYC", spilRequestBody.getUnLoadPortId());
    }

    /**
     * Test of apply method, of class SpilScheduleRequestConfigurator.
     * test uppercase enforcement destination port
     */
    @Test
    public void testApplyUppercaseEnforcementDestinationPort() {
        System.out.println("testApplyUppercaseEnforcementDestinationPort");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        Map<String, Object> requestQueryParameters = new HashMap<>();
        requestQueryParameters.put(ORIGIN_PORT.getAttribute(), "usnyc");
        requestQueryParameters.put(DESTINATION_PORT.getAttribute(), "usfll");
        Set<ServiceDiscoveryConfig> result = spilScheduleRequestConfigurator.apply(serviceDiscoveryConfig, requestQueryParameters);
        SpilRequestBody spilRequestBody = (SpilRequestBody) result.iterator().next().getPayload();
        Assert.assertEquals("USFLL", spilRequestBody.getUnDiscPortId());
    }

    /**
     * Test of apply method, of class SpilScheduleRequestConfigurator.
     * test platform is inttra
     */
    @Test
    public void testApplyPlatformEqualsInttra() {
        System.out.println("testApplyPlatformEqualsInttra");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        Map<String, Object> requestQueryParameters = new HashMap<>();
        requestQueryParameters.put(ORIGIN_PORT.getAttribute(), "usnyc");
        requestQueryParameters.put(DESTINATION_PORT.getAttribute(), "usfll");
        Set<ServiceDiscoveryConfig> result = spilScheduleRequestConfigurator.apply(serviceDiscoveryConfig, requestQueryParameters);
        SpilRequestBody spilRequestBody = (SpilRequestBody) result.iterator().next().getPayload();
        Assert.assertEquals("inttra", spilRequestBody.getPlatform());
    }

    /**
     * Test of apply method, of class SpilScheduleRequestConfigurator.
     * test start date
     */
    @Test
    public void testApplyStartDate() {
        System.out.println("testApplyStartDate");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        Map<String, Object> requestQueryParameters = new HashMap<>();
        requestQueryParameters.put(SEARCH_DATE.getAttribute(), "2018-05-30");
        requestQueryParameters.put(ORIGIN_PORT.getAttribute(), "usnyc");
        requestQueryParameters.put(DESTINATION_PORT.getAttribute(), "usfll");
        Set<ServiceDiscoveryConfig> result = spilScheduleRequestConfigurator.apply(serviceDiscoveryConfig, requestQueryParameters);
        SpilRequestBody spilRequestBody = (SpilRequestBody) result.iterator().next().getPayload();
        Assert.assertEquals("20180530", spilRequestBody.getStartDate());
    }

    /**
     * Test of apply method, of class SpilScheduleRequestConfigurator.
     * test end date
     */
    @Test
    public void testApplyEndDate() {
        System.out.println("testApplyEndDate");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        Map<String, Object> requestQueryParameters = new HashMap<>();
        requestQueryParameters.put(SEARCH_DATE.getAttribute(), "2018-05-30");
        requestQueryParameters.put(WEEKS_OUT.getAttribute(), "2");
        requestQueryParameters.put(ORIGIN_PORT.getAttribute(), "usnyc");
        requestQueryParameters.put(DESTINATION_PORT.getAttribute(), "usfll");
        Set<ServiceDiscoveryConfig> result = spilScheduleRequestConfigurator.apply(serviceDiscoveryConfig, requestQueryParameters);
        SpilRequestBody spilRequestBody = (SpilRequestBody) result.iterator().next().getPayload();
        Assert.assertEquals("20180613", spilRequestBody.getEndDate());
    }

}
