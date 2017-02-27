package com.inttra.mercury.connectors.db.dynamodb.client;

import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.auth.AWSCredentialsProviderChain;
import com.amazonaws.auth.SystemPropertiesCredentialsProvider;
import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.google.inject.Singleton;

import java.util.Properties;

/**
 * Class provides connection object to locally running Dynamo DB instance
 * <p>
 */
@Singleton
public class LocalAmazonDynamoDBClient implements IAmazonDynamoDBClient {

    private static AmazonDynamoDB localAmazonDynamoDB;

    protected LocalAmazonDynamoDBClient() {
        // TODO: AWS Keys need not have to be setup for production use -need to swap to Container Credentials Provider
        Properties props = System.getProperties();
        props.setProperty("aws.accessKeyId", "AKIAIAJKGWHZSRGFKZ7A");
        props.setProperty("aws.secretKey", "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");

        AWSCredentialsProvider credentials = new AWSCredentialsProviderChain(new SystemPropertiesCredentialsProvider());

//       AWSCredentialsProvider credentials = new AWSCredentialsProviderChain(new ContainerCredentialsProvider());

        localAmazonDynamoDB = AmazonDynamoDBClientBuilder.standard().withEndpointConfiguration(
                new AwsClientBuilder.EndpointConfiguration("http://localhost:8000", "local")).build();
    }

    /**
     * getAmazonDynamoDB - provides connection object to Amazon Dynamo DB
     *
     * @return AmazonDynamoDB
     */
    @Override
    public AmazonDynamoDB getAmazonDynamoDB() {
        return localAmazonDynamoDB;
    }

}
