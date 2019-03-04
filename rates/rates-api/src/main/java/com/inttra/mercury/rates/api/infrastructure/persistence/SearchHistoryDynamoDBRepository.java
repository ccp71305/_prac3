package com.inttra.mercury.rates.api.infrastructure.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.api.domain.model.SearchHistory;
import com.inttra.mercury.rates.api.domain.model.SearchHistoryRepository;
import com.inttra.mercury.rates.api.infrastructure.persistence.model.SearchHistoryDynamoDB;
import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContext;
import org.modelmapper.ModelMapper;

import java.util.Optional;

@Singleton
public class SearchHistoryDynamoDBRepository implements SearchHistoryRepository {
    private final SearchHistoryKeyFactory searchHistoryKeyFactory;
    private final DynamoDBMapper dynamoDBMapper;
    private final ModelMapper modelMapper;

    @Inject
    public SearchHistoryDynamoDBRepository(
            SearchHistoryKeyFactory searchHistoryKeyFactory,
            DynamoDBMapper dynamoDBMapper,
            ModelMapper modelMapper) {
        this.searchHistoryKeyFactory = searchHistoryKeyFactory;
        this.dynamoDBMapper = dynamoDBMapper;
        this.modelMapper = modelMapper;
    }

    @Override
    public void save(SearchHistory searchHistory) {
        SearchHistoryDynamoDB searchHistoryDynamoDB = modelMapper.map(searchHistory, SearchHistoryDynamoDB.class);
        dynamoDBMapper.save(searchHistoryDynamoDB);
    }

    @Override
    public Optional<SearchHistory> searchHistoryBy(RateOwnerContext rateOwnerContext) {
        String hashKey = searchHistoryKeyFactory.createHashKey(rateOwnerContext.getGlobalRateOwnerId(), rateOwnerContext.getUserId());
        SearchHistoryDynamoDB searchHistoryDynamoDBOrNull = dynamoDBMapper.load(SearchHistoryDynamoDB.class, hashKey);
        return Optional.ofNullable(searchHistoryDynamoDBOrNull).map(searchHistoryDynamoDB ->
                modelMapper.map(searchHistoryDynamoDB, SearchHistory.class));
    }
}
