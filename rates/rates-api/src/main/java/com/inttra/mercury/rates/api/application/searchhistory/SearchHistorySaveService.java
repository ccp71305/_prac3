package com.inttra.mercury.rates.api.application.searchhistory;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.api.domain.model.SearchHistory;
import com.inttra.mercury.rates.api.domain.model.SearchHistoryRepository;
import com.inttra.mercury.rates.api.domain.model.SearchQuery;
import com.inttra.mercury.rates.api.domain.service.SearchQueryFactory;
import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContext;

import java.time.LocalDate;
import java.util.Optional;

@Singleton
public class SearchHistorySaveService {
    private final SearchHistoryRepository searchHistoryRepository;
    private final SearchQueryFactory searchQueryFactory;

    @Inject
    public SearchHistorySaveService(
            SearchHistoryRepository searchHistoryRepository,
            SearchQueryFactory searchQueryFactory) {
        this.searchHistoryRepository = searchHistoryRepository;
        this.searchQueryFactory = searchQueryFactory;
    }

    public void saveSearchQuery(RateOwnerContext context, String originUnLoCode, String destinationUnLoCode,
                                LocalDate effectiveFrom, LocalDate effectiveUntil) {
        Optional<SearchQuery> searchQueryOrEmpty = searchQueryFactory.createSearchQuery(
                originUnLoCode, destinationUnLoCode, effectiveFrom, effectiveUntil);
        searchQueryOrEmpty.ifPresent(searchQuery -> {
            SearchHistory searchHistory = searchHistoryRepository.searchHistoryBy(context)
                    .orElse(new SearchHistory(context.getGlobalRateOwnerId(), context.getUserId()));
            searchHistory.addQuery(searchQuery);
            searchHistoryRepository.save(searchHistory);
        });
    }
}
