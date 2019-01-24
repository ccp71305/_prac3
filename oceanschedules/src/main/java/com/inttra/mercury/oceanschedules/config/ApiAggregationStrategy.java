package com.inttra.mercury.oceanschedules.config;

import com.google.common.collect.ImmutableMap;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.client.GeographyClient;
import com.inttra.mercury.oceanschedules.enrichment.ElasticSearchScheduleEnrichmentFunction;
import com.inttra.mercury.oceanschedules.enrichment.EnrichmentFunction;
import com.inttra.mercury.oceanschedules.enrichment.HamburgSudScheduleEnrichmentFunction;
import com.inttra.mercury.oceanschedules.enrichment.SpilScheduleEnrichmentFunction;
import com.inttra.mercury.oceanschedules.enrichment.WeccLinesScheduleEnrichmentFunction;
import com.inttra.mercury.oceanschedules.enrichment.MarfretScheduleEnrichmentFunction;
import com.inttra.mercury.oceanschedules.request.ApiRequestConfiguratorFunction;
import com.inttra.mercury.oceanschedules.request.ElasticSearchScheduleRequestConfigurator;
import com.inttra.mercury.oceanschedules.request.HamburgSudScheduleRequestConfigurator;
import com.inttra.mercury.oceanschedules.request.WeccLinesScheduleRequestConfigurator;
import com.inttra.mercury.oceanschedules.request.spil.SpilScheduleRequestConfigurator;
import com.inttra.mercury.oceanschedules.request.MarfretScheduleRequestConfigurator;
import com.inttra.mercury.oceanschedules.service.CutoffOffsetService;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.translator.ElasticSearchScheduleTranslatorFunction;
import com.inttra.mercury.oceanschedules.translator.HamburgSudScheduleTranslatorFunction;
import com.inttra.mercury.oceanschedules.translator.ScheduleTranslatorFunction;
import com.inttra.mercury.oceanschedules.translator.WecLinesScheduleTranslatorFunction;
import com.inttra.mercury.oceanschedules.translator.spil.SpilScheduleTranslatorFunction;
import com.inttra.mercury.oceanschedules.translator.MarfretScheduleTranslatorFunction;
import com.inttra.mercury.oceanschedules.util.ResourceOwner;
import com.inttra.mercury.oceanschedules.util.SpecialCharacter;
import lombok.Data;

/**
 * Initializes strategies for handling aggregation api requests such as schedules: An api
 * aggregation request is a request received by OceanSchedules which requires making multiple
 * external requests to satisfy the original request. apiConfigurationFunctionMap -> how to map
 * inttra request to external request. translatorFunctionMap -> how to map response data to inttra
 * canonical object. enrichmentFunctionMap -> how to apply enrichment of data to a mapped response
 */
@Data
public final class ApiAggregationStrategy {

    public final ImmutableMap<String, ApiRequestConfiguratorFunction> apiConfigurationFunctionMap;
    public final ImmutableMap<String, ScheduleTranslatorFunction> translatorFunctionMap;
    public final ImmutableMap<String, EnrichmentFunction> enrichmentFunctionMap;

    private final ApiRequestConfiguratorFunction inttraScheduleRequestConfiguratorFunction;
    private final ScheduleTranslatorFunction inttraScheduleTranslatorFunction;
    private final EnrichmentFunction inttraScheduleEnrichmentFunction;

    @Inject
    public ApiAggregationStrategy(GeographyClient geographyClient,
            CutoffOffsetService cutoffOffsetService) {

        apiConfigurationFunctionMap = buildApiConfiguratorMapByOwner();
        translatorFunctionMap = buildTranslatorFunctionMapByOwner();
        enrichmentFunctionMap = buildEnrichmentFunctionMapByOwner(geographyClient,
                cutoffOffsetService);

        inttraScheduleRequestConfiguratorFunction = new ElasticSearchScheduleRequestConfigurator();
        inttraScheduleTranslatorFunction = new ElasticSearchScheduleTranslatorFunction();
        inttraScheduleEnrichmentFunction = new ElasticSearchScheduleEnrichmentFunction(
                geographyClient,
                cutoffOffsetService);
    }

    public static String buildScheduleFunctionMapKey(String resourceOwner) {
        return resourceOwner + SpecialCharacter.UNDERSCORE.getCharacter() + ServiceLocator.SCHEDULE;
    }

