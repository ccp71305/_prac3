package com.inttra.mercury.rates.commons.infrastructure.repository;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;

@Singleton
public class DynamoDummyWriterFactory {
    private static final String DUMMY_KEY = "DUMMY_KEY";

    private final DynamoDBMapper dynamoDBMapper;

    @Inject
    public DynamoDummyWriterFactory(DynamoDBMapper dynamoDBMapper) {
        this.dynamoDBMapper = dynamoDBMapper;
    }

    public DynamoDummyWriter<CanonicalRate> createRateDummyWriter() {
        CanonicalRate canonicalRate = new CanonicalRate();
        canonicalRate.setHashKey(DUMMY_KEY);
        return new DynamoDummyWriter<>(dynamoDBMapper, canonicalRate);
    }

    public DynamoDummyWriter<CanonicalAddon> createAddonDummyWriter() {
        CanonicalAddon canonicalAddon = new CanonicalAddon();
        canonicalAddon.setHashKey(DUMMY_KEY);
        return new DynamoDummyWriter<>(dynamoDBMapper, canonicalAddon);
    }
}
