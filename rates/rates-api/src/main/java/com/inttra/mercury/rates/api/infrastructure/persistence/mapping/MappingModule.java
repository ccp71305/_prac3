package com.inttra.mercury.rates.api.infrastructure.persistence.mapping;

import com.google.inject.AbstractModule;
import com.inttra.mercury.rates.api.infrastructure.persistence.SearchHistoryKeyFactory;
import org.modelmapper.ModelMapper;

public class MappingModule extends AbstractModule {
    @Override
    protected void configure() {
        ModelMapper modelMapper = new ModelMapper();
        bind(ModelMapper.class).toInstance(modelMapper);

        modelMapper.addConverter(new SearchHistoryConverter());
        modelMapper.addMappings(new SearchHistoryDynamoDBPropertyMap(new SearchHistoryKeyFactory()));
    }
}