    private ImmutableMap<String, ApiRequestConfiguratorFunction> buildApiConfiguratorMapByOwner() {
        HamburgSudScheduleRequestConfigurator hamburgSudScheduleRequestConfigurator =
                new HamburgSudScheduleRequestConfigurator();
        return new ImmutableMap.Builder<String, ApiRequestConfiguratorFunction>()
                .put(buildScheduleFunctionMapKey(ResourceOwner.HAMBURG_SUD.getOwner()),
                        hamburgSudScheduleRequestConfigurator)
                .put(buildScheduleFunctionMapKey(ResourceOwner.ALIANCA.getOwner()),
                        hamburgSudScheduleRequestConfigurator)
                .put(buildScheduleFunctionMapKey(ResourceOwner.CCNI.getOwner()),
                        hamburgSudScheduleRequestConfigurator)
                .put(buildScheduleFunctionMapKey(ResourceOwner.WECC_LINES.getOwner()),
                        new WeccLinesScheduleRequestConfigurator())
                .put(buildScheduleFunctionMapKey(ResourceOwner.SPIL.getOwner()),
                        new SpilScheduleRequestConfigurator())
                .put(buildScheduleFunctionMapKey(ResourceOwner.MARFRET.getOwner()),
                        new MarfretScheduleRequestConfigurator())
                .build();
    }

    private ImmutableMap<String, ScheduleTranslatorFunction> buildTranslatorFunctionMapByOwner() {
        HamburgSudScheduleTranslatorFunction hamburgSudScheduleTranslatorFunction =
                new HamburgSudScheduleTranslatorFunction();
        return new ImmutableMap.Builder<String, ScheduleTranslatorFunction>()
                .put(buildScheduleFunctionMapKey(ResourceOwner.HAMBURG_SUD.getOwner()),
                        hamburgSudScheduleTranslatorFunction)
                .put(buildScheduleFunctionMapKey(ResourceOwner.ALIANCA.getOwner()),
                        hamburgSudScheduleTranslatorFunction)
                .put(buildScheduleFunctionMapKey(ResourceOwner.CCNI.getOwner()),
                        hamburgSudScheduleTranslatorFunction)
                .put(buildScheduleFunctionMapKey(ResourceOwner.WECC_LINES.getOwner()),
                        new WecLinesScheduleTranslatorFunction())
                .put(buildScheduleFunctionMapKey(ResourceOwner.SPIL.getOwner()),
                        new SpilScheduleTranslatorFunction())
                .put(buildScheduleFunctionMapKey(ResourceOwner.MARFRET.getOwner()),
                        new MarfretScheduleTranslatorFunction())
                .build();
    }

    private ImmutableMap<String, EnrichmentFunction> buildEnrichmentFunctionMapByOwner(
            GeographyClient geographyClient,
            CutoffOffsetService cutoffOffsetService) {
        HamburgSudScheduleEnrichmentFunction hamburgSudScheduleEnrichmentFunction =
                new HamburgSudScheduleEnrichmentFunction(geographyClient, cutoffOffsetService);
        return new ImmutableMap.Builder<String, EnrichmentFunction>()
                .put(buildScheduleFunctionMapKey(ResourceOwner.HAMBURG_SUD.getOwner()),
                        hamburgSudScheduleEnrichmentFunction)
                .put(buildScheduleFunctionMapKey(ResourceOwner.ALIANCA.getOwner()),
                        hamburgSudScheduleEnrichmentFunction)
                .put(buildScheduleFunctionMapKey(ResourceOwner.CCNI.getOwner()),
                        hamburgSudScheduleEnrichmentFunction)
                .put(buildScheduleFunctionMapKey(ResourceOwner.WECC_LINES.getOwner()),
                        new WeccLinesScheduleEnrichmentFunction(geographyClient, cutoffOffsetService))
                .put(buildScheduleFunctionMapKey(ResourceOwner.SPIL.getOwner()),
                        new SpilScheduleEnrichmentFunction(geographyClient, cutoffOffsetService))
                .put(buildScheduleFunctionMapKey(ResourceOwner.MARFRET.getOwner()),
                        new MarfretScheduleEnrichmentFunction(geographyClient, cutoffOffsetService))
                .build();
    }
}
