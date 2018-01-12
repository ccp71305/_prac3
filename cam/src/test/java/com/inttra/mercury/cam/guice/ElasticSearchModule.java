package com.inttra.mercury.cam.guice;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.AbstractModule;
import io.dropwizard.jackson.Jackson;
import io.searchbox.client.JestClient;

public class ElasticSearchModule extends AbstractModule {

    private final JestClient jestClient;

    public ElasticSearchModule(JestClient jestClient) {
        this.jestClient = jestClient;
    }

    @Override
    protected void configure() {
        bind(ObjectMapper.class).toInstance(Jackson.newObjectMapper());
        bind(JestClient.class).toInstance(jestClient);
    }
}
