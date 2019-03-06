package com.inttra.mercury.rates.api.application.queries.getsearchhistory;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.api.domain.model.SearchHistory;
import com.inttra.mercury.rates.api.domain.model.SearchHistoryRepository;
import com.inttra.mercury.rates.api.infrastructure.application.QueryHandler;
import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContext;
import org.modelmapper.ModelMapper;

import java.util.Optional;

import static java.util.Collections.emptyList;

@Singleton
public class GetSearchHistoryQueryHandler implements QueryHandler<GetSearchHistoryQuery, SearchHistoryDto> {
    private final SearchHistoryRepository searchHistoryRepository;
    private final ModelMapper modelMapper;

    @Inject
    public GetSearchHistoryQueryHandler(SearchHistoryRepository searchHistoryRepository, ModelMapper modelMapper) {
        this.searchHistoryRepository = searchHistoryRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public SearchHistoryDto handle(GetSearchHistoryQuery request) {
        Optional<SearchHistory> searchHistoryOrEmpty = searchHistoryRepository.searchHistoryBy(request.getRateOwnerContext());
        return searchHistoryOrEmpty.map(searchHistory -> modelMapper.map(searchHistory, SearchHistoryDto.class))
                .orElse(emptySearchHistoryDto(request.getRateOwnerContext()));
    }

    private SearchHistoryDto emptySearchHistoryDto(RateOwnerContext rateOwnerContext) {
        return SearchHistoryDto.builder()
                .globalParticipantId(rateOwnerContext.getGlobalRateOwnerId())
                .userId(rateOwnerContext.getUserId())
                .queries(emptyList())
                .build();
    }
}
