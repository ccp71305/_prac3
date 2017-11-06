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
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import java.util.HashMap;
import java.util.Map;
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
            CutoffOffsetService cutoffOffsetService, ServiceLocator serviceLocator) {

        Map<String, ServiceDiscoveryConfig> subscribedCarrierResourceMap =
                serviceLocator.buildSubscribedCarrierResourceMap();
        Map<String, ApiRequestConfiguratorFunction> apiConfigurationFunctionMapByOwner =
                buildApiConfiguratorMapByOwner();
        Map<String, ScheduleTranslatorFunction> translatorFunctionMapByOwner =
                buildTranslatorFunctionMapByOwner();
        Map<String, EnrichmentFunction> enrichmentFunctionMapByOwner =
                buildEnrichmentFunctionMapByOwner(geographyClient, cutoffOffsetService);

        ImmutableMap.Builder<String, ApiRequestConfiguratorFunction> apiConfigurationFunctionMapBuilder =
                ImmutableMap.builder();
        ImmutableMap.Builder<String, ScheduleTranslatorFunction> translatorFunctionMapBuilder =
                ImmutableMap.builder();
        ImmutableMap.Builder<String, EnrichmentFunction> enrichmentFunctionMapBuilder =
                ImmutableMap.builder();
        subscribedCarrierResourceMap.keySet().forEach((String carrierId) -> {
            ServiceDiscoveryConfig sdc = subscribedCarrierResourceMap.get(carrierId);
            String ownerKey = buildScheduleFunctionMapKey(sdc.getOwner());
            if (FunctionUtils.mapContainsKey(apiConfigurationFunctionMapByOwner, ownerKey)) {
                apiConfigurationFunctionMapBuilder.put(buildScheduleFunctionMapKey(carrierId),
                        apiConfigurationFunctionMapByOwner.get(ownerKey));
            }
            if (FunctionUtils.mapContainsKey(translatorFunctionMapByOwner, ownerKey)) {
                translatorFunctionMapBuilder.put(buildScheduleFunctionMapKey(carrierId),
                        translatorFunctionMapByOwner.get(ownerKey));
            }
            if (FunctionUtils.mapContainsKey(enrichmentFunctionMapByOwner, ownerKey)) {
                enrichmentFunctionMapBuilder.put(buildScheduleFunctionMapKey(carrierId),
                        enrichmentFunctionMapByOwner.get(ownerKey));
            }
        });
        apiConfigurationFunctionMap = apiConfigurationFunctionMapBuilder.build();
        translatorFunctionMap = translatorFunctionMapBuilder.build();
        enrichmentFunctionMap = enrichmentFunctionMapBuilder.build();

        inttraScheduleRequestConfiguratorFunction = new ElasticSearchScheduleRequestConfigurator();
        inttraScheduleTranslatorFunction = new ElasticSearchScheduleTranslatorFunction();
        inttraScheduleEnrichmentFunction = new ElasticSearchScheduleEnrichmentFunction(
                geographyClient,
                cutoffOffsetService);
    }

    public static String buildScheduleFunctionMapKey(String resourceOwner) {
        return resourceOwner + SpecialCharacter.UNDERSCORE.getCharacter() + ServiceLocator.SCHEDULE;
    }

    private Map<String, ApiRequestConfiguratorFunction> buildApiConfiguratorMapByOwner() {
        HamburgSudScheduleRequestConfigurator hamburgSudScheduleRequestConfigurator =
                new HamburgSudScheduleRequestConfigurator();
        return new HashMap<String, ApiRequestConfiguratorFunction>() {
            {
                put(buildScheduleFunctionMapKey(ResourceOwner.HAMBURG_SUD.getOwner()),
                        hamburgSudScheduleRequestConfigurator);
                put(buildScheduleFunctionMapKey(ResourceOwner.ALIANCA.getOwner()),
                        hamburgSudScheduleRequestConfigurator);
                put(buildScheduleFunctionMapKey(ResourceOwner.CCNI.getOwner()),
                        hamburgSudScheduleRequestConfigurator);
            }
        };
    }

    private Map<String, ScheduleTranslatorFunction> buildTranslatorFunctionMapByOwner() {
        HamburgSudScheduleTranslatorFunction hamburgSudScheduleTranslatorFunction =
                new HamburgSudScheduleTranslatorFunction();
        return new HashMap<String, ScheduleTranslatorFunction>() {
            {
                put(buildScheduleFunctionMapKey(ResourceOwner.HAMBURG_SUD.getOwner()),
                        hamburgSudScheduleTranslatorFunction);
                put(buildScheduleFunctionMapKey(ResourceOwner.ALIANCA.getOwner()),
                        hamburgSudScheduleTranslatorFunction);
                put(buildScheduleFunctionMapKey(ResourceOwner.CCNI.getOwner()),
                        hamburgSudScheduleTranslatorFunction);
            }
        };
    }

    private Map<String, EnrichmentFunction> buildEnrichmentFunctionMapByOwner(
            GeographyClient geographyClient,
            CutoffOffsetService cutoffOffsetService) {
        HamburgSudScheduleEnrichmentFunction hamburgSudScheduleEnrichmentFunction =
                new HamburgSudScheduleEnrichmentFunction(geographyClient, cutoffOffsetService);
        return new HashMap<String, EnrichmentFunction>() {
            {
                put(buildScheduleFunctionMapKey(ResourceOwner.HAMBURG_SUD.getOwner()),
                        hamburgSudScheduleEnrichmentFunction);

                put(buildScheduleFunctionMapKey(ResourceOwner.ALIANCA.getOwner()),
                        hamburgSudScheduleEnrichmentFunction);

                put(buildScheduleFunctionMapKey(ResourceOwner.CCNI.getOwner()),
                        hamburgSudScheduleEnrichmentFunction);
            }
        };
    }
}
