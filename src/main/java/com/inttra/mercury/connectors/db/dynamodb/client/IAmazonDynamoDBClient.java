package com.inttra.mercury.connectors.db.dynamodb.client;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;

/**
 * IAmazonDynamoDBClient
 * Interface for getting Amazon Dynamo DB Client
 * <p>
 * Created by rnd001 on 2/14/2017.
 */
public interface IAmazonDynamoDBClient {

    /**
     * getAmazonDynamoDB - provides connection object to Amazon Dynamo DB
     *
     * @return AmazonDynamoDB
     */
    AmazonDynamoDB getAmazonDynamoDB();
}
