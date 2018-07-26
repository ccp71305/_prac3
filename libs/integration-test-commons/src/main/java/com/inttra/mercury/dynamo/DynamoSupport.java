package com.inttra.mercury.dynamo;

import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.annotation.Annotation;

/**
 * Utility functions for DynamoDB.
 */
public final class DynamoSupport {

    private static final Logger logger = LoggerFactory.getLogger(DynamoSupport.class);

    public static final DynamoDBMapper newMapper(AmazonDynamoDB client,
                                                 DynamoDbConfig dynamoDbConfig,
                                                 DynamoDBMapperConfig dynamoDBMapperConfig) {
        return newMapper(client, dynamoDbConfig.getEnvironment(), dynamoDBMapperConfig);
    }

    public static final DynamoDBMapper newMapper(AmazonDynamoDB client, DynamoDbConfig dynamoDbConfig) {
        DynamoDBMapperConfig dynamoDBMapperConfig = newDynamoDBMapperConfig(dynamoDbConfig);
        return newMapper(client, dynamoDbConfig.getEnvironment(), dynamoDBMapperConfig);
    }

    public static final DynamoDBMapper newMapper(AmazonDynamoDB client, String environment, DynamoDBMapperConfig dynamoDBMapperConfig) {
        DynamoDBMapper ddm;
        if (environment != null && !"".equals(environment.trim())) {
            ddm = new DynamoDBMapper(client, dynamoDBMapperConfig);
            logger.info(String.format("Created mapper with environment prefix '%s_'", environment));
        } else {
            ddm = new DynamoDBMapper(client);
        }
        return ddm;
    }

    public static DynamoDBMapperConfig newDynamoDBMapperConfig(DynamoDbConfig dynamoDbConfig) {
        String prefix = (dynamoDbConfig.getEnvironment() != null)
                ? dynamoDbConfig.getEnvironment() : "";
        return DynamoDBMapperConfig.builder()
                .withTableNameOverride(DynamoDBMapperConfig.TableNameOverride.withTableNamePrefix(String.format("%s_", prefix)))
                .withTableNameResolver((Class<?> arg0, DynamoDBMapperConfig arg1) -> {
                    String tableName = "";
                    for (Annotation annotation : arg0.getDeclaredAnnotations()) {
                        if (annotation.annotationType().getSimpleName().equals("DynamoDBTable")) {
                            DynamoDBTable dynamoDBTable = (DynamoDBTable) annotation;
                            tableName = dynamoDBTable.tableName();
                        }
                    }
                    return String.format("%s_%s", prefix, tableName);
                })
                .build();
    }

    public static final AmazonDynamoDB newClient(DynamoDbConfig dynamoDbConfig) {
        return newClient(dynamoDbConfig.getRegionEndpoint(), dynamoDbConfig.getSigningRegion());
    }

    public static final AmazonDynamoDB newClient(String regionEndpoint, String signingRegion) {
        AmazonDynamoDB client;
        if (regionEndpoint != null && !"".equals(regionEndpoint.trim())) {
            client = AmazonDynamoDBClientBuilder.standard()
                    .withEndpointConfiguration(new AwsClientBuilder.EndpointConfiguration(
                            regionEndpoint, signingRegion))
                    .build();
            logger.info(String.format("Created client with region endpoint %s and signing region %s", regionEndpoint, signingRegion));
        } else {
            client = AmazonDynamoDBClientBuilder.standard().build();
        }
        return client;
    }

}