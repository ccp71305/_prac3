package com.inttra.mercury.visibility.lambda;

import com.amazonaws.AmazonClientException;
import com.amazonaws.AmazonWebServiceRequest;
import com.amazonaws.ClientConfiguration;
import com.amazonaws.retry.PredefinedBackoffStrategies;
import com.amazonaws.retry.RetryPolicy;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.joda.JodaModule;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.dynamo.util.DynamoSupport;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;

import java.util.Optional;
import java.util.function.Function;

public class HandlerSupport {
    public static final int AWS_CLIENT_MAX_RETRY = 3;
    public static final String S3_ARCHIVE_BUCKET_PROPERTY = "s3ArchiveBucket";
    public static final String DYNAMODB_ENVIRONMENT_PROPERTY = "dynamoDbEnv";
    public static final String DYNAMODB_TABLE_PRIMARY_KEY = "id";

    public static String getS3ArchiveBucket() {
        return getenv(S3_ARCHIVE_BUCKET_PROPERTY, x -> x);
    }
    public static String getDynamodbEnvironment() {
        return getenv(DYNAMODB_ENVIRONMENT_PROPERTY, x -> x);
    }

    public static DynamoDBMapper getDynamoDBMapper(String dynamoDbEnvironment) {
        AmazonDynamoDB dynamoDBClient = AmazonDynamoDBClientBuilder
                .standard()
                .withClientConfiguration(new ClientConfiguration().withMaxErrorRetry(AWS_CLIENT_MAX_RETRY))
                .build();

        DynamoDbConfig dynamoDbConfig = new DynamoDbConfig();
        dynamoDbConfig.setEnvironment(dynamoDbEnvironment);

        DynamoDBMapperConfig dbMapperConfig = DynamoDBMapperConfig.builder()
                .withTableNameOverride(DynamoDBMapperConfig.TableNameOverride.withTableNamePrefix(String.format("%s_", dynamoDbEnvironment)))
                .withTableNameResolver((Class<?> arg0, DynamoDBMapperConfig arg1) -> String.format("%s_%s", dynamoDbEnvironment, Optional.ofNullable(arg0.getAnnotation(DynamoDBTable.class)).map(x -> x.tableName()).orElse(arg0.getSimpleName())))
                .build();

        return new DynamoDBMapper(dynamoDBClient, dbMapperConfig);
    }

    public static ContainerEventDao getContainerEventDao(String dynamoDbEnvironment) {
        AmazonDynamoDB dynamoDBClient = AmazonDynamoDBClientBuilder
                .standard()
                .withClientConfiguration(new ClientConfiguration().withMaxErrorRetry(AWS_CLIENT_MAX_RETRY))
                .build();

        DynamoDbConfig dynamoDbConfig = new DynamoDbConfig();
        dynamoDbConfig.setEnvironment(dynamoDbEnvironment);

        DynamoDBMapperConfig mapperConfig = DynamoDBMapperConfig.builder()
                .withTableNameOverride(DynamoDBMapperConfig.TableNameOverride.withTableNamePrefix(String.format("%s_", dynamoDbEnvironment)))
                .withTableNameResolver((Class<?> arg0, DynamoDBMapperConfig arg1) -> String.format("%s_%s", dynamoDbEnvironment, Optional.ofNullable(arg0.getAnnotation(DynamoDBTable.class)).map(x -> x.tableName()).orElse(arg0.getSimpleName())))
                .build();

        DynamoDBMapper dynamoDBMapper = new DynamoDBMapper(dynamoDBClient, mapperConfig);
        return new ContainerEventDao(dynamoDBMapper, mapperConfig);
    }

    public static AmazonS3 newS3Client() {
        RetryPolicy retryPolicy = new RetryPolicy(new RetryPolicy.RetryCondition() {
            @Override
            public boolean shouldRetry(AmazonWebServiceRequest amazonWebServiceRequest, AmazonClientException e, int i) {
                return true;
            }},
                new PredefinedBackoffStrategies.ExponentialBackoffStrategy(500, 5000),
                3,
                false);

        ClientConfiguration s3_read_put_copy = new ClientConfiguration()
                .withMaxErrorRetry(3)
                .withRetryPolicy(retryPolicy)
                .withConnectionTimeout(5 * 1000) // 5 second connection timeout
                .withClientExecutionTimeout(60 * 1000 * 5) // same as read time out
                .withSocketTimeout(60 * 1000 * 5) //read timeout
                .withMaxConnections(100);

        return AmazonS3ClientBuilder.standard()
                .withClientConfiguration(s3_read_put_copy)
                .build();
    }

    public static <T> T getenv(String key, Function<String, T> convert) {
        String value = System.getenv(key);
        if (value != null && value.trim().length() > 0) {
            try {
                return convert.apply(value);
            } catch (Exception e) {
                throw new IllegalArgumentException(String.format("Environment setting for '%s' could not be retrieved", key), e);
            }
        } else {
            throw new IllegalArgumentException(String.format("Environment setting for '%s' is missing", key));
        }
    }

    public static ObjectMapper getObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES, true);
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        JodaModule jodaModule = new JodaModule();
        mapper.registerModule(jodaModule);
        return mapper;
    }

}
