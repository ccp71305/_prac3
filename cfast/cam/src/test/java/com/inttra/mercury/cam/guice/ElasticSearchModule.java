package com.inttra.mercury.cam.guice;

import com.amazonaws.services.kinesis.clientlibrary.lib.worker.Worker;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.AbstractModule;
import com.inttra.mercury.cam.config.CustomerStreamWorkerProvider;
import com.inttra.mercury.cam.core.service.es.ElasticSearchRepository;
import io.dropwizard.jackson.Jackson;
import io.searchbox.client.JestClient;

public class ElasticSearchModule extends AbstractModule {

    private final JestClient jestClient;

    public ElasticSearchModule(JestClient jestClient) {
        this.jestClient = jestClient;
    }

    @Override
    protected void configure() {
        ObjectMapper objectMapper = Jackson.newObjectMapper();
        bind(ObjectMapper.class).toInstance(objectMapper);
        bind(JestClient.class).toInstance(jestClient);
        bind(ElasticSearchRepository.class).toInstance(new ElasticSearchRepository(jestClient, objectMapper));
        bind(Worker.class).toProvider(CustomerStreamWorkerProvider.class);
    }
}
