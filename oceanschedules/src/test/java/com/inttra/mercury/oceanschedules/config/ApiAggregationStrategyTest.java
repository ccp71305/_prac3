package com.inttra.mercury.oceanschedules.config;

import com.google.common.collect.ImmutableMap;
import com.inttra.mercury.oceanschedules.client.GeographyClient;
import com.inttra.mercury.oceanschedules.enrichment.EnrichmentFunction;
import com.inttra.mercury.oceanschedules.enrichment.HamburgSudScheduleEnrichmentFunction;
import com.inttra.mercury.oceanschedules.enrichment.WeccLinesScheduleEnrichmentFunction;
import com.inttra.mercury.oceanschedules.request.ApiRequestConfiguratorFunction;
import com.inttra.mercury.oceanschedules.request.HamburgSudScheduleRequestConfigurator;
import com.inttra.mercury.oceanschedules.request.WeccLinesScheduleRequestConfigurator;
import com.inttra.mercury.oceanschedules.request.spil.SpilScheduleRequestConfigurator;
import com.inttra.mercury.oceanschedules.service.CutoffOffsetService;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.translator.HamburgSudScheduleTranslatorFunction;
import com.inttra.mercury.oceanschedules.translator.ScheduleTranslatorFunction;
import com.inttra.mercury.oceanschedules.translator.WecLinesScheduleTranslatorFunction;
import com.inttra.mercury.oceanschedules.util.ResourceOwner;
import com.inttra.mercury.oceanschedules.util.SpecialCharacter;
import mockit.Deencapsulation;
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
     * Test of buildScheduleFunctionMapKey method, of class ApiAggregationStrategy. success WECC
     * owner
     */
    @Test
    public void testBuildScheduleFunctionMapKeyWECCOwner() {
        System.out.println("testBuildScheduleFunctionMapKeyWECCOwner");
        String owner = ResourceOwner.WECC_LINES.getOwner();
        String expected = owner + functionMapKeySchedulePart;
        String result = ApiAggregationStrategy.buildScheduleFunctionMapKey(owner);
        Assert.assertEquals(expected, result);
    }

    /**
     * Test of buildScheduleFunctionMapKey method, of class ApiAggregationStrategy. success WECC
     * owner
     */
    @Test
    public void testBuildScheduleFunctionMapKeySpilOwner() {
        System.out.println("testBuildScheduleFunctionMapKeySpilOwner");
        String owner = ResourceOwner.SPIL.getOwner();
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
        String functionMapKey = ApiAggregationStrategy.buildScheduleFunctionMapKey(
                ApiAggregationStrategyMockUp.INTTRA_OWNER);
        ApiRequestConfiguratorFunction apiRequestConfigurator = apiConfigurationFunctionMap.get(
                functionMapKey);
        Assert.assertNull(apiRequestConfigurator);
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
        String functionMapKey = ApiAggregationStrategy.buildScheduleFunctionMapKey(
                ApiAggregationStrategyMockUp.HAMBURG_SUD_OWNER);
        ApiRequestConfiguratorFunction apiRequestConfigurator = apiConfigurationFunctionMap.get(
                functionMapKey);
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
        String functionMapKey = ApiAggregationStrategy.buildScheduleFunctionMapKey(
                ApiAggregationStrategyMockUp.ALIANCA_OWNER);
        ApiRequestConfiguratorFunction apiRequestConfigurator = apiConfigurationFunctionMap.get(
                functionMapKey);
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
        String functionMapKey = ApiAggregationStrategy.buildScheduleFunctionMapKey(
                ApiAggregationStrategyMockUp.CCNI_OWNER);
        ApiRequestConfiguratorFunction apiRequestConfigurator = apiConfigurationFunctionMap.get(
                functionMapKey);
        Assert.assertTrue("ApiRequestConfigurator implementation is of type ",
                apiRequestConfigurator instanceof HamburgSudScheduleRequestConfigurator);
    }

    /**
     * Test of getApiConfigurationFunctionMap method, of class ApiAggregationStrategy. success get
     * WECC_LINES by key
     */
    @Test
    public void testGetApiConfigurationFunctionMapGetWeccLinesByKey() {
        System.out.println("testGetApiConfigurationFunctionMapGetWeccLinesByKey");
        ImmutableMap<String, ApiRequestConfiguratorFunction> apiConfigurationFunctionMap =
                apiAggregationStrategy.getApiConfigurationFunctionMap();
        String functionMapKey = ApiAggregationStrategy.buildScheduleFunctionMapKey(
                ApiAggregationStrategyMockUp.WECC_LINES_OWNER);
        ApiRequestConfiguratorFunction apiRequestConfigurator = apiConfigurationFunctionMap.get(
                functionMapKey);
        Assert.assertTrue("ApiRequestConfigurator implementation is of type ",
                apiRequestConfigurator instanceof WeccLinesScheduleRequestConfigurator);
    }

    /**
     * Test of getApiConfigurationFunctionMap method, of class ApiAggregationStrategy. success get
     * spil by key
     */
    @Test
    public void testGetApiConfigurationFunctionMapGetSpilByKey() {
        System.out.println("testGetApiConfigurationFunctionMapGetSpilByKey");
        ImmutableMap<String, ApiRequestConfiguratorFunction> apiConfigurationFunctionMap =
                apiAggregationStrategy.getApiConfigurationFunctionMap();
        String functionMapKey = ApiAggregationStrategy.buildScheduleFunctionMapKey(
                ApiAggregationStrategyMockUp.SPIL_OWNER);
        ApiRequestConfiguratorFunction apiRequestConfigurator = apiConfigurationFunctionMap.get(
                functionMapKey);
        Assert.assertTrue("ApiRequestConfigurator implementation is of type ",
                apiRequestConfigurator instanceof SpilScheduleRequestConfigurator);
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
        String functionMapKey = ApiAggregationStrategy.buildScheduleFunctionMapKey(
                ApiAggregationStrategyMockUp.INTTRA_OWNER);
        ScheduleTranslatorFunction scheduleTranslatorFunction = apiConfigurationFunctionMap.get(
                functionMapKey);
        Assert.assertNull(scheduleTranslatorFunction);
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
        String functionMapKey = ApiAggregationStrategy.buildScheduleFunctionMapKey(
                ApiAggregationStrategyMockUp.HAMBURG_SUD_OWNER);
        ScheduleTranslatorFunction scheduleTranslatorFunction = apiConfigurationFunctionMap.get(
                functionMapKey);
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
        String functionMapKey = ApiAggregationStrategy.buildScheduleFunctionMapKey(
                ApiAggregationStrategyMockUp.ALIANCA_OWNER);
        ScheduleTranslatorFunction scheduleTranslatorFunction = apiConfigurationFunctionMap.get(
                functionMapKey);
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
        String functionMapKey = ApiAggregationStrategy.buildScheduleFunctionMapKey(
                ApiAggregationStrategyMockUp.CCNI_OWNER);
        ScheduleTranslatorFunction scheduleTranslatorFunction = apiConfigurationFunctionMap.get(
                functionMapKey);
        Assert.assertTrue("TranslatorFunction implementation must be same ",
                scheduleTranslatorFunction instanceof HamburgSudScheduleTranslatorFunction);
    }

    @Test
    public void testGetTranslatorFunctionMapGetWECCByKey() {
        System.out.println("testGetTranslatorFunctionMapGetWECCByKey");
        ImmutableMap<String, ScheduleTranslatorFunction> translatorFunctionMap =
                Deencapsulation.invoke(apiAggregationStrategy, "buildTranslatorFunctionMapByOwner");
        String weccLinesFunctionMapKey = ApiAggregationStrategy.buildScheduleFunctionMapKey(
                ResourceOwner.WECC_LINES.getOwner());
        ScheduleTranslatorFunction scheduleTranslatorFunction = translatorFunctionMap.get(
                weccLinesFunctionMapKey);
        Assert.assertTrue("TranslatorFunction implementation must be same WECC Lines ",
                scheduleTranslatorFunction instanceof WecLinesScheduleTranslatorFunction);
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
        String functionMapKey = ApiAggregationStrategy.buildScheduleFunctionMapKey(
                ApiAggregationStrategyMockUp.INTTRA_OWNER);
        EnrichmentFunction enrichmentFunction = enrichmentFunctionMap.get(functionMapKey);
        Assert.assertNull(enrichmentFunction);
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
        String functionMapKey = ApiAggregationStrategy.buildScheduleFunctionMapKey(
                ApiAggregationStrategyMockUp.HAMBURG_SUD_OWNER);
        EnrichmentFunction enrichmentFunction = enrichmentFunctionMap.get(functionMapKey);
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
        String functionMapKey = ApiAggregationStrategy.buildScheduleFunctionMapKey(
                ApiAggregationStrategyMockUp.ALIANCA_OWNER);
        EnrichmentFunction enrichmentFunction = enrichmentFunctionMap.get(functionMapKey);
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
        String functionMapKey = ApiAggregationStrategy.buildScheduleFunctionMapKey(
                ApiAggregationStrategyMockUp.CCNI_OWNER);
        EnrichmentFunction enrichmentFunction = enrichmentFunctionMap.get(functionMapKey);
        Assert.assertTrue("EnrichmentFunction implementation is of type ",
                enrichmentFunction instanceof HamburgSudScheduleEnrichmentFunction);
    }

    /**
     * Test of getEnrichmentFunctionMap method, of class ApiAggregationStrategy. success get CCNI by
     * key
     */
    @Test
    public void testGetEnrichmentFunctionMapGetWeccLinesByKey() {
        System.out.println("testGetEnrichmentFunctionMapGetWeccLinesByKey");
        ImmutableMap<String, EnrichmentFunction> enrichmentFunctionMap = apiAggregationStrategy.
                getEnrichmentFunctionMap();
        String functionMapKey = ApiAggregationStrategy.buildScheduleFunctionMapKey(
                ApiAggregationStrategyMockUp.WECC_LINES_OWNER);
        EnrichmentFunction enrichmentFunction = enrichmentFunctionMap.get(functionMapKey);
        Assert.assertTrue("EnrichmentFunction implementation is of type ",
                enrichmentFunction instanceof WeccLinesScheduleEnrichmentFunction);
    }

}
