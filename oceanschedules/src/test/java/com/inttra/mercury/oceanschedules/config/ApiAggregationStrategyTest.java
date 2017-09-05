package com.inttra.mercury.oceanschedules.config;

import com.google.common.collect.ImmutableMap;
import com.inttra.mercury.oceanschedules.client.GeographyClient;
import com.inttra.mercury.oceanschedules.enrichment.ElasticSearchScheduleEnrichmentFunction;
import com.inttra.mercury.oceanschedules.enrichment.EnrichmentFunction;
import com.inttra.mercury.oceanschedules.enrichment.HamburgSudScheduleEnrichmentFunction;
import com.inttra.mercury.oceanschedules.request.ApiRequestConfiguratorFunction;
import com.inttra.mercury.oceanschedules.request.ElasticSearchScheduleRequestConfigurator;
import com.inttra.mercury.oceanschedules.request.HamburgSudScheduleRequestConfigurator;
import com.inttra.mercury.oceanschedules.service.CutoffOffsetService;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.translator.ElasticSearchScheduleTranslatorFunction;
import com.inttra.mercury.oceanschedules.translator.HamburgSudScheduleTranslatorFunction;
import com.inttra.mercury.oceanschedules.translator.ScheduleTranslatorFunction;
import com.inttra.mercury.oceanschedules.util.ResourceOwner;
import com.inttra.mercury.oceanschedules.util.SpecialCharacter;
import mockit.Mocked;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class for ApiAggregationStrategy
 */
public class ApiAggregationStrategyTest {

    private final String functionMapKeySchedulePart = SpecialCharacter.UNDERSCORE.getCharacter() +
            ServiceLocator.SCHEDULE;
    private ApiAggregationStrategy apiAggregationStrategy;

    @Mocked
    private GeographyClient geographyClient;

    @Mocked
    private CutoffOffsetService cutoffOffsetService;

    public ApiAggregationStrategyTest() {
    }

    @Before
    public void setUp() {
        apiAggregationStrategy = new ApiAggregationStrategy(geographyClient, cutoffOffsetService);
    }

    /**
     * Test of buildScheduleFunctionMapKey method, of class ApiAggregationStrategy. success inttra
     * owner
     */
    @Test
    public void testBuildScheduleFunctionMapKeyInttraOwner() {
        System.out.println("testBuildScheduleFunctionMapKeyInttraOwner");
        String owner = ResourceOwner.INTTRA.getOwner();
        String expected = owner + functionMapKeySchedulePart;
        String result = ApiAggregationStrategy.buildScheduleFunctionMapKey(owner);
        Assert.assertEquals(expected, result);
    }

    /**
     * Test of buildScheduleFunctionMapKey method, of class ApiAggregationStrategy. success
     * hamburgSud owner
     */
    @Test
    public void testBuildScheduleFunctionMapKeyHamburgSudOwner() {
        System.out.println("testBuildScheduleFunctionMapKeyHamburgSudOwner");
        String owner = ResourceOwner.HAMBURG_SUD.getOwner();
        String expected = owner + functionMapKeySchedulePart;
        String result = ApiAggregationStrategy.buildScheduleFunctionMapKey(owner);
        Assert.assertEquals(expected, result);
    }

    /**
     * Test of buildScheduleFunctionMapKey method, of class ApiAggregationStrategy. success alianca
     * owner
     */
    @Test
    public void testBuildScheduleFunctionMapKeyAliancaOwner() {
        System.out.println("testBuildScheduleFunctionMapKeyAliancaOwner");
        String owner = ResourceOwner.ALIANCA.getOwner();
        String expected = owner + functionMapKeySchedulePart;
        String result = ApiAggregationStrategy.buildScheduleFunctionMapKey(owner);
        Assert.assertEquals(expected, result);
    }

    /**
     * Test of buildScheduleFunctionMapKey method, of class ApiAggregationStrategy. success CCNI
     * owner
     */
    @Test
    public void testBuildScheduleFunctionMapKeyCCNIOwner() {
        System.out.println("testBuildScheduleFunctionMapKeyCCNIOwner");
        String owner = ResourceOwner.CCNI.getOwner();
        String expected = owner + functionMapKeySchedulePart;
        String result = ApiAggregationStrategy.buildScheduleFunctionMapKey(owner);
        Assert.assertEquals(expected, result);
    }

