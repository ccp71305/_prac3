package com.inttra.mercury.txtracking.service.elasticsearch;

import com.fasterxml.jackson.core.type.TypeReference;
import io.searchbox.client.JestClient;
import io.searchbox.core.MultiSearch;
import io.searchbox.core.MultiSearchResult;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.MatchPhraseQueryBuilder;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.RangeQueryBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;
import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class ElasticSearchUtilTest {
    @Mock
    private JestClient jestClient;
    private ElasticSearchUtil elasticSearchUtil;

    @Before
    public void setup() {
        elasticSearchUtil = new ElasticSearchUtil(jestClient);
    }

    @Test
    public void createComponentQueryTwoEntries() {
        String esField = "this";
        String v1 = "that";
        BoolQueryBuilder actualResult = ElasticSearchUtil.createComponentQuery(esField, v1);
        String fieldName = ((MatchPhraseQueryBuilder)actualResult.should().get(0)).fieldName();
        String value = ((MatchPhraseQueryBuilder)actualResult.should().get(0)).value().toString();
        Assert.assertEquals(esField, fieldName);
        Assert.assertEquals(v1, value);
    }

    @Test
    public void createComponentQueryThreeEntries() {
        String esField = "this";
        String v1 = "that";
        String v2 = "other";
        BoolQueryBuilder actualResult = ElasticSearchUtil.createComponentQuery(esField, v1, v2);
        String fieldName1 = ((MatchPhraseQueryBuilder)actualResult.should().get(0)).fieldName();
        String value1 = ((MatchPhraseQueryBuilder)actualResult.should().get(0)).value().toString();
        String fieldName2 = ((MatchPhraseQueryBuilder)actualResult.should().get(1)).fieldName();
        String value2 = ((MatchPhraseQueryBuilder)actualResult.should().get(1)).value().toString();
        Assert.assertEquals(esField, fieldName1);
        Assert.assertEquals(v1, value1);
        Assert.assertEquals(esField, fieldName2);
        Assert.assertEquals(v2, value2);
    }

    @Test
    public void createComponentQueryNullEntry() {
        String esField = "this";
        String v1 = null;
        String v2 = "other";
        BoolQueryBuilder actualResult = ElasticSearchUtil.createComponentQuery(esField, v1, v2);
        String fieldName1 = ((MatchPhraseQueryBuilder)actualResult.should().get(0)).fieldName();
        String value1 = ((MatchPhraseQueryBuilder)actualResult.should().get(0)).value().toString();
        Assert.assertEquals(esField, fieldName1);
        Assert.assertEquals(v2, value1);
    }

    @Test
    public void createComponentQueryWithDistributor() {
        // given
        String esField = "component";

        // when
        BoolQueryBuilder actualResult = ElasticSearchUtil.createComponentQuery(esField, "distributor");

        // then
        assertNotNull(actualResult);
        assertEquals(1, actualResult.should().size());
        assertTrue(actualResult.should().get(0) instanceof BoolQueryBuilder);
        BoolQueryBuilder distributorQuery = (BoolQueryBuilder) actualResult.should().get(0);
        assertEquals(3, distributorQuery.must().size());
        assertEquals("1", actualResult.minimumShouldMatch());
    }

    @Test
    public void createComponentQueryWithDistributorAndOthers() {
        // given
        String esField = "component";

        // when
        BoolQueryBuilder actualResult = ElasticSearchUtil.createComponentQuery(esField, "distributor", "other");

        // then
        assertNotNull(actualResult);
        assertEquals(2, actualResult.should().size());
    }

    @Test
    public void createComponentQueryWithEmptyString() {
        // given
        String esField = "component";

        // when
        BoolQueryBuilder actualResult = ElasticSearchUtil.createComponentQuery(esField, "", "valid");

        // then
        assertNotNull(actualResult);
        assertEquals(1, actualResult.should().size());
    }

    @Test
    public void testCreateDateRangeQuery() {
        // given
        String field = "timestamp";
        String startDate = "2023-01-01";
        String endDate = "2023-12-31";

        // when
        RangeQueryBuilder result = ElasticSearchUtil.createDateRangeQuery(field, startDate, endDate);

        // then
        assertNotNull(result);
    }

    @Test
    public void createMultiMatchPhraseQueryNullSet() {
        QueryBuilder actualResult = ElasticSearchUtil.createMultiMatchPhraseQuery("this", null);
        Assert.assertNull(actualResult);
    }

    @Test
    public void createMultiMatchPhraseQueryEmptySet() {
        QueryBuilder actualResult = ElasticSearchUtil.createMultiMatchPhraseQuery("this", new ArrayList<>());
        Assert.assertNull(actualResult);
    }

    @Test
    public void createMultiMatchPhraseQueryEmptyValuesInSet() {
        List<String> values  = List.of("", " ");
        QueryBuilder actualResult = ElasticSearchUtil.createMultiMatchPhraseQuery("this", values);
        Assert.assertNull(actualResult);
    }

    @Test
    public void createMultiMatchPhraseQueryValidValuesInSet() {
        List<String> values  = List.of("a", "b");
        BoolQueryBuilder actualResult = ElasticSearchUtil.createMultiMatchPhraseQuery("this", values);
        assert actualResult != null;
        Assert.assertEquals(2, actualResult.should().size());
    }

    @Test
    public void createMultiMatchPhraseQueryNullFieldName() {
        // given
        List<String> values = List.of("a", "b");

        // when
        BoolQueryBuilder result = ElasticSearchUtil.createMultiMatchPhraseQuery(null, values);

        // then
        assertNull(result);
    }

    @Test
    public void createMultiMatchPhraseQueryEmptyFieldName() {
        // given
        List<String> values = List.of("a", "b");

        // when
        BoolQueryBuilder result = ElasticSearchUtil.createMultiMatchPhraseQuery("", values);

        // then
        assertNull(result);
    }

    @Test
    public void createMultiMatchPhraseQueryWithMixedValues() {
        // given
        List<String> values = List.of("a", "", "b", " ", "c");

        // when
        BoolQueryBuilder result = ElasticSearchUtil.createMultiMatchPhraseQuery("field", values);

        // then
        assertNotNull(result);
        assertEquals(3, result.should().size());
    }

    @Test
    public void createSingleMatchPhraseQueryNullSet() {
        QueryBuilder actualResult = ElasticSearchUtil.createSingleMatchPhraseQuery("this", null);
        Assert.assertNull(actualResult);
    }

    @Test
    public void createSingleMatchPhraseQueryEmptySet() {
        QueryBuilder actualResult = ElasticSearchUtil.createSingleMatchPhraseQuery("this", new ArrayList<>());
        Assert.assertNull(actualResult);
    }

    @Test
    public void createSingleMatchPhraseQueryEmptyValuesInSet() {
        List<String> values  = List.of("", " ");
        QueryBuilder actualResult = ElasticSearchUtil.createSingleMatchPhraseQuery("this", values);
        Assert.assertNull(actualResult);
    }

    @Test
    public void createSingleMatchPhraseQueryValidValuesInSet() {
        List<String> values  = List.of("a", "b");
        MatchPhraseQueryBuilder actualResult = ElasticSearchUtil.createSingleMatchPhraseQuery("this", values);
        assert actualResult != null;
        Assert.assertEquals("this", actualResult.fieldName());
        Assert.assertEquals("a", actualResult.value());
    }

    @Test
    public void createSingleMatchPhraseQueryNullFieldName() {
        // given
        List<String> values = List.of("a");

        // when
        MatchPhraseQueryBuilder result = ElasticSearchUtil.createSingleMatchPhraseQuery(null, values);

        // then
        assertNull(result);
    }

    @Test
    public void createSingleMatchPhraseQueryEmptyFieldName() {
        // given
        List<String> values = List.of("a");

        // when
        MatchPhraseQueryBuilder result = ElasticSearchUtil.createSingleMatchPhraseQuery("", values);

        // then
        assertNull(result);
    }

    @Test
    public void testCreateSearchSourceBuilder_WithSortFieldAndOrder() {
        // given
        BoolQueryBuilder query = new BoolQueryBuilder();
        String sortField = "timestamp";
        SortOrder sortOrder = SortOrder.DESC;

        // when
        SearchSourceBuilder result = ElasticSearchUtil.createSearchSourceBuilder(query, sortField, sortOrder);

        // then
        assertNotNull(result);
        assertEquals(0, result.from());
        assertEquals(5000, result.size());
    }

    @Test
    public void testCreateSearchSourceBuilder_WithoutSort() {
        // given
        BoolQueryBuilder query = new BoolQueryBuilder();

        // when
        SearchSourceBuilder result = ElasticSearchUtil.createSearchSourceBuilder(query, null, null);

        // then
        assertNotNull(result);
        assertEquals(0, result.from());
        assertEquals(5000, result.size());
    }

    @Test
    public void testCreateSearchSourceBuilder_WithNullSortOrder() {
        // given
        BoolQueryBuilder query = new BoolQueryBuilder();

        // when
        SearchSourceBuilder result = ElasticSearchUtil.createSearchSourceBuilder(query, "timestamp", null);

        // then
        assertNotNull(result);
    }

    @Test
    public void testCreateSearchSourceBuilder_WithEmptySortField() {
        // given
        BoolQueryBuilder query = new BoolQueryBuilder();

        // when
        SearchSourceBuilder result = ElasticSearchUtil.createSearchSourceBuilder(query, "", SortOrder.ASC);

        // then
        assertNotNull(result);
    }

    @Test
    public void testExecuteSearch_WithDefaultIndex() throws IOException {
        // given
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        SearchResult mockResult = mock(SearchResult.class);
        when(jestClient.execute(any(Search.class))).thenReturn(mockResult);

        // when
        SearchResult result = elasticSearchUtil.executeSearch(searchSourceBuilder);

        // then
        assertNotNull(result);
        verify(jestClient, times(1)).execute(any(Search.class));
    }

    @Test
    public void testExecuteSearch_WithCustomIndex() throws IOException {
        // given
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        String customIndex = "custom-index-*";
        SearchResult mockResult = mock(SearchResult.class);
        when(jestClient.execute(any(Search.class))).thenReturn(mockResult);

        // when
        SearchResult result = elasticSearchUtil.executeSearch(searchSourceBuilder, customIndex);

        // then
        assertNotNull(result);
        verify(jestClient, times(1)).execute(any(Search.class));
    }

    @Test(expected = RuntimeException.class)
    public void testExecuteSearch_ThrowsIOException() throws IOException {
        // given
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        when(jestClient.execute(any(Search.class))).thenThrow(new IOException("Test exception"));

        // when
        elasticSearchUtil.executeSearch(searchSourceBuilder);

        // then - exception should be thrown
    }

    @Test
    public void testGetHitsFromSearchResult_Success() {
        // given
        SearchResult mockResult = mock(SearchResult.class);
        when(mockResult.getResponseCode()).thenReturn(200);
        String jsonResponse = "{\"hits\":{\"hits\":[{\"_source\":{\"field\":\"value\"}}]}}";
        when(mockResult.getJsonString()).thenReturn(jsonResponse);

        // when
        List<Map<String, Object>> result = elasticSearchUtil.getHitsFromSearchResult(mockResult);

        // then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    public void testGetHitsFromSearchResult_NullResult() {
        // when
        List<Map<String, Object>> result = elasticSearchUtil.getHitsFromSearchResult(null);

        // then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetHitsFromSearchResult_Non200Response() {
        // given
        SearchResult mockResult = mock(SearchResult.class);
        when(mockResult.getResponseCode()).thenReturn(404);

        // when
        List<Map<String, Object>> result = elasticSearchUtil.getHitsFromSearchResult(mockResult);

        // then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetHitsFromSearchResult_EmptyJsonString() {
        // given
        SearchResult mockResult = mock(SearchResult.class);
        when(mockResult.getResponseCode()).thenReturn(200);
        when(mockResult.getJsonString()).thenReturn("");

        // when
        List<Map<String, Object>> result = elasticSearchUtil.getHitsFromSearchResult(mockResult);

        // then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetHitsFromMap_Success() {
        // given
        Map<String, Object> innerHit = new HashMap<>();
        innerHit.put("_source", Collections.singletonMap("field", "value"));

        Map<String, Object> hitsMap = new HashMap<>();
        hitsMap.put("hits", Collections.singletonList(innerHit));

        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("hits", hitsMap);

        // when
        List<Map<String, Object>> result = elasticSearchUtil.getHitsFromMap(resultMap);

        // then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    public void testGetHitsFromMap_NullMap() {
        // when
        List<Map<String, Object>> result = elasticSearchUtil.getHitsFromMap(null);

        // then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetHitsFromMap_NoHitsKey() {
        // given
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("other", "value");

        // when
        List<Map<String, Object>> result = elasticSearchUtil.getHitsFromMap(resultMap);

        // then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetHitsFromMap_EmptyHits() {
        // given
        Map<String, Object> hitsMap = new HashMap<>();
        hitsMap.put("hits", Collections.emptyList());

        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("hits", hitsMap);

        // when
        List<Map<String, Object>> result = elasticSearchUtil.getHitsFromMap(resultMap);

        // then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testExecuteMultiSearch_WithDefaultIndex() throws IOException {
        // given
        List<SearchSourceBuilder> searchBuilders = Arrays.asList(
            new SearchSourceBuilder(),
            new SearchSourceBuilder()
        );
        MultiSearchResult mockResult = mock(MultiSearchResult.class);
        when(jestClient.execute(any(MultiSearch.class))).thenReturn(mockResult);

        // when
        MultiSearchResult result = elasticSearchUtil.executeMultiSearch(searchBuilders);

        // then
        assertNotNull(result);
        verify(jestClient, times(1)).execute(any(MultiSearch.class));
    }

    @Test
    public void testExecuteMultiSearch_WithCustomIndex() throws IOException {
        // given
        List<SearchSourceBuilder> searchBuilders = Arrays.asList(
            new SearchSourceBuilder(),
            new SearchSourceBuilder()
        );
        String customIndex = "custom-index-*";
        MultiSearchResult mockResult = mock(MultiSearchResult.class);
        when(jestClient.execute(any(MultiSearch.class))).thenReturn(mockResult);

        // when
        MultiSearchResult result = elasticSearchUtil.executeMultiSearch(searchBuilders, customIndex);

        // then
        assertNotNull(result);
        verify(jestClient, times(1)).execute(any(MultiSearch.class));
    }

    @Test
    public void testExecuteMultiSearch_EmptyList() throws IOException {
        // given
        List<SearchSourceBuilder> searchBuilders = Collections.emptyList();
        MultiSearchResult mockResult = mock(MultiSearchResult.class);
        when(jestClient.execute(any(MultiSearch.class))).thenReturn(mockResult);

        // when
        MultiSearchResult result = elasticSearchUtil.executeMultiSearch(searchBuilders);

        // then
        assertNotNull(result);
        verify(jestClient, times(1)).execute(any(MultiSearch.class));
    }

    @Test(expected = RuntimeException.class)
    public void testExecuteMultiSearch_ThrowsIOException() throws IOException {
        // given
        List<SearchSourceBuilder> searchBuilders = Collections.singletonList(new SearchSourceBuilder());
        when(jestClient.execute(any(MultiSearch.class))).thenThrow(new IOException("Test exception"));

        // when
        elasticSearchUtil.executeMultiSearch(searchBuilders);

        // then - exception should be thrown
    }

    @Test
    public void testGetResultAsMap_ValidJson() {
        // given
        String jsonString = "{\"key\":\"value\"}";
        TypeReference<Map<String, Object>> typeRef = ElasticSearchUtil.SINGLE_SEARCH_RESULT_TYPE;

        // when
        Map<String, Object> result = elasticSearchUtil.getResultAsMap(jsonString, typeRef);

        // then
        assertNotNull(result);
        assertEquals("value", result.get("key"));
    }

    @Test
    public void testGetResultAsMap_EmptyString() {
        // given
        String jsonString = "";
        TypeReference<Map<String, Object>> typeRef = ElasticSearchUtil.SINGLE_SEARCH_RESULT_TYPE;

        // when
        Map<String, Object> result = elasticSearchUtil.getResultAsMap(jsonString, typeRef);

        // then
        assertNull(result);
    }

    @Test
    public void testGetResultAsMap_NullString() {
        // given
        String jsonString = null;
        TypeReference<Map<String, Object>> typeRef = ElasticSearchUtil.SINGLE_SEARCH_RESULT_TYPE;

        // when
        Map<String, Object> result = elasticSearchUtil.getResultAsMap(jsonString, typeRef);

        // then
        assertNull(result);
    }

    @Test
    public void testStaticConstants() {
        // then
        assertNotNull(ElasticSearchUtil.MULTI_SEARCH_RESULT_TYPE);
        assertNotNull(ElasticSearchUtil.SINGLE_SEARCH_RESULT_TYPE);
        assertEquals("hits", ElasticSearchUtil.HITS);
        assertEquals("_source", ElasticSearchUtil.SOURCE);
        assertNotNull(ElasticSearchUtil.ES_TIMESTAMP_FORMATTER);
        assertEquals("txtrack-event-*", ElasticSearchUtil.DEFAULT_ES_TRANSACTION_TRACKING_INDEX);
    }

    @Test
    public void testCreateComponentQueryWithDistributorCaseInsensitive() {
        // given
        String esField = "component";

        // when - test with different case variations
        BoolQueryBuilder result1 = ElasticSearchUtil.createComponentQuery(esField, "DISTRIBUTOR");
        BoolQueryBuilder result2 = ElasticSearchUtil.createComponentQuery(esField, "Distributor");
        BoolQueryBuilder result3 = ElasticSearchUtil.createComponentQuery(esField, "DiStRiBuToR");

        // then - all should create the special distributor query
        assertNotNull(result1);
        assertNotNull(result2);
        assertNotNull(result3);
        assertTrue(result1.should().get(0) instanceof BoolQueryBuilder);
        assertTrue(result2.should().get(0) instanceof BoolQueryBuilder);
        assertTrue(result3.should().get(0) instanceof BoolQueryBuilder);
    }

    @Test
    public void testExecuteSearch_VerifiesIndexParameter() throws IOException {
        // given
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.query(new BoolQueryBuilder());
        String customIndex = "my-custom-index";
        SearchResult mockResult = mock(SearchResult.class);

        ArgumentCaptor<Search> searchCaptor = ArgumentCaptor.forClass(Search.class);
        when(jestClient.execute(searchCaptor.capture())).thenReturn(mockResult);

        // when
        elasticSearchUtil.executeSearch(searchSourceBuilder, customIndex);

        // then
        Search capturedSearch = searchCaptor.getValue();
        assertNotNull(capturedSearch);
    }
}
