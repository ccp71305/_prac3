package com.inttra.mercury.rates.api.application.events.ratessearched;

import com.google.common.eventbus.Subscribe;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.api.domain.model.SearchHistory;
import com.inttra.mercury.rates.api.domain.model.SearchHistoryRepository;
import com.inttra.mercury.rates.api.domain.model.SearchQuery;
import com.inttra.mercury.rates.api.domain.service.SearchQueryFactory;
import com.inttra.mercury.rates.api.infrastructure.application.NotificationHandler;
import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContext;

import java.util.Optional;

@Singleton
public class RatesSearchedEventHandler implements NotificationHandler<RatesSearchedEvent> {
    private final SearchHistoryRepository searchHistoryRepository;
    private final SearchQueryFactory searchQueryFactory;

    @Inject
    public RatesSearchedEventHandler(SearchHistoryRepository searchHistoryRepository, SearchQueryFactory searchQueryFactory) {
        this.searchHistoryRepository = searchHistoryRepository;
        this.searchQueryFactory = searchQueryFactory;
    }

    @Subscribe
    @Override
    public void handle(RatesSearchedEvent notification) {
        Optional<SearchQuery> searchQueryOrEmpty = searchQueryFactory.createSearchQuery(notification.getOriginUnLoCode(),
                notification.getDestinationUnLoCode(), notification.getEffectiveFrom(), notification.getEffectiveUntil());
        searchQueryOrEmpty.ifPresent(searchQuery -> {
            RateOwnerContext context = notification.getContext();
            SearchHistory searchHistory = searchHistoryRepository.searchHistoryBy(context)
                    .orElse(new SearchHistory(context.getGlobalRateOwnerId(), context.getUserId()));
            searchHistory.addQuery(searchQuery);
            searchHistoryRepository.save(searchHistory);
        });
    }
}
