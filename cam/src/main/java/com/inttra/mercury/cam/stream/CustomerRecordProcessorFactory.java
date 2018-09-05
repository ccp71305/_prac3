package com.inttra.mercury.cam.stream;

import com.amazonaws.services.kinesis.clientlibrary.interfaces.IRecordProcessor;
import com.amazonaws.services.kinesis.clientlibrary.interfaces.IRecordProcessorFactory;
import com.google.inject.Inject;
import com.inttra.mercury.cam.core.service.es.ElasticSearchRepository;

public class CustomerRecordProcessorFactory implements IRecordProcessorFactory {

    private final ElasticSearchRepository elasticSearchRepository;

    @Inject
    public CustomerRecordProcessorFactory(ElasticSearchRepository elasticSearchRepository) {
        this.elasticSearchRepository = elasticSearchRepository;
    }

    @Override
    public IRecordProcessor createProcessor() {
        return new CustomerRecordProcessor(elasticSearchRepository);
    }
}
