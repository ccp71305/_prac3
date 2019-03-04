package com.inttra.mercury.rates.api.infrastructure.persistence;

import com.google.inject.AbstractModule;
import com.inttra.mercury.rates.api.domain.model.SearchHistoryRepository;
import com.inttra.mercury.rates.api.infrastructure.persistence.mapping.MappingModule;

public class PersistenceModule extends AbstractModule {
    @Override
    protected void configure() {
        install(new MappingModule());

        bind(SearchHistoryRepository.class).to(SearchHistoryDynamoDBRepository.class);
    }
}
