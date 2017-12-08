package com.inttra.mercury.cam.config.ddbmigrations;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;

public interface Migration {

    void migrate(AmazonDynamoDB client, DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig config);
}
