package com.inttra.mercury.oceanschedules.client.external.elasticsearch;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import io.searchbox.client.JestClient;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Search Elasticsearch for Ocean Schedules, based on fixed query
 * Query is fairly static. Elements which can change are
 *  - Carriers
 *  - Date Type
 *  - Date range
 *  - Location codes
 */
@Slf4j
public class ElasticSearchQueryBuilder {
    private final JestClient jestClient;

    @Inject
    public ElasticSearchQueryBuilder(JestClient jestClient) {
        this.jestClient = jestClient;
    }

    public List<Schedule> gerSchedules(Map<String, String> inputQueryParams) {
        return new ArrayList<>();
    }

}
