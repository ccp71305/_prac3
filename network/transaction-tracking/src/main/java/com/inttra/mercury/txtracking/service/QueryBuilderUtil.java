package com.inttra.mercury.txtracking.service;

import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.MatchQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.query.RangeQueryBuilder;

public class QueryBuilderUtil {

    public static BoolQueryBuilder addToQuery(BoolQueryBuilder queryBuilder, String fieldName, String value) {
        BoolQueryBuilder qBuilder = queryBuilder;
        if (value != null) {
            MatchQueryBuilder queryPickupFileName = QueryBuilders
                    .matchQuery(fieldName, value);
            qBuilder = queryBuilder.must(queryPickupFileName);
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
}
