package com.inttra.mercury.connectors.db.dynamodb.client;

import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.auth.AWSCredentialsProviderChain;
import com.amazonaws.auth.SystemPropertiesCredentialsProvider;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.google.inject.Singleton;

import java.util.Properties;

/**
 * RemoteAmazonDynamoDBClient
 * Provides AmazonDynamoDB Connection Instance to Dynamo DB associated with the instance
 * <p>
 * Created by rnd001 on 2/10/2017.
 */
@Singleton
public class RemoteAmazonDynamoDBClient implements IAmazonDynamoDBClient {

    private static AmazonDynamoDB remoteAmazonDynamoDB;

    //TODO:  Need to clean up based in impl for Document API for Dynamo & Changing the credentials chain
    protected RemoteAmazonDynamoDBClient() {
        // TODO: AWS Keys need not have to be setup for production use -need to swap to Container Credentials Provider
        Properties props = System.getProperties();
        props.setProperty("aws.accessKeyId", "AKIAIAJKGWHZSRGFKZ7A");
        props.setProperty("aws.secretKey", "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");

        AWSCredentialsProvider credentials = new AWSCredentialsProviderChain(new SystemPropertiesCredentialsProvider());

//       AWSCredentialsProvider credentials = new AWSCredentialsProviderChain(new ContainerCredentialsProvider());

        remoteAmazonDynamoDB = AmazonDynamoDBClientBuilder.standard().withRegion(Regions.US_EAST_1).build();
    }

    /**
     * getAmazonDynamoDB - provides connection object to Amazon Dynamo DB
     *
     * @return AmazonDynamoDB
     */
    public AmazonDynamoDB getAmazonDynamoDB() {
        return remoteAmazonDynamoDB;
    }

}
