package com.inttra.mercury.oceanschedules.config;

import com.google.common.collect.ImmutableMap;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.client.GeographyClient;
import com.inttra.mercury.oceanschedules.enrichment.ElasticSearchScheduleEnrichmentFunction;
import com.inttra.mercury.oceanschedules.enrichment.EnrichmentFunction;
import com.inttra.mercury.oceanschedules.enrichment.HamburgSudScheduleEnrichmentFunction;
import com.inttra.mercury.oceanschedules.enrichment.TestCarrierScheduleEnrichmentFunction;
import com.inttra.mercury.oceanschedules.request.ApiRequestConfiguratorFunction;
import com.inttra.mercury.oceanschedules.request.ElasticSearchScheduleRequestConfigurator;
import com.inttra.mercury.oceanschedules.request.HamburgSudScheduleRequestConfigurator;
import com.inttra.mercury.oceanschedules.request.TestCarrierScheduleRequestConfigurator;
import com.inttra.mercury.oceanschedules.service.CutoffOffsetService;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.translator.DefaultScheduleTranslator;
import com.inttra.mercury.oceanschedules.translator.HamburgSudScheduleTranslator;
import com.inttra.mercury.oceanschedules.translator.ScheduleTranslatorFunction;
import com.inttra.mercury.oceanschedules.translator.TestCarrierTranslator;
import com.inttra.mercury.oceanschedules.util.ResourceOwner;
import com.inttra.mercury.oceanschedules.util.SpecialCharacter;
import lombok.Data;

/**
 * Initializes strategies for handling aggregation api requests such as
 * schedules: An api aggregation request is a request received by OceanSchedules
 * which requires making multiple external requests to satisfy the original
 * request apiConfigurationFunctionMap -> how to map inttra request to external
 * request translatorFunctionMap -> how to map response data to inttra canonical
 * object enrichmentFunctionMap -> how to apply enrichment of data to a mapped
 * response
 */
@Data
public final class ApiAggregationStrategy {

    public final ImmutableMap<String, ApiRequestConfiguratorFunction> apiConfigurationFunctionMap;
    public final ImmutableMap<String, ScheduleTranslatorFunction> translatorFunctionMap;
    public final ImmutableMap<String, EnrichmentFunction> enrichmentFunctionMap;

    @Inject
    public ApiAggregationStrategy(GeographyClient geographyClient, CutoffOffsetService cutoffOffsetService) {
        apiConfigurationFunctionMap = ImmutableMap.of(
                buildScheduleFunctionMapKey(ResourceOwner.INTTRA.getOwner()), new ElasticSearchScheduleRequestConfigurator(),
                buildScheduleFunctionMapKey(ResourceOwner.HAMBURG_SUD.getOwner()), new HamburgSudScheduleRequestConfigurator(),
                buildScheduleFunctionMapKey(ResourceOwner.ALIANCA.getOwner()), new HamburgSudScheduleRequestConfigurator(),
                buildScheduleFunctionMapKey(ResourceOwner.CCNI.getOwner()), new HamburgSudScheduleRequestConfigurator(),
                buildScheduleFunctionMapKey(ResourceOwner.TEST_CARRIER.getOwner()), new TestCarrierScheduleRequestConfigurator()
        );

        translatorFunctionMap = ImmutableMap.of(
                buildScheduleFunctionMapKey(ResourceOwner.INTTRA.getOwner()), new ScheduleTranslatorFunction(new DefaultScheduleTranslator()),
                buildScheduleFunctionMapKey(ResourceOwner.HAMBURG_SUD.getOwner()), new ScheduleTranslatorFunction(new HamburgSudScheduleTranslator()),
                buildScheduleFunctionMapKey(ResourceOwner.ALIANCA.getOwner()), new ScheduleTranslatorFunction(new HamburgSudScheduleTranslator()),
                buildScheduleFunctionMapKey(ResourceOwner.CCNI.getOwner()), new ScheduleTranslatorFunction(new HamburgSudScheduleTranslator()),
                buildScheduleFunctionMapKey(ResourceOwner.TEST_CARRIER.getOwner()), new ScheduleTranslatorFunction(new TestCarrierTranslator())
        );

        enrichmentFunctionMap = ImmutableMap.of(
                buildScheduleFunctionMapKey(ResourceOwner.INTTRA.getOwner()), new ElasticSearchScheduleEnrichmentFunction(geographyClient, cutoffOffsetService),
                buildScheduleFunctionMapKey(ResourceOwner.HAMBURG_SUD.getOwner()), new HamburgSudScheduleEnrichmentFunction(geographyClient, cutoffOffsetService),
                buildScheduleFunctionMapKey(ResourceOwner.ALIANCA.getOwner()), new HamburgSudScheduleEnrichmentFunction(geographyClient, cutoffOffsetService),
                buildScheduleFunctionMapKey(ResourceOwner.CCNI.getOwner()), new HamburgSudScheduleEnrichmentFunction(geographyClient, cutoffOffsetService),
                buildScheduleFunctionMapKey(ResourceOwner.TEST_CARRIER.getOwner()), new TestCarrierScheduleEnrichmentFunction()
        );
    }

    public static String buildScheduleFunctionMapKey(String resourceOwner) {
        return resourceOwner + SpecialCharacter.UNDERSCORE.getCharacter() + ServiceLocator.SCHEDULE;
    }
}
