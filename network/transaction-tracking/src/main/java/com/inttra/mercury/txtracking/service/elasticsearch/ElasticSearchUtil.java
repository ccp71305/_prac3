package com.inttra.mercury.txtracking.service.elasticsearch;

import com.fasterxml.jackson.core.type.TypeReference;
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
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Slf4j
public class ElasticSearchUtil {
    public static final TypeReference<Map<String, List<Map<String, Object>>>> MULTI_SEARCH_RESULT_TYPE = new TypeReference<Map<String, List<Map<String, Object>>>>() {};
    public static final TypeReference<Map<String, Object>> SINGLE_SEARCH_RESULT_TYPE = new TypeReference<Map<String, Object>>() {};
    public static final String HITS = "hits";
    public static final String SOURCE = "_source";
    private final JestClient jestClient;

    @Inject
    public ElasticSearchUtil(JestClient jestClient) {
        this.jestClient = jestClient;
    }


    public SearchResult executeSearch(SearchSourceBuilder searchSourceBuilder, String index) {
        try {
            Search search = new Search.Builder(searchSourceBuilder.toString())
                    .addIndex(index)
                    .build();
            return jestClient.execute(search);
        } catch (IOException e) {
            throw new RuntimeException("Error while invoking Elastic Search", e);
        }
    }

    public List<Map<String, Object>> getHitsFromJson(SearchResult searchResult) {
        if (searchResult != null &&
                searchResult.getResponseCode() == 200 &&
                StringUtils.isNotBlank(searchResult.getJsonString())) {
            Map<String, Object> resultsAsMap = Json.fromJsonArrayString(searchResult.getJsonString(), SINGLE_SEARCH_RESULT_TYPE);
            if (resultsAsMap != null && !resultsAsMap.isEmpty()) {
                Map<String, Object> hitResults = (Map<String, Object>) resultsAsMap.getOrDefault(HITS, Collections.emptyMap());
                return (List<Map<String, Object>>) hitResults.getOrDefault(HITS, Collections.emptyList());
            }
        }
        return Collections.emptyList();
    }

    public MultiSearchResult executeMultiSearch(List<Search> searches) {
        try {
            MultiSearch multiSearch = new MultiSearch.Builder(searches).build();
            return jestClient.execute(multiSearch);
        } catch (IOException e) {
            throw new RuntimeException("Error while invoking Elastic Search", e);
        }
    }

}
