package com.inttra.mercury.cam.config;

import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.amazonaws.auth.profile.ProfileCredentialsProvider;
import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.document.DynamoDB;
import com.google.inject.AbstractModule;
import com.google.inject.Binder;
import io.dropwizard.setup.Environment;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;

@AllArgsConstructor
public class ContainerAllocationApplicationInjector extends AbstractModule {

    private ContainerAllocationConfig config;

    @Override
    protected void configure() {
        // DynamoDB client
        AmazonDynamoDB client = AmazonDynamoDBClientBuilder.standard()
                .withRegion(Regions.US_EAST_1)
                .withCredentials(new DefaultAWSCredentialsProviderChain())
                .build();

        final String prefix = (config.getDynamoDBPrefix() != null) ? config.getDynamoDBPrefix() : "";

        DynamoDBMapperConfig.Builder builder = DynamoDBMapperConfig.builder();
        builder.setTableNameResolver((cl, c) -> prefix + cl.getSimpleName().toLowerCase());
        builder.setObjectTableNameResolver((o, c) -> prefix + o.getClass().getSimpleName().toLowerCase());

        DynamoDBMapperConfig dynamoDBMapperConfig = builder.build();

        // Reuse mapper for ORM as documented in aws
        DynamoDBMapper mapper = new DynamoDBMapper(client, dynamoDBMapperConfig);
        this.bind(AmazonDynamoDB.class).toInstance(client);
        this.bind(DynamoDBMapper.class).toInstance(mapper);
    }

    public static ContainerAllocationApplicationInjector generator(ContainerAllocationConfig config, Environment environment) {
        return new ContainerAllocationApplicationInjector(config);
    }
}
