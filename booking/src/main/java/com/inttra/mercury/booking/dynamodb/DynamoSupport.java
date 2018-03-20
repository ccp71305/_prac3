package com.inttra.mercury.booking.dynamodb;

import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig.TableNameOverride;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig.TableNameResolver;
import com.inttra.mercury.booking.config.BookingConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Utility functions for DynamoDB.
 */
public final class DynamoSupport {

    private static final Logger logger = LoggerFactory.getLogger(DynamoSupport.class);

    public static final DynamoDBMapper newMapper(AmazonDynamoDB client,
                                                 BookingConfig bookingConfig) {
        return newMapper(client, bookingConfig.getDynamoDbConfig().getEnvironment());
    }

    public static final DynamoDBMapper newMapper(AmazonDynamoDB client, String environment) {
        DynamoDBMapper ddm;
        if (environment != null && !"".equals(environment.trim())) {
            ddm = new DynamoDBMapper(client,
                    DynamoDBMapperConfig.builder()
                            .withTableNameOverride(TableNameOverride.withTableNamePrefix(String.format("%s_", environment)))
                            .withTableNameResolver(new TableNameResolver() {
                                @Override
                                public String getTableName(Class<?> arg0, DynamoDBMapperConfig arg1) {
                                    return String.format("%s_%s", environment, arg0.getSimpleName());
                                }
                            })
                            .build());
            logger.info(String.format("Created mapper with environment prefix '%s_'", environment));
        } else {
            ddm = new DynamoDBMapper(client);
        }
        return ddm;
    }

    public static final AmazonDynamoDB newClient(BookingConfig bookingConfig) {
        return newClient(bookingConfig.getDynamoDbConfig().getRegionEndpoint(), bookingConfig.getDynamoDbConfig().getSigningRegion());
    }

    public static final AmazonDynamoDB newClient() {
        return newClient(null, null);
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
