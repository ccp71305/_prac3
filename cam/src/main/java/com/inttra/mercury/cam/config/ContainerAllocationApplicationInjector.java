package com.inttra.mercury.cam.config;

import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.document.DynamoDB;
import com.google.inject.Binder;

public class ContainerAllocationApplicationInjector implements com.google.inject.Module {
    @Override
    public void configure(Binder binder) {

        // TODO : connect to remote dynamo
        // DynamoDB client
        AmazonDynamoDB client = AmazonDynamoDBClientBuilder.standard()
                //.withRegion(Regions.US_EAST_1)
                .withEndpointConfiguration(new AwsClientBuilder.EndpointConfiguration("http://localhost:8000", "us-west-2"))
                .build();

        // DynamoDB Document API. This class is the entry point to make use of fundamental api underlying ORM
        DynamoDB dynamoDB = new DynamoDB(client);

        // Reuse mapper for ORM as documented in aws
        DynamoDBMapper mapper = new DynamoDBMapper(client);

        binder.bind(AmazonDynamoDB.class).toInstance(client);
        binder.bind(DynamoDB.class).toInstance(dynamoDB);
        binder.bind(DynamoDBMapper.class).toInstance(mapper);
    }
}
