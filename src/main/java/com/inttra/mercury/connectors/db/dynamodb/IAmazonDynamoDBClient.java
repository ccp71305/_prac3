package com.inttra.mercury.connectors.db.dynamodb;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;

/**
 * Created by rnd001 on 2/14/2017.
 */
public interface IAmazonDynamoDBClient {
    AmazonDynamoDB getAmazonDynamoDB();
}
