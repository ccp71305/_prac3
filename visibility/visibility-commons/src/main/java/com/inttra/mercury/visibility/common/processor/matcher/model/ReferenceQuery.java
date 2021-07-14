package com.inttra.mercury.visibility.common.processor.matcher.model;

import com.google.common.base.Strings;
import com.inttra.mercury.visibility.common.model.containerEvent.ReferenceType;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.MatchPhraseQueryBuilder;
import org.elasticsearch.index.query.MatchQueryBuilder;
import org.elasticsearch.index.query.Operator;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.query.RangeQueryBuilder;

public class ReferenceQuery {
    private static final int DATE_RANGE_IN_DAYS = 400;
    private final ElasticsearchFields elasticsearchFields;
    private final BoolQueryBuilder referenceBoolQuery;

    public ReferenceQuery(ElasticsearchTypeName elasticsearchTypeName) {
        elasticsearchFields = ElasticsearchFields.getFields(elasticsearchTypeName);
        referenceBoolQuery = new BoolQueryBuilder();
    }

    public void addCarrierRef(String value) {
        if (!Strings.isNullOrEmpty(value)) {
            referenceBoolQuery.should(createMatchPhraseQuery(elasticsearchFields.getReference(ReferenceType.CarrierBookingReference), value));
        }
    }

    public void addBillOfLadingRef(String value) {
        if (!Strings.isNullOrEmpty(value)) {
            referenceBoolQuery.should(createMatchPhraseQuery(elasticsearchFields.getReference(ReferenceType.BillOfLadingNumber), value));
        }
    }

    @Deprecated
    private MatchQueryBuilder createMatchQuery(String fieldName, String value, Operator operator) {
        return QueryBuilders
                .matchQuery(fieldName, value)
                .operator(operator);
    }

    private MatchPhraseQueryBuilder createMatchPhraseQuery(String fieldName, String value) {
        return QueryBuilders
                .matchPhraseQuery(fieldName, value);
    }

    private RangeQueryBuilder createRangeQuery() {
        return QueryBuilders
                .rangeQuery(elasticsearchFields.getLastModifiedDate())
                .gte("now-" + DATE_RANGE_IN_DAYS + "d/d")
                .to("now/d");
    }

    public BoolQueryBuilder getReferenceQuery(String carrierId) {
        if (Strings.isNullOrEmpty(carrierId)) {
            throw new IllegalArgumentException("Carrier ID is required");
        }
        BoolQueryBuilder finalBoolQuery = new BoolQueryBuilder();
        finalBoolQuery.must(createRangeQuery());
        finalBoolQuery.must(createMatchPhraseQuery(elasticsearchFields.getCarrierId(), carrierId));
        if (referenceBoolQuery.hasClauses()) {
            finalBoolQuery.must(referenceBoolQuery);
        }
        return finalBoolQuery;
    }

}
