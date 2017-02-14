package com.inttra.mercury.connectors.db.dynamodb;

import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.auth.AWSCredentialsProviderChain;
import com.amazonaws.auth.SystemPropertiesCredentialsProvider;
import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.google.inject.Singleton;

import java.util.Properties;

/**
 * Created by rnd001 on 2/10/2017.
 */
@Singleton
public class AmazonDynamoDBClient {

    private static AmazonDynamoDBClient instance = null;

    private static AmazonDynamoDB remoteAmazonDynamoDB;
    private static AmazonDynamoDB localAmazonDynamoDB;

    private boolean localDBInstance = false;

    //TODO:  Need to clean up based in impl for Document API for Dynamo & Changing the credentials chain
    protected AmazonDynamoDBClient() {
        // AWS Keys need not have to be setup for production use -need to swap to Container Credentials Provider
        Properties props = System.getProperties();
        props.setProperty("aws.accessKeyId", "AKIAIAJKGWHZSRGFKZ7A");
        props.setProperty("aws.secretKey", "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");

        AWSCredentialsProvider credentials = new AWSCredentialsProviderChain(new SystemPropertiesCredentialsProvider());

//       AWSCredentialsProvider credentials = new AWSCredentialsProviderChain(new ContainerCredentialsProvider());

        localAmazonDynamoDB = AmazonDynamoDBClientBuilder.standard().withEndpointConfiguration(
                        new AwsClientBuilder.EndpointConfiguration("http://localhost:8000", "local")).build();

        remoteAmazonDynamoDB = AmazonDynamoDBClientBuilder.standard().withRegion(Regions.US_EAST_1).build();
    }

    //TODO: Need to remove or synchronize
    public static AmazonDynamoDBClient getInstance() {
        if(instance == null) {
            instance = new AmazonDynamoDBClient();
        }
        return instance;
    }

    public AmazonDynamoDB getAmazonDynamoDB() {
        if (localDBInstance) {
            return localAmazonDynamoDB;
        } else {
            return remoteAmazonDynamoDB;
        }
    }

    public boolean isLocalDBInstance() {
        return localDBInstance;
    }

    public void setLocalDBInstance(boolean localDBInstance) {
        this.localDBInstance = localDBInstance;
    }

}
