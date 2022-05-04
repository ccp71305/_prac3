package com.inttra.mercury.txtracking.service.elasticsearch;

import io.searchbox.client.JestClient;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.MatchPhraseQueryBuilder;
import org.elasticsearch.index.query.QueryBuilder;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.List;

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
}
