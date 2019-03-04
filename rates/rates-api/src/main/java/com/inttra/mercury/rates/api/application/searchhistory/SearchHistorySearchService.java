package com.inttra.mercury.rates.api.application.searchhistory;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.api.domain.model.SearchHistory;
import com.inttra.mercury.rates.api.domain.model.SearchHistoryRepository;
import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContext;
import org.modelmapper.ModelMapper;

import java.util.Optional;

import static java.util.Collections.emptyList;

@Singleton
public class SearchHistorySearchService {
    private final SearchHistoryRepository searchHistoryRepository;
    private final ModelMapper modelMapper;

    @Inject
    public SearchHistorySearchService(SearchHistoryRepository searchHistoryRepository, ModelMapper modelMapper) {
        this.searchHistoryRepository = searchHistoryRepository;
        this.modelMapper = modelMapper;
    }

    public SearchHistoryDto searchHistory(RateOwnerContext rateOwnerContext) {
        Optional<SearchHistory> searchHistoryOrEmpty = searchHistoryRepository.searchHistoryBy(rateOwnerContext);
        return searchHistoryOrEmpty.map(searchHistory -> modelMapper.map(searchHistory, SearchHistoryDto.class))
                .orElse(emptySearchHistoryDto(rateOwnerContext));
    }

    private SearchHistoryDto emptySearchHistoryDto(RateOwnerContext rateOwnerContext) {
        return SearchHistoryDto.builder()
                .globalParticipantId(rateOwnerContext.getGlobalRateOwnerId())
                .userId(rateOwnerContext.getUserId())
                .queries(emptyList())
                .build();
    }
}
