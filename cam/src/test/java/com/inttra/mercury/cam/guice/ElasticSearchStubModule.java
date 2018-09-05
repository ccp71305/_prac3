package com.inttra.mercury.cam.guice;

import com.google.inject.AbstractModule;
import com.inttra.mercury.cam.core.service.es.ElasticSearchRepository;

import static org.mockito.Mockito.mock;

public class ElasticSearchStubModule extends AbstractModule {
    @Override
    protected void configure() {
        bind(ElasticSearchRepository.class).toInstance(mock(ElasticSearchRepository.class));
    }
}
