package com.inttra.mercury.aw.uploads.infrastructure.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;

public class RepositoryModule extends AbstractModule {
    @Override
    protected void configure() {
    }

    @Provides
    @Singleton
    DynamoDBTableMapper<UploadStatusDynamoDB, String, ?> createDynamoDBTableMapper(DynamoDBMapper dynamoDBMapper) {
        return dynamoDBMapper.newTableMapper(UploadStatusDynamoDB.class);
    }
}