    /**
     * Test of getApiConfigurationFunctionMap method, of class ApiAggregationStrategy. success size
     */
    @Test
    public void testGetApiConfigurationFunctionMapSize() {
        System.out.println("getApiConfigurationFunctionMapSize");
        ImmutableMap<String, ApiRequestConfiguratorFunction> result = apiAggregationStrategy.
                getApiConfigurationFunctionMap();
        Assert.assertEquals("Size = 5 ", 5, result.size());
    }

    /**
     * Test of getApiConfigurationFunctionMap method, of class ApiAggregationStrategy. success get
     * inttra by key
     */
    @Test
    public void testGetApiConfigurationFunctionMapGetInttraByKey() {
        System.out.println("testGetApiConfigurationFunctionMapGetInttraByKey");
        ImmutableMap<String, ApiRequestConfiguratorFunction> apiConfigurationFunctionMap =
                apiAggregationStrategy.getApiConfigurationFunctionMap();
        String buildInttraFunctionMapKey = ApiAggregationStrategy.buildScheduleFunctionMapKey(
                ResourceOwner.INTTRA.getOwner());
        ApiRequestConfiguratorFunction apiRequestConfigurator = apiConfigurationFunctionMap.get(
                buildInttraFunctionMapKey);
        Assert.assertTrue("ApiRequestConfigurator implementation is of type ",
                apiRequestConfigurator instanceof ElasticSearchScheduleRequestConfigurator);
    }

    /**
     * Test of getApiConfigurationFunctionMap method, of class ApiAggregationStrategy. success get
     * hamburg sud by key
     */
    @Test
    public void testGetApiConfigurationFunctionMapGetHamburgSudByKey() {
        System.out.println("testGetApiConfigurationFunctionMapGetHamburgSudByKey");
        ImmutableMap<String, ApiRequestConfiguratorFunction> apiConfigurationFunctionMap =
                apiAggregationStrategy.getApiConfigurationFunctionMap();
        String buildInttraFunctionMapKey = ApiAggregationStrategy.buildScheduleFunctionMapKey(
                ResourceOwner.HAMBURG_SUD.getOwner());
        ApiRequestConfiguratorFunction apiRequestConfigurator = apiConfigurationFunctionMap.get(
                buildInttraFunctionMapKey);
        Assert.assertTrue("ApiRequestConfigurator implementation is of type ",
                apiRequestConfigurator instanceof HamburgSudScheduleRequestConfigurator);
    }

    /**
     * Test of getApiConfigurationFunctionMap method, of class ApiAggregationStrategy. success get
     * alianca by key
     */
    @Test
    public void testGetApiConfigurationFunctionMapGetAliancaByKey() {
        System.out.println("testGetApiConfigurationFunctionMapGetAliancaByKey");
        ImmutableMap<String, ApiRequestConfiguratorFunction> apiConfigurationFunctionMap =
                apiAggregationStrategy.getApiConfigurationFunctionMap();
        String buildInttraFunctionMapKey = ApiAggregationStrategy.buildScheduleFunctionMapKey(
                ResourceOwner.ALIANCA.getOwner());
        ApiRequestConfiguratorFunction apiRequestConfigurator = apiConfigurationFunctionMap.get(
                buildInttraFunctionMapKey);
        Assert.assertTrue("ApiRequestConfigurator implementation is of type ",
                apiRequestConfigurator instanceof HamburgSudScheduleRequestConfigurator);
    }

    /**
     * Test of getApiConfigurationFunctionMap method, of class ApiAggregationStrategy. success get
     * CCNI by key
     */
    @Test
    public void testGetApiConfigurationFunctionMapGetCCNIByKey() {
        System.out.println("testGetApiConfigurationFunctionMapGetCCNIByKey");
        ImmutableMap<String, ApiRequestConfiguratorFunction> apiConfigurationFunctionMap =
                apiAggregationStrategy.getApiConfigurationFunctionMap();
        String buildInttraFunctionMapKey = ApiAggregationStrategy.buildScheduleFunctionMapKey(
                ResourceOwner.CCNI.getOwner());
        ApiRequestConfiguratorFunction apiRequestConfigurator = apiConfigurationFunctionMap.get(
                buildInttraFunctionMapKey);
        Assert.assertTrue("ApiRequestConfigurator implementation is of type ",
                apiRequestConfigurator instanceof HamburgSudScheduleRequestConfigurator);
    }

