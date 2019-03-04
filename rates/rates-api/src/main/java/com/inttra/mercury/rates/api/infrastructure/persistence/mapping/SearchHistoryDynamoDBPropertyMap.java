package com.inttra.mercury.rates.api.infrastructure.persistence.mapping;

import com.inttra.mercury.rates.api.domain.model.SearchHistory;
import com.inttra.mercury.rates.api.infrastructure.persistence.SearchHistoryKeyFactory;
import com.inttra.mercury.rates.api.infrastructure.persistence.model.SearchHistoryDynamoDB;
import org.modelmapper.PropertyMap;

public class SearchHistoryDynamoDBPropertyMap extends PropertyMap<SearchHistory, SearchHistoryDynamoDB> {
    private final SearchHistoryKeyFactory searchHistoryKeyFactory;

    SearchHistoryDynamoDBPropertyMap(SearchHistoryKeyFactory searchHistoryKeyFactory) {
        this.searchHistoryKeyFactory = searchHistoryKeyFactory;
    }

    @Override
    protected void configure() {
        using(context -> {
            SearchHistory source = (SearchHistory) context.getSource();
            return searchHistoryKeyFactory.createHashKey(source);
        }).map(source, destination.getHashKey());
    }
}
