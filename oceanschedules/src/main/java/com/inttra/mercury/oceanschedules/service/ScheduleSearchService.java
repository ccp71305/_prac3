package com.inttra.mercury.oceanschedules.service;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.util.UserSearchRequestValidator;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.core.MultivaluedMap;
import java.util.List;
import java.util.Map;

/**
 * This class handles the logic behind a call to the schedule resource. This includes reaching out
 * to any carrier api's and inttra databases, to retrieve schedule data and maps them to a proper
 * rest contract object
 */
@Slf4j
public class ScheduleSearchService {

    private final UserSearchRequestValidator userSearchRequestValidator;
    private final InttraScheduleCollector inttraScheduleCollector;
    private final EnrichmentService enrichmentService;

    @Inject
    public ScheduleSearchService(EnrichmentService enrichmentService,
                                 UserSearchRequestValidator userSearchRequestValidator,
                                 InttraScheduleCollector inttraScheduleCollector) {
        this.enrichmentService = enrichmentService;
        this.inttraScheduleCollector = inttraScheduleCollector;
        this.userSearchRequestValidator = userSearchRequestValidator;
    }

    /**
     * This method handles searching for schedule data based on input query parameters
     *
     * @param searchCriteria User requested search parameters
     * @return a list of schedules found based on input search criteria
     */
    public List<InttraSchedule> getSchedules(MultivaluedMap<String, String> searchCriteria) {
        Map<String, Object> validatedInputQueryParams = userSearchRequestValidator.validate(searchCriteria);
        List<InttraSchedule> inttraSchedules = inttraScheduleCollector.getSchedules(validatedInputQueryParams);
        log.debug("Schedules size {}  before enrichment for search criteria {} ",inttraSchedules.size(),validatedInputQueryParams);
        enrichmentService.enrichSchedules(inttraSchedules, validatedInputQueryParams);
        log.debug("Schedules size {}  after enrichment for search criteria {} ",inttraSchedules.size(),validatedInputQueryParams);
        return inttraSchedules;
    }
}
