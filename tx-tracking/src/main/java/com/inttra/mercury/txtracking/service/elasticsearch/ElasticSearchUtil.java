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
import org.apache.logging.log4j.util.Strings;
import org.apache.lucene.queryparser.xml.builders.BooleanQueryBuilder;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.MatchPhraseQueryBuilder;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.query.RangeQueryBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;

import jakarta.inject.Inject;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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

    public static BoolQueryBuilder createComponentQuery(String elasticSearchName, String ... componentNames) {
        BoolQueryBuilder componentQuery = new BoolQueryBuilder();
        for (String componentName : componentNames) {
            if (Strings.isNotBlank(componentName)) {
                if (componentName.equalsIgnoreCase("distributor")) {
                    // For distributor, add must clause with extra conditions
                    BoolQueryBuilder distributorMust = new BoolQueryBuilder();
                    distributorMust.must(QueryBuilders.matchPhraseQuery(elasticSearchName, "distributor"));
                    distributorMust.must(QueryBuilders.matchPhraseQuery("eventContent.projections.contextCode", "publishContainerEvent"));
                    distributorMust.must(QueryBuilders.matchPhraseQuery("eventContent.component", "ce-transformer"));
                    componentQuery.should(distributorMust);
                } else {
                    componentQuery.should(QueryBuilders.matchPhraseQuery(elasticSearchName, componentName));
                }
            }
        }
        componentQuery.minimumShouldMatch(1);
        return componentQuery;
    }

    public static RangeQueryBuilder createDateRangeQuery(String elasticSearchName, String startDateTime, String endDateTime) {
        return QueryBuilders
                .rangeQuery(elasticSearchName)
                .gte(startDateTime)
                .to(endDateTime);
    }

    public static BoolQueryBuilder createMultiMatchPhraseQuery(String  elasticSearchName, List<String> searchValues) {
        if (Strings.isNotBlank(elasticSearchName) && searchValues != null && searchValues.size() > 0) {
            BoolQueryBuilder queryBuilder = new BoolQueryBuilder();
            searchValues
                    .stream()
                    .filter(Strings::isNotBlank)
                    .forEach(value -> queryBuilder.should(QueryBuilders.matchPhraseQuery(elasticSearchName, value)));
            if (queryBuilder.should().size() > 0) {
                queryBuilder.minimumShouldMatch(1);
                return queryBuilder;
            }
        }
        return null;
    }

    public static MatchPhraseQueryBuilder createSingleMatchPhraseQuery(String  elasticSearchName, List<String> searchValues) {
        if (Strings.isNotBlank(elasticSearchName) && searchValues != null && searchValues.size() > 0) {
            String firstNonBlankValue = searchValues
                    .stream()
                    .filter(Strings::isNotBlank)
                    .findFirst()
                    .orElse(null);
            if (firstNonBlankValue != null) {
                return QueryBuilders.matchPhraseQuery(elasticSearchName, firstNonBlankValue);
            }
        }
        return null;
    }

    public static SearchSourceBuilder createSearchSourceBuilder(QueryBuilder  query, String sortField, SortOrder sortOrder) {
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.from(0);
        searchSourceBuilder.size(5000);
        searchSourceBuilder.query(query);
        String[] includeFields = Arrays.stream(ContainerEventModuleSearch.ES_FIELDS.values())
                                        .map(ContainerEventModuleSearch.ES_FIELDS::getField)
                                        .collect(Collectors.toSet()).toArray(String[]::new);
        searchSourceBuilder.fetchSource(includeFields, null);
        if (Strings.isNotBlank(sortField) && sortOrder != null) {
            searchSourceBuilder.sort(sortField, sortOrder);
        }
        return searchSourceBuilder;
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
            MultiSearch multiSearch = new MultiSearch.Builder(searches).build();
            return jestClient.execute(multiSearch);
        } catch (IOException e) {
            throw new RuntimeException("Error while invoking Elastic Search", e);
        }
    }

    public <T> T getResultAsMap(String sourceString, TypeReference<T> typeReference) {
        return (Strings.isBlank(sourceString))
                ? null
                : Json.fromJsonArrayString(sourceString, typeReference);
    }
}
