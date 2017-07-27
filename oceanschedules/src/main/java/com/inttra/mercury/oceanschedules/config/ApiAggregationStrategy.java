package com.inttra.mercury.oceanschedules.config;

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
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.translator.DefaultScheduleTranslator;
import com.inttra.mercury.oceanschedules.translator.HamburgSudScheduleTranslator;
import com.inttra.mercury.oceanschedules.translator.ScheduleTranslatorFunction;
import com.inttra.mercury.oceanschedules.translator.TestCarrierTranslator;
import com.inttra.mercury.oceanschedules.util.ResourceOwner;
import com.inttra.mercury.oceanschedules.util.SpecialCharacter;
import java.util.HashMap;
import java.util.Map;
import lombok.Data;

/**
 * Initializes strategies for handling aggregation api requests such as
 * schedules: An api aggregation request is a request received by OceanSchedules
 * which requires making multiple external requests to satisfy the original request
 * apiConfigurationFunctionMap -> how to map inttra request to external request
 * translatorFunctionMap -> how to map response data to inttra canonical object
 * enrichmentFunctionMap -> how to apply enrichment of data to a mapped response
 */
@Data
public final class ApiAggregationStrategy {

    private final GeographyClient geographyClient;
    public final Map<String, ApiRequestConfiguratorFunction> apiConfigurationFunctionMap = new HashMap<>();
    public final Map<String, ScheduleTranslatorFunction> translatorFunctionMap = new HashMap<>();
    public final Map<String, EnrichmentFunction> enrichmentFunctionMap = new HashMap<>();

    @Inject
    public ApiAggregationStrategy(GeographyClient geographyClient) {
        this.geographyClient = geographyClient;
        initializeApiConfigurationFunctionMap();
        initializeScheduleTranslatorMap();
        initializeEnrichmentFunctionMap();
    }

    public void initializeApiConfigurationFunctionMap() {
        apiConfigurationFunctionMap.put(ResourceOwner.INTTRA.getOwner() + SpecialCharacter.UNDERSCORE.getCharacter() + ServiceLocator.SCHEDULE, new ElasticSearchScheduleRequestConfigurator());
        apiConfigurationFunctionMap.put(ResourceOwner.HAMBURG_SUD.getOwner() + SpecialCharacter.UNDERSCORE.getCharacter() + ServiceLocator.SCHEDULE, new HamburgSudScheduleRequestConfigurator());
        apiConfigurationFunctionMap.put(ResourceOwner.ALIANCA.getOwner() + SpecialCharacter.UNDERSCORE.getCharacter() + ServiceLocator.SCHEDULE, new HamburgSudScheduleRequestConfigurator());
        apiConfigurationFunctionMap.put(ResourceOwner.CCNI.getOwner() + SpecialCharacter.UNDERSCORE.getCharacter() + ServiceLocator.SCHEDULE, new HamburgSudScheduleRequestConfigurator());
        apiConfigurationFunctionMap.put(ResourceOwner.TEST_CARRIER.getOwner() + SpecialCharacter.UNDERSCORE.getCharacter() + ServiceLocator.SCHEDULE, new TestCarrierScheduleRequestConfigurator());
    }

    private void initializeScheduleTranslatorMap() {
        translatorFunctionMap.put(ResourceOwner.INTTRA.getOwner(), new ScheduleTranslatorFunction(new DefaultScheduleTranslator()));
        translatorFunctionMap.put(ResourceOwner.HAMBURG_SUD.getOwner(), new ScheduleTranslatorFunction(new HamburgSudScheduleTranslator()));
        translatorFunctionMap.put(ResourceOwner.ALIANCA.getOwner(), new ScheduleTranslatorFunction(new HamburgSudScheduleTranslator()));
        translatorFunctionMap.put(ResourceOwner.CCNI.getOwner(), new ScheduleTranslatorFunction(new HamburgSudScheduleTranslator()));
        translatorFunctionMap.put(ResourceOwner.TEST_CARRIER.getOwner(), new ScheduleTranslatorFunction(new TestCarrierTranslator()));
    }

    public void initializeEnrichmentFunctionMap() {
        enrichmentFunctionMap.put(ResourceOwner.INTTRA.getOwner() + SpecialCharacter.UNDERSCORE.getCharacter() + ServiceLocator.SCHEDULE, new ElasticSearchScheduleEnrichmentFunction(geographyClient));
        enrichmentFunctionMap.put(ResourceOwner.HAMBURG_SUD.getOwner() + SpecialCharacter.UNDERSCORE.getCharacter() + ServiceLocator.SCHEDULE, new HamburgSudScheduleEnrichmentFunction(geographyClient));
        enrichmentFunctionMap.put(ResourceOwner.ALIANCA.getOwner() + SpecialCharacter.UNDERSCORE.getCharacter() + ServiceLocator.SCHEDULE, new HamburgSudScheduleEnrichmentFunction(geographyClient));
        enrichmentFunctionMap.put(ResourceOwner.CCNI.getOwner() + SpecialCharacter.UNDERSCORE.getCharacter() + ServiceLocator.SCHEDULE, new HamburgSudScheduleEnrichmentFunction(geographyClient));
        enrichmentFunctionMap.put(ResourceOwner.TEST_CARRIER.getOwner() + SpecialCharacter.UNDERSCORE.getCharacter() + ServiceLocator.SCHEDULE, new TestCarrierScheduleEnrichmentFunction());
    }
}
