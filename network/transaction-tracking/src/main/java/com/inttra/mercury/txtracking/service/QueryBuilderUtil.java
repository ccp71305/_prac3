package com.inttra.mercury.txtracking.service;

import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.MatchQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.query.RangeQueryBuilder;


@Slf4j
public class QueryBuilderUtil {

    public static final String NOT_PREFIX = "not|";
    public static final String DELIMITER = ";";

    public static BoolQueryBuilder addToQuery(BoolQueryBuilder queryBuilder, String fieldName, String value) {
        BoolQueryBuilder qBuilder = queryBuilder;
        if (value != null) {
            int negIndex = value.indexOf(NOT_PREFIX); 
            
            if (negIndex == -1) {
                MatchQueryBuilder queryPickupFieldName = QueryBuilders
                        .matchQuery(fieldName, value);
                qBuilder = queryBuilder.must(queryPickupFieldName);
            } else {
                value = value.substring(negIndex+NOT_PREFIX.length());
                MatchQueryBuilder queryPickupFieldName = QueryBuilders
                        .matchQuery(fieldName, value);
                qBuilder = queryBuilder.mustNot(queryPickupFieldName);
            }
        }
        return qBuilder;
    }

    public static BoolQueryBuilder addDateRange(BoolQueryBuilder queryBuilder, String fieldName, String fromDate, String toDate) {
        BoolQueryBuilder qBuilder = queryBuilder;
        if (fromDate != null && toDate != null) {
            RangeQueryBuilder queryDateRange = QueryBuilders
                    .rangeQuery(fieldName)
                    .gte(fromDate)
                    .lte(toDate);
            qBuilder = queryBuilder.must(queryDateRange);
        } else if (fromDate != null) {
            RangeQueryBuilder queryDateRange = QueryBuilders
                    .rangeQuery(fieldName)
                    .gte(fromDate);
            qBuilder = queryBuilder.must(queryDateRange);
        } else if (toDate != null) {
            RangeQueryBuilder queryDateRange = QueryBuilders
                    .rangeQuery(fieldName)
                    .lte(toDate);
            qBuilder = queryBuilder.must(queryDateRange);
        }
        return qBuilder;
    }


    public static BoolQueryBuilder addMultiValueToQuery(BoolQueryBuilder queryBuilder, String fieldName, String value) {
        String[] multiValues = value.split(DELIMITER);
        if (multiValues.length > 1) {
            BoolQueryBuilder queryBuilderShould = QueryBuilders.boolQuery();
            for (String multiValue : multiValues) {
                MatchQueryBuilder queryPickupFieldName = QueryBuilders.matchQuery(fieldName, multiValue.trim());
                queryBuilderShould = queryBuilderShould.should(queryPickupFieldName);
                queryBuilder.must(queryBuilderShould);
            }
        } else {
            queryBuilder = addToQuery(queryBuilder, fieldName, value);
        }
        return queryBuilder;
    }
}
