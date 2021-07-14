package com.inttra.mercury.visibility.common.processor.matcher;

import com.inttra.mercury.visibility.common.processor.matcher.model.ElasticsearchTypeName;
import com.inttra.mercury.visibility.common.processor.matcher.model.ReferenceQuery;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public class ReferenceQueryBuilder {
    private Set<ReferenceQuery> referenceQueries;
    private boolean addedReference = false;

    public ReferenceQueryBuilder() {
        referenceQueries = Arrays.stream(ElasticsearchTypeName.values())
                .map(ReferenceQuery::new)
                .collect(Collectors.toSet());
    }

    public void addCarrierRef(String value) {
        addedReference = true;
        referenceQueries.forEach(referenceQuery -> {
            referenceQuery.addCarrierRef(value);
        });
    }

    public void addBillOfLadingRef(String value) {
        addedReference = true;
        referenceQueries.forEach(referenceQuery -> {
            referenceQuery.addBillOfLadingRef(value);
        });
    }

    public BoolQueryBuilder buildSearchQuery(String carrierId) {
        BoolQueryBuilder searchQuery = QueryBuilders.boolQuery();
        referenceQueries.forEach(referenceQuery -> {
            searchQuery.should(referenceQuery.getReferenceQuery(carrierId));
        });
        return searchQuery;
    }

    public boolean hasReferences() {
        return addedReference;
    }
}

