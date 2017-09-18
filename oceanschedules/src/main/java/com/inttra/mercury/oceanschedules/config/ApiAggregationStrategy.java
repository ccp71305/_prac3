package com.inttra.mercury.oceanschedules.config;

import com.google.common.collect.ImmutableMap;
import com.google.inject.Inject;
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
import lombok.Data;

/**
 * Initializes strategies for handling aggregation api requests such as schedules: An api
 * aggregation request is a request received by OceanSchedules which requires making multiple
 * external requests to satisfy the original request apiConfigurationFunctionMap -> how to map
 * inttra request to external request translatorFunctionMap -> how to map response data to inttra
 * canonical object enrichmentFunctionMap -> how to apply enrichment of data to a mapped response
 */
@Data
public final class ApiAggregationStrategy {

    public final ImmutableMap<String, ApiRequestConfiguratorFunction> apiConfigurationFunctionMap;
    public final ImmutableMap<String, ScheduleTranslatorFunction> translatorFunctionMap;
    public final ImmutableMap<String, EnrichmentFunction> enrichmentFunctionMap;

    private final HamburgSudScheduleRequestConfigurator hamburgSudScheduleRequestConfigurator =
            new HamburgSudScheduleRequestConfigurator();
    private final HamburgSudScheduleTranslatorFunction hamburgSudScheduleTranslatorFunction =
            new HamburgSudScheduleTranslatorFunction();

    @Inject
    public ApiAggregationStrategy(GeographyClient geographyClient,
            CutoffOffsetService cutoffOffsetService) {

        apiConfigurationFunctionMap = ImmutableMap.of(
                buildScheduleFunctionMapKey(ResourceOwner.INTTRA.getOwner()),
                new ElasticSearchScheduleRequestConfigurator(),
                buildScheduleFunctionMapKey(ResourceOwner.HAMBURG_SUD.getOwner()),
                hamburgSudScheduleRequestConfigurator,
                buildScheduleFunctionMapKey(ResourceOwner.ALIANCA.getOwner()),
                hamburgSudScheduleRequestConfigurator,
                buildScheduleFunctionMapKey(ResourceOwner.CCNI.getOwner()),
                hamburgSudScheduleRequestConfigurator
        );

        translatorFunctionMap = ImmutableMap.of(
                buildScheduleFunctionMapKey(ResourceOwner.INTTRA.getOwner()),
                new ElasticSearchScheduleTranslatorFunction(),
                buildScheduleFunctionMapKey(ResourceOwner.HAMBURG_SUD.getOwner()),
                hamburgSudScheduleTranslatorFunction,
                buildScheduleFunctionMapKey(ResourceOwner.ALIANCA.getOwner()),
                hamburgSudScheduleTranslatorFunction,
                buildScheduleFunctionMapKey(ResourceOwner.CCNI.getOwner()),
                hamburgSudScheduleTranslatorFunction
        );

        HamburgSudScheduleEnrichmentFunction hamburgSudScheduleEnrichmentFunction =
                new HamburgSudScheduleEnrichmentFunction(geographyClient, cutoffOffsetService);
        enrichmentFunctionMap = ImmutableMap.of(
                buildScheduleFunctionMapKey(ResourceOwner.INTTRA.getOwner()),
                new ElasticSearchScheduleEnrichmentFunction(geographyClient, cutoffOffsetService),
                buildScheduleFunctionMapKey(ResourceOwner.HAMBURG_SUD.getOwner()),
                hamburgSudScheduleEnrichmentFunction,
                buildScheduleFunctionMapKey(ResourceOwner.ALIANCA.getOwner()),
                hamburgSudScheduleEnrichmentFunction,
                buildScheduleFunctionMapKey(ResourceOwner.CCNI.getOwner()),
                hamburgSudScheduleEnrichmentFunction
        );
    }

    public static String buildScheduleFunctionMapKey(String resourceOwner) {
        return resourceOwner + SpecialCharacter.UNDERSCORE.getCharacter() + ServiceLocator.SCHEDULE;
    }
}
