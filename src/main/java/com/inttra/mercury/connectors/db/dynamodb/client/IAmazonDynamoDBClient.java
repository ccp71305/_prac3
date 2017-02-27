package com.inttra.mercury.connectors.db.dynamodb.client;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;

/**
 * Interface for getting Amazon Dynamo DB Client
 * <p>
 */
public interface IAmazonDynamoDBClient {

    /**
     * getAmazonDynamoDB - provides connection object to Amazon Dynamo DB
     *
     * @return AmazonDynamoDB
     */
    AmazonDynamoDB getAmazonDynamoDB();
}
