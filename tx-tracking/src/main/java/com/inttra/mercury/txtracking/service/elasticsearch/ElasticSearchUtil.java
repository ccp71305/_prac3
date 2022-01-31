package com.inttra.mercury.txtracking.service.elasticsearch;

import com.fasterxml.jackson.core.type.TypeReference;
import com.google.common.base.Strings;
import com.inttra.mercury.txtracking.support.Json;
import io.searchbox.client.JestClient;
import io.searchbox.core.MultiSearch;
import io.searchbox.core.MultiSearchResult;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.elasticsearch.search.builder.SearchSourceBuilder;

import javax.inject.Inject;
import javax.ws.rs.core.MultivaluedMap;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
public class ElasticSearchUtil {
    public static final TypeReference<Map<String, List<Map<String, Object>>>> MULTI_SEARCH_RESULT_TYPE = new TypeReference<Map<String, List<Map<String, Object>>>>() {};
    public static final TypeReference<Map<String, Object>> SINGLE_SEARCH_RESULT_TYPE = new TypeReference<Map<String, Object>>() {};
    public static final String HITS = "hits";
    public static final String SOURCE = "_source";
    public static final DateTimeFormatter ES_TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SS");
    public static final String DEFAULT_ES_TRANSACTION_TRACKING_INDEX = "txtrack-event-*";
    private final JestClient jestClient;

    @Inject
    public ElasticSearchUtil(JestClient jestClient) {
        this.jestClient = jestClient;
    }

    public SearchResult executeSearch(SearchSourceBuilder searchSourceBuilder) {
        return executeSearch(searchSourceBuilder, DEFAULT_ES_TRANSACTION_TRACKING_INDEX);
    }

    public SearchResult executeSearch(SearchSourceBuilder searchSourceBuilder, String index) {
        try {
            log.debug("Search request = {}",  searchSourceBuilder.toString());
            Search search = new Search.Builder(searchSourceBuilder.toString())
                    .addIndex(index)
                    .build();
            return jestClient.execute(search);
        } catch (IOException e) {
            throw new RuntimeException("Error while invoking Elastic Search", e);
        }
    }

    public List<Map<String, Object>> getHitsFromSearchResult(SearchResult searchResult) {
        if (searchResult != null &&
                searchResult.getResponseCode() == 200 &&
                StringUtils.isNotBlank(searchResult.getJsonString())) {
            Map<String, Object> resultsAsMap = getResultAsMap(searchResult.getJsonString(), SINGLE_SEARCH_RESULT_TYPE);
            return getHitsFromMap(resultsAsMap);
        }
        return Collections.emptyList();
    }

    public List<Map<String, Object>> getHitsFromMap(Map<String, Object> resultsAsMap) {
        if (resultsAsMap != null && !resultsAsMap.isEmpty()) {
            Map<String, Object> hitResults = (Map<String, Object>) resultsAsMap.getOrDefault(HITS, Collections.emptyMap());
            return (List<Map<String, Object>>) hitResults.getOrDefault(HITS, Collections.emptyList());
        }
        return Collections.emptyList();
    }

    public MultiSearchResult executeMultiSearch(List<SearchSourceBuilder> searchBuilderList) {
        return executeMultiSearch(searchBuilderList, DEFAULT_ES_TRANSACTION_TRACKING_INDEX);
    }

    public MultiSearchResult executeMultiSearch(List<SearchSourceBuilder> searchBuilderList, String index) {
        try {
            List<Search> searches = searchBuilderList
                    .stream()
                    .map(searchSourceBuilder -> {
                        return new Search.Builder(searchSourceBuilder.toString())
                                .addIndex(index)
                                .build();
                    })
                    .collect(Collectors.toList());
            searches.forEach(search -> {log.debug("Multi Search request = {}",  searches);});
            MultiSearch multiSearch = new MultiSearch.Builder(searches).build();
            return jestClient.execute(multiSearch);
        } catch (IOException e) {
            throw new RuntimeException("Error while invoking Elastic Search", e);
        }
    }

    public <T> T getResultAsMap(String sourceString, TypeReference<T> typeReference) {
        return (Strings.isNullOrEmpty(sourceString))
                ? null
                : Json.fromJsonArrayString(sourceString, typeReference);
    }
}