    /**
     * Test of getTranslatorFunctionMap method, of class ApiAggregationStrategy. success get inttra
     * by key
     */
    @Test
    public void testGetTranslatorFunctionMapGetInttraByKey() {
        System.out.println("testGetTranslatorFunctionMapGetInttraByKey");
        ImmutableMap<String, ScheduleTranslatorFunction> apiConfigurationFunctionMap =
                apiAggregationStrategy.getTranslatorFunctionMap();
        String buildInttraFunctionMapKey = ApiAggregationStrategy.buildScheduleFunctionMapKey(
                ResourceOwner.INTTRA.getOwner());
        ScheduleTranslatorFunction scheduleTranslatorFunction = apiConfigurationFunctionMap.get(
                buildInttraFunctionMapKey);
        Assert.assertTrue("TranslatorFunction implementation must be same ",
                scheduleTranslatorFunction instanceof ElasticSearchScheduleTranslatorFunction);
    }

    /**
     * Test of getTranslatorFunctionMap method, of class ApiAggregationStrategy. success get hamburg
     * sud by key
     */
    @Test
    public void testGetTranslatorFunctionMapGetHamburgSudByKey() {
        System.out.println("testGetTranslatorFunctionMapGetHamburgSudByKey");
        ImmutableMap<String, ScheduleTranslatorFunction> apiConfigurationFunctionMap =
                apiAggregationStrategy.getTranslatorFunctionMap();
        String buildInttraFunctionMapKey = ApiAggregationStrategy.buildScheduleFunctionMapKey(
                ResourceOwner.HAMBURG_SUD.getOwner());
        ScheduleTranslatorFunction scheduleTranslatorFunction = apiConfigurationFunctionMap.get(
                buildInttraFunctionMapKey);
        Assert.assertTrue("TranslatorFunction implementation must be same ",
                scheduleTranslatorFunction instanceof HamburgSudScheduleTranslatorFunction);
    }

    /**
     * Test of getTranslatorFunctionMap method, of class ApiAggregationStrategy. success get alianca
     * by key
     */
    @Test
    public void testGetTranslatorFunctionMapGetAliancaByKey() {
        System.out.println("testGetTranslatorFunctionMapGetAliancaByKey");
        ImmutableMap<String, ScheduleTranslatorFunction> apiConfigurationFunctionMap =
                apiAggregationStrategy.getTranslatorFunctionMap();
        String buildInttraFunctionMapKey = ApiAggregationStrategy.buildScheduleFunctionMapKey(
                ResourceOwner.ALIANCA.getOwner());
        ScheduleTranslatorFunction scheduleTranslatorFunction = apiConfigurationFunctionMap.get(
                buildInttraFunctionMapKey);
        Assert.assertTrue("TranslatorFunction implementation must be same ",
                scheduleTranslatorFunction instanceof HamburgSudScheduleTranslatorFunction);
    }

    /**
     * Test of getTranslatorFunctionMap method, of class ApiAggregationStrategy. success get CCNI by
     * key
     */
    @Test
    public void testGetTranslatorFunctionMapGetCCNIByKey() {
        System.out.println("testGetTranslatorFunctionMapGetCCNIByKey");
        ImmutableMap<String, ScheduleTranslatorFunction> apiConfigurationFunctionMap =
                apiAggregationStrategy.getTranslatorFunctionMap();
        String buildInttraFunctionMapKey = ApiAggregationStrategy.buildScheduleFunctionMapKey(
                ResourceOwner.CCNI.getOwner());
        ScheduleTranslatorFunction scheduleTranslatorFunction = apiConfigurationFunctionMap.get(
                buildInttraFunctionMapKey);
        Assert.assertTrue("TranslatorFunction implementation must be same ",
                scheduleTranslatorFunction instanceof HamburgSudScheduleTranslatorFunction);
    }

