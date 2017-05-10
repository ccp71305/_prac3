package com.inttra.mercury.oceanschedules.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.TypeFactory;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.domain.LocationSearch;
import com.inttra.mercury.oceanschedules.domain.ScheduleRecentSearchJson;
import com.inttra.mercury.oceanschedules.domain.SearchType;
import com.inttra.mercury.oceanschedules.persistence.RecentSearchDao;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.mybatis.guice.transactional.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Collections;
import java.util.Date;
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
    public void saveRecentLocationSearch(LocationSearch inputLocationSearch, Integer userId) {
        log.debug(String.format("save location search: %s", inputLocationSearch));
        //TODO: vessel search
        val searchType = SearchType.ByLocation;
        // get recent searches from db
        List<LocationSearch> recentSearchesFromDb = this.getRecentSearch(userId, searchType);

        // appended to the end and remove duplicate if exists
        val filteredRecentSearches = recentSearchesFromDb.stream()
                .filter(e -> !inputLocationSearch.equals(e))
                .collect(Collectors.toList());
        inputLocationSearch.setUpdateTimestamp(new Date());
        filteredRecentSearches.add(inputLocationSearch);

        // get last 12 records at most
        int size = filteredRecentSearches.size();
        val updatedRecentSearches = filteredRecentSearches.subList(Math.max(size - MAX_RESULT_SIZE, 0), size);

        try (val out = new ByteArrayOutputStream()) {

            // convert to json
            val jsonMapper = new ObjectMapper();
            jsonMapper.writeValue(out, updatedRecentSearches);
            val json = out.toString();
            log.debug(json);

            // save updated json into db
            recentSearchDao.insertOrUpdate(ScheduleRecentSearchJson.builder()
                    .userId(userId)
                    .searchType(searchType)
                    .recentSearchJson(json)
                    .build());

        } catch (IOException e) {
            log.error("error happens when serialize into json format", e);
        }
    }

    public List<LocationSearch> getRecentSearch(Integer userId, SearchType searchType) {
        // get json from db
        val recentSearchJson = recentSearchDao.getRecentSearchJson(userId, searchType);
        if (recentSearchJson != null) {
            String json = recentSearchJson.getRecentSearchJson();

            // map json to object
            try {
                val mapper = new ObjectMapper();
                val collectionType = TypeFactory.defaultInstance()
                        .constructCollectionType(List.class, LocationSearch.class);
                return mapper.readValue(json, collectionType);
            } catch (IOException e) {
                log.error("error happens when deserialize from json format", e);
            }
        }
        return Collections.emptyList();
    }

}
