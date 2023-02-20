package com.inttra.mercury.oceanschedules.service;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.client.external.ExternalClientFactory;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static com.inttra.mercury.oceanschedules.util.SharedConstants.DIRECT_ONLY;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ENRICH_SCAC_CODE_SET;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.MDC_TAG_ID;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SCACS;

@Slf4j
public class InttraScheduleCollector {
    private final ElasticSearchClient elasticSearchClient;
    private final ExternalClientFactory externalClientFactory;

    @Inject
    public InttraScheduleCollector(ElasticSearchClient elasticSearchClient,
                                   OceanSchedulesConfig oceanSchedulesConfig,
                                   ExternalClientFactory externalClientFactory) {
        this.elasticSearchClient = elasticSearchClient;
        this.externalClientFactory = externalClientFactory;
    }

    public List<InttraSchedule> getSchedules(Map<String, Object> validatedInputQueryParams) {
        Set<String> requestedScacs = new HashSet<>((Set<String>)validatedInputQueryParams.get(ENRICH_SCAC_CODE_SET));
        List<InttraSchedule> inttraSchedules = getSchedulesFromExternalApi(requestedScacs, validatedInputQueryParams);
        inttraSchedules.addAll( getSchedulesFromElasticSearch(requestedScacs, validatedInputQueryParams));
        return applyDirectOnlyFilter(inttraSchedules, validatedInputQueryParams);
    }

    // Get schedules from external API
    private List<InttraSchedule> getSchedulesFromExternalApi(Set<String> requestedScacs, Map<String, Object> validatedInputQueryParams) {
        final Map<String, String> contextMap = MDC.getCopyOfContextMap();
        final String mdcTagIdValue = MDC.get(MDC_TAG_ID);
        List<InttraSchedule> inttraSchedules =
                requestedScacs
                        .parallelStream()
                        .filter(externalClientFactory::containsScac)
                        .map(requestedScac->{
                            // Updated MDC for logging, per thread
                            MDC.setContextMap(contextMap);
                            String id = mdcTagIdValue + " - " + requestedScac;
                            MDC.put(MDC_TAG_ID, id);
                            Map<String, Object> copyOfQueryParams = new HashMap<>(validatedInputQueryParams);
                            copyOfQueryParams.put(SCACS, requestedScac);
                            List<InttraSchedule> schedules =  (List<InttraSchedule>) externalClientFactory.getExternalClient(requestedScac).getSchedules(copyOfQueryParams);

                            // reset to original value
                            MDC.setContextMap(contextMap);
                            MDC.put(MDC_TAG_ID, mdcTagIdValue);

                            // it was noticed that carriers may send responses
                            //      1. That have scac codes for a carrier which was not requested
                            //      2. The same schedule more than once
                            // Remove schedules with conflicting scac codes.
                            // Ensure unique schedules are returned
                            return schedules.stream()
                                    .filter(schedule -> requestedScac.equals(schedule.getScac()))
                                    .distinct()
                                    .collect(Collectors.toList());
                        })
                        .flatMap(Collection::stream)
                        .collect(Collectors.toList());
        requestedScacs.removeIf(externalClientFactory::containsScac);
        return inttraSchedules;
    }

    // Get schedules from elastic search API
    private List<InttraSchedule> getSchedulesFromElasticSearch(Set<String> requestedScacs, Map<String, Object> validatedInputQueryParams) {
        if (requestedScacs.size() > 0) {
            Map<String, Object> copyOfQueryParams = new HashMap<>(validatedInputQueryParams);
            copyOfQueryParams.put(ENRICH_SCAC_CODE_SET, requestedScacs);
            return elasticSearchClient.getSchedules(copyOfQueryParams);
        }
        return Collections.emptyList();
    }

    private List<InttraSchedule> applyDirectOnlyFilter(List<InttraSchedule> inttraSchedules, Map<String, Object> validatedInputQueryParams) {
        return ((Boolean)validatedInputQueryParams.getOrDefault(DIRECT_ONLY, Boolean.FALSE)) ?
                inttraSchedules
                        .stream()
                        .filter(inttraSchedule -> inttraSchedule.getLegs() == null || inttraSchedule.getLegs().isEmpty())
                        .collect(Collectors.toList())
                : inttraSchedules;
    }
}
