package com.inttra.mercury.rates.api.infrastructure.persistence.mapping;

import com.inttra.mercury.rates.api.domain.model.SearchHistory;
import com.inttra.mercury.rates.api.domain.model.SearchQuery;
import com.inttra.mercury.rates.api.infrastructure.persistence.model.SearchHistoryDynamoDB;
import com.inttra.mercury.rates.api.infrastructure.persistence.model.SearchHistoryQueryDynamoDB;
import com.inttra.mercury.rates.api.infrastructure.utils.DateTimeUtils;
import org.modelmapper.Converter;
import org.modelmapper.spi.MappingContext;

import java.util.LinkedList;

import static java.util.stream.Collectors.toList;

public class SearchHistoryConverter implements Converter<SearchHistoryDynamoDB, SearchHistory> {
    @Override
    public SearchHistory convert(MappingContext<SearchHistoryDynamoDB, SearchHistory> context) {
        SearchHistoryDynamoDB source = context.getSource();
        return new SearchHistory(
                source.getGlobalParticipantId(),
                source.getUserId(),
                source.getVersion(),
                new LinkedList<>(source.getQueries().stream().map(this::searchHistoryQuery).collect(toList()))
        );
    }

    private SearchQuery searchHistoryQuery(SearchHistoryQueryDynamoDB source) {
        return new SearchQuery(
                source.getOrigin(),
                source.getDestination(),
                source.getEffectiveFrom(),
                source.getEffectiveUntil(),
                source.getTimeOfSearch(),
                amountOfWeeksOut(source)
        );
    }

    private Integer amountOfWeeksOut(SearchHistoryQueryDynamoDB source) {
        Integer amountOfWeeksOut = source.getAmountOfWeeksOut();
        return amountOfWeeksOut != null
                ? amountOfWeeksOut
                : DateTimeUtils.amountOfWeeksBetween(source.getEffectiveFrom(), source.getEffectiveUntil());
    }
}
