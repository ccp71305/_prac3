package com.inttra.mercury.rates.api.domain.model;

import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContext;

import java.util.Optional;

public interface SearchHistoryRepository {
    void save(SearchHistory searchHistory);

    Optional<SearchHistory> searchHistoryBy(RateOwnerContext rateOwnerContext);
}
