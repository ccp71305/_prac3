package com.inttra.mercury.txtracking.service;

import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.MatchQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.query.RangeQueryBuilder;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class QueryBuilderUtilTest {

    // ==================== addToQuery Tests ====================

    @Test
    public void testAddToQuery_withNullValue() {
        // given
        BoolQueryBuilder queryBuilder = QueryBuilders.boolQuery();
        String fieldName = "testField";
        String value = null;

        // when
        BoolQueryBuilder result = QueryBuilderUtil.addToQuery(queryBuilder, fieldName, value);

        // then
        assertThat(result).isNotNull();
        assertThat(result.must()).isEmpty();
        assertThat(result.mustNot()).isEmpty();
    }

    @Test
    public void testAddToQuery_withRegularValue() {
        // given
        BoolQueryBuilder queryBuilder = QueryBuilders.boolQuery();
        String fieldName = "status";
        String value = "completed";

        // when
        BoolQueryBuilder result = QueryBuilderUtil.addToQuery(queryBuilder, fieldName, value);

        // then
        assertThat(result).isNotNull();
        assertThat(result.must()).hasSize(1);
        assertThat(result.must().get(0)).isInstanceOf(MatchQueryBuilder.class);
    }

    @Test
    public void testAddToQuery_withNotPrefix() {
        // given
        BoolQueryBuilder queryBuilder = QueryBuilders.boolQuery();
        String fieldName = "status";
        String value = "not|failed";

        // when
        BoolQueryBuilder result = QueryBuilderUtil.addToQuery(queryBuilder, fieldName, value);

        // then
        assertThat(result).isNotNull();
        assertThat(result.mustNot()).hasSize(1);
        assertThat(result.mustNot().get(0)).isInstanceOf(MatchQueryBuilder.class);
    }

    @Test
    public void testAddToQuery_withNotPrefixAtStart() {
        // given
        BoolQueryBuilder queryBuilder = QueryBuilders.boolQuery();
        String fieldName = "component";
        String value = "not|ce-transformer";

        // when
        BoolQueryBuilder result = QueryBuilderUtil.addToQuery(queryBuilder, fieldName, value);

        // then
        assertThat(result).isNotNull();
        assertThat(result.mustNot()).hasSize(1);
        assertThat(result.must()).isEmpty();
    }

    @Test
    public void testAddToQuery_withNotPrefixButNotAtStart() {
        // given
        BoolQueryBuilder queryBuilder = QueryBuilders.boolQuery();
        String fieldName = "description";
        String value = "This is not|something"; // "not|" is in the middle

        // when
        BoolQueryBuilder result = QueryBuilderUtil.addToQuery(queryBuilder, fieldName, value);

        // then
        // If "not|" is found anywhere in the string, it should be treated as negation
        assertThat(result).isNotNull();
        assertThat(result.mustNot()).hasSize(1);
    }

    @Test
    public void testAddToQuery_withEmptyString() {
        // given
        BoolQueryBuilder queryBuilder = QueryBuilders.boolQuery();
        String fieldName = "field";
        String value = "";

        // when
        BoolQueryBuilder result = QueryBuilderUtil.addToQuery(queryBuilder, fieldName, value);

        // then
        assertThat(result).isNotNull();
        assertThat(result.must()).hasSize(1);
    }

    @Test
    public void testAddToQuery_multipleCallsChained() {
        // given
        BoolQueryBuilder queryBuilder = QueryBuilders.boolQuery();

        // when
        BoolQueryBuilder result = QueryBuilderUtil.addToQuery(queryBuilder, "field1", "value1");
        result = QueryBuilderUtil.addToQuery(result, "field2", "value2");
        result = QueryBuilderUtil.addToQuery(result, "field3", "not|value3");

        // then
        assertThat(result.must()).hasSize(2);
        assertThat(result.mustNot()).hasSize(1);
    }

    // ==================== addDateRange Tests ====================

    @Test
    public void testAddDateRange_withBothDates() {
        // given
        BoolQueryBuilder queryBuilder = QueryBuilders.boolQuery();
        String fieldName = "timestamp";
        String fromDate = "2023-01-01";
        String toDate = "2023-12-31";

        // when
        BoolQueryBuilder result = QueryBuilderUtil.addDateRange(queryBuilder, fieldName, fromDate, toDate);

        // then
        assertThat(result).isNotNull();
        assertThat(result.must()).hasSize(1);
        assertThat(result.must().get(0)).isInstanceOf(RangeQueryBuilder.class);
        RangeQueryBuilder rangeQuery = (RangeQueryBuilder) result.must().get(0);
        assertThat(rangeQuery.fieldName()).isEqualTo(fieldName);
    }

    @Test
    public void testAddDateRange_withOnlyFromDate() {
        // given
        BoolQueryBuilder queryBuilder = QueryBuilders.boolQuery();
        String fieldName = "startDate";
        String fromDate = "2023-01-01";
        String toDate = null;

        // when
        BoolQueryBuilder result = QueryBuilderUtil.addDateRange(queryBuilder, fieldName, fromDate, toDate);

        // then
        assertThat(result).isNotNull();
        assertThat(result.must()).hasSize(1);
        assertThat(result.must().get(0)).isInstanceOf(RangeQueryBuilder.class);
    }

    @Test
    public void testAddDateRange_withOnlyToDate() {
        // given
        BoolQueryBuilder queryBuilder = QueryBuilders.boolQuery();
        String fieldName = "endDate";
        String fromDate = null;
        String toDate = "2023-12-31";

        // when
        BoolQueryBuilder result = QueryBuilderUtil.addDateRange(queryBuilder, fieldName, fromDate, toDate);

        // then
        assertThat(result).isNotNull();
        assertThat(result.must()).hasSize(1);
        assertThat(result.must().get(0)).isInstanceOf(RangeQueryBuilder.class);
    }

    @Test
    public void testAddDateRange_withBothDatesNull() {
        // given
        BoolQueryBuilder queryBuilder = QueryBuilders.boolQuery();
        String fieldName = "date";
        String fromDate = null;
        String toDate = null;

        // when
        BoolQueryBuilder result = QueryBuilderUtil.addDateRange(queryBuilder, fieldName, fromDate, toDate);

        // then
        assertThat(result).isNotNull();
        assertThat(result.must()).isEmpty();
    }

    @Test
    public void testAddDateRange_multipleCalls() {
        // given
        BoolQueryBuilder queryBuilder = QueryBuilders.boolQuery();

        // when
        BoolQueryBuilder result = QueryBuilderUtil.addDateRange(queryBuilder, "startDate", "2023-01-01", null);
        result = QueryBuilderUtil.addDateRange(result, "endDate", null, "2023-12-31");

        // then
        assertThat(result.must()).hasSize(2);
    }

    // ==================== addMultiValueToQuery Tests ====================

    @Test
    public void testAddMultiValueToQuery_withSingleValue() {
        // given
        BoolQueryBuilder queryBuilder = QueryBuilders.boolQuery();
        String fieldName = "status";
        String value = "completed";

        // when
        BoolQueryBuilder result = QueryBuilderUtil.addMultiValueToQuery(queryBuilder, fieldName, value);

        // then
        assertThat(result).isNotNull();
        assertThat(result.must()).hasSize(1);
        assertThat(result.must().get(0)).isInstanceOf(MatchQueryBuilder.class);
    }

    @Test
    public void testAddMultiValueToQuery_withMultipleValues() {
        // given
        BoolQueryBuilder queryBuilder = QueryBuilders.boolQuery();
        String fieldName = "status";
        String value = "completed;pending;failed";

        // when
        BoolQueryBuilder result = QueryBuilderUtil.addMultiValueToQuery(queryBuilder, fieldName, value);

        // then
        assertThat(result).isNotNull();
        assertThat(result.must()).hasSize(1);
        assertThat(result.must().get(0)).isInstanceOf(BoolQueryBuilder.class);
        BoolQueryBuilder innerQuery = (BoolQueryBuilder) result.must().get(0);
        assertThat(innerQuery.should()).hasSize(3);
    }

    @Test
    public void testAddMultiValueToQuery_withEmptyValue() {
        // given
        BoolQueryBuilder queryBuilder = QueryBuilders.boolQuery();
        String fieldName = "field";
        String value = "";

        // when
        BoolQueryBuilder result = QueryBuilderUtil.addMultiValueToQuery(queryBuilder, fieldName, value);

        // then
        assertThat(result).isNotNull();
        assertThat(result.must()).hasSize(1);
    }

    @Test(expected = NullPointerException.class)
    public void testAddMultiValueToQuery_withNullValue_throwsNPE() {
        // given
        BoolQueryBuilder queryBuilder = QueryBuilders.boolQuery();
        String fieldName = "field";
        String value = null;

        // when - should throw NPE since the method doesn't handle null
        QueryBuilderUtil.addMultiValueToQuery(queryBuilder, fieldName, value);
    }

    @Test
    public void testAddMultiValueToQuery_withTrailingDelimiter() {
        // given
        BoolQueryBuilder queryBuilder = QueryBuilders.boolQuery();
        String fieldName = "status";
        String value = "completed;pending;";

        // when
        BoolQueryBuilder result = QueryBuilderUtil.addMultiValueToQuery(queryBuilder, fieldName, value);

        // then
        assertThat(result).isNotNull();
        assertThat(result.must()).hasSize(1);
        // Java's split() doesn't create empty trailing elements, so splits into 2 parts
        BoolQueryBuilder innerQuery = (BoolQueryBuilder) result.must().get(0);
        assertThat(innerQuery.should()).hasSize(2);
    }

    // ==================== Constants Tests ====================

    @Test
    public void testConstants() {
        // verify the constants are defined correctly
        assertThat(QueryBuilderUtil.NOT_PREFIX).isEqualTo("not|");
        assertThat(QueryBuilderUtil.DELIMITER).isEqualTo(";");
    }

    // ==================== Edge Cases and Integration Tests ====================

    @Test
    public void testAddToQuery_withValueContainingOnlyNotPrefix() {
        // given
        BoolQueryBuilder queryBuilder = QueryBuilders.boolQuery();
        String fieldName = "field";
        String value = "not|";

        // when
        BoolQueryBuilder result = QueryBuilderUtil.addToQuery(queryBuilder, fieldName, value);

        // then
        assertThat(result).isNotNull();
        assertThat(result.mustNot()).hasSize(1);
    }

    @Test
    public void testComplexQueryBuildingScenario() {
        // given
        BoolQueryBuilder queryBuilder = QueryBuilders.boolQuery();

        // when - build complex query
        queryBuilder = QueryBuilderUtil.addToQuery(queryBuilder, "workflowId", "WF123");
        queryBuilder = QueryBuilderUtil.addToQuery(queryBuilder, "excludeStatus", "not|failed");
        queryBuilder = QueryBuilderUtil.addDateRange(queryBuilder, "startTimestamp", "2023-01-01", "2023-12-31");
        queryBuilder = QueryBuilderUtil.addMultiValueToQuery(queryBuilder, "component", "booking;shipment;bill-of-lading");

        // then
        assertThat(queryBuilder.must()).hasSize(3); // workflowId, dateRange, multiValue
        assertThat(queryBuilder.mustNot()).hasSize(1); // excludeStatus
    }
}

