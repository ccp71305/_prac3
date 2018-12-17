package com.inttra.mercury.aw.uploads.infrastructure.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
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

    @Provides
    @Singleton
    PageCursorEncoder createPageCursorEncoder() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        objectMapper.disable(SerializationFeature.INDENT_OUTPUT);
        objectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        return new PageCursorEncoder(objectMapper);
    }
}
