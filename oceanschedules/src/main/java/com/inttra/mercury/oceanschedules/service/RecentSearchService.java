package com.inttra.mercury.oceanschedules.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType;
import com.fasterxml.jackson.databind.type.TypeFactory;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.rto.LocationSearch;
import com.inttra.mercury.oceanschedules.domain.ScheduleRecentSearchJson;
import com.inttra.mercury.oceanschedules.domain.SearchType;
import com.inttra.mercury.oceanschedules.persistence.RecentSearchDao;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Singleton
@Slf4j
public class RecentSearchService {

    private static final int MAX_RESULT_SIZE = 12;

    private RecentSearchDao recentSearchDao;

    @Inject
    public RecentSearchService(RecentSearchDao recentSearchDao) {
        this.recentSearchDao = recentSearchDao;
    }

    @Transactional
    public void saveRecentLocationSearch(LocationSearch inputLocationSearch, Integer userId) throws IOException {
        log.debug("save location search: {}", inputLocationSearch);
        // get recent searches from db
        List<LocationSearch> recentSearches = this.getRecentSearch(userId, SearchType.ByLocation);

        // remove duplicate and append to the end
        recentSearches = recentSearches.stream()
                .filter(e -> !inputLocationSearch.equals(e))
                .collect(Collectors.toList());
        recentSearches.add(inputLocationSearch);

        // skip first few if have more than 12
        int skipped = Math.max(0, recentSearches.size() - MAX_RESULT_SIZE);
        recentSearches = recentSearches.stream().skip(skipped).collect(Collectors.toList());

        // convert to json
        ObjectMapper jsonMapper = new ObjectMapper();
        String json = jsonMapper.writeValueAsString(recentSearches);
        log.debug("The recent location json: {}", json);

        // save updated json into db
        recentSearchDao.insertOrUpdate(ScheduleRecentSearchJson.builder()
                .userId(userId)
                .searchType(SearchType.ByLocation)
                .recentSearchJson(json)
                .build());
    }

    public List<LocationSearch> getRecentSearch(Integer userId, SearchType searchType) throws IOException {
        // get json from db
        ScheduleRecentSearchJson recentSearchJson = recentSearchDao.select(userId, searchType);
        if (recentSearchJson != null) {
            String json = recentSearchJson.getRecentSearchJson();

            // map json to object
            ObjectMapper mapper = new ObjectMapper();
            CollectionType collectionType = TypeFactory.defaultInstance().constructCollectionType(List.class, LocationSearch.class);
            return mapper.readValue(json, collectionType);
        }
        return Collections.emptyList();
    }

    public void saveRecentLocationSearch(LocationSearch buildLocationSearch) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

}