    /**
     * Test of getEnrichmentFunctionMap method, of class ApiAggregationStrategy. success get inttra
     * by key
     */
    @Test
    public void testGetEnrichmentFunctionMapGetInttraByKey() {
        System.out.println("testGetEnrichmentFunctionMapGetInttraByKey");
        ImmutableMap<String, EnrichmentFunction> enrichmentFunctionMap = apiAggregationStrategy.
                getEnrichmentFunctionMap();
        String buildInttraFunctionMapKey = ApiAggregationStrategy.buildScheduleFunctionMapKey(
                ResourceOwner.INTTRA.getOwner());
        EnrichmentFunction enrichmentFunction = enrichmentFunctionMap.get(buildInttraFunctionMapKey);
        Assert.assertTrue("EnrichmentFunction implementation is of type ",
                enrichmentFunction instanceof ElasticSearchScheduleEnrichmentFunction);
    }

    /**
     * Test of getEnrichmentFunctionMap method, of class ApiAggregationStrategy. success get hamburg
     * Sud by key
     */
    @Test
    public void testGetEnrichmentFunctionMapGetHamburgSudByKey() {
        System.out.println("testGetEnrichmentFunctionMapGetHamburgSudByKey");
        ImmutableMap<String, EnrichmentFunction> enrichmentFunctionMap = apiAggregationStrategy.
                getEnrichmentFunctionMap();
        String buildInttraFunctionMapKey = ApiAggregationStrategy.buildScheduleFunctionMapKey(
                ResourceOwner.HAMBURG_SUD.getOwner());
        EnrichmentFunction enrichmentFunction = enrichmentFunctionMap.get(buildInttraFunctionMapKey);
        Assert.assertTrue("EnrichmentFunction implementation is of type ",
                enrichmentFunction instanceof HamburgSudScheduleEnrichmentFunction);
    }

    /**
     * Test of getEnrichmentFunctionMap method, of class ApiAggregationStrategy. success get alianca
     * by key
     */
    @Test
    public void testGetEnrichmentFunctionMapGetAliancaByKey() {
        System.out.println("testGetEnrichmentFunctionMapGetAliancaByKey");
        ImmutableMap<String, EnrichmentFunction> enrichmentFunctionMap = apiAggregationStrategy.
                getEnrichmentFunctionMap();
        String buildInttraFunctionMapKey = ApiAggregationStrategy.buildScheduleFunctionMapKey(
                ResourceOwner.ALIANCA.getOwner());
        EnrichmentFunction enrichmentFunction = enrichmentFunctionMap.get(buildInttraFunctionMapKey);
        Assert.assertTrue("EnrichmentFunction implementation is of type ",
                enrichmentFunction instanceof HamburgSudScheduleEnrichmentFunction);
    }

    /**
     * Test of getEnrichmentFunctionMap method, of class ApiAggregationStrategy. success get CCNI by
     * key
     */
    @Test
    public void testGetEnrichmentFunctionMapGetCCNIByKey() {
        System.out.println("testGetEnrichmentFunctionMapGetCCNIByKey");
        ImmutableMap<String, EnrichmentFunction> enrichmentFunctionMap = apiAggregationStrategy.
                getEnrichmentFunctionMap();
        String buildInttraFunctionMapKey = ApiAggregationStrategy.buildScheduleFunctionMapKey(
                ResourceOwner.CCNI.getOwner());
        EnrichmentFunction enrichmentFunction = enrichmentFunctionMap.get(buildInttraFunctionMapKey);
        Assert.assertTrue("EnrichmentFunction implementation is of type ",
                enrichmentFunction instanceof HamburgSudScheduleEnrichmentFunction);
    }
//
//    private boolean assertScheduleTranslatorFunctionClass(
//            ScheduleTranslatorFunction scheduleTranslatorFunction,
//            ScheduleTranslatorFunction scheduleTranslatorImpl) {
//        Field fields[] = scheduleTranslatorFunction.getClass().getDeclaredFields();
//        for (Field field : fields) {
//            if (field.getName().equals("scheduleTranslator")) {
//                field.setAccessible(true);
//                try {
//                    return field.get(scheduleTranslatorFunction).getClass().equals(
//                            scheduleTranslatorImpl.getClass());
//                } catch (IllegalArgumentException | IllegalAccessException ex) {
//                    Logger.getLogger(ApiAggregationStrategyTest.class.getName()).log(Level.SEVERE,
//                            null, ex);
//                    Assert.fail("Exception in assertion -> " + ex);
//                }
//            }
//        }
//        return false;
//    }

}
