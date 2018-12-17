package com.inttra.mercury.cfast.dashboards.core;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.kinesis.clientlibrary.interfaces.IRecordProcessor;
import com.amazonaws.services.kinesis.clientlibrary.interfaces.IRecordProcessorFactory;
import com.google.inject.Inject;
import com.inttra.mercury.cfast.dashboards.framework.Subscriber;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

@Slf4j
public class RecordProcessorFactory implements IRecordProcessorFactory {

    private final Subscriber<Map<String, AttributeValue>> subscriber;

    @Inject
    public RecordProcessorFactory(Subscriber<Map<String, AttributeValue>> subscriber) {
        this.subscriber = subscriber;
    }

    @Override
    public IRecordProcessor createProcessor() {
        return new RecordProcessor(subscriber);
    }
}
