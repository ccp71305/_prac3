package com.inttra.mercury.blfeed.lambda;

import ch.qos.logback.classic.Level;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.SNSEvent.SNS;
import com.amazonaws.services.lambda.runtime.events.SQSEvent.SQSMessage;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.joda.JodaModule;
import com.inttra.mercury.blfeed.dao.BLDao;
import com.inttra.mercury.blfeed.dao.BLDynamoDao;
import com.inttra.mercury.blfeed.dao.DynamoSupport;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.util.JsonSupport;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Date;
import java.util.function.Function;

public class HandlerSupport {
    private static final String DYNAMODB_ENVIRONMENT_PROPERTY = "dynamoDbEnvironment";
    public static final String MAX_RETRIES_PROPERTY = "maxRetries";

    public static <T> T getenv(String key, Function<String, T> convert, T ifMissing) {
        String value = System.getenv(key);
        if (!StringUtils.isBlank(value)) {
            try {
                return convert.apply(value);
            } catch (Exception e) {
                throw new IllegalArgumentException(String.format("Environment setting for '%s' could not be retrieved", key), e);
            }
        } else {
            return ifMissing;
        }
    }

    public static <T> T getenv(String key, Function<String, T> convert) {
        String value = System.getenv(key);
        if (!StringUtils.isBlank(value)) {
            try {
                return convert.apply(value);
            } catch (Exception e) {
                throw new IllegalArgumentException(String.format("Environment setting for '%s' could not be retrieved", key), e);
            }
        } else {
            throw new IllegalArgumentException(String.format("Environment setting for '%s' is missing", key));
        }
    }

    public static void configureLogging() {
        ch.qos.logback.classic.Logger apache = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger("org.apache.http");
        ch.qos.logback.classic.Logger aws = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger("com.amazonaws");
        apache.setLevel(Level.ERROR);
        aws.setLevel(Level.ERROR);
        ch.qos.logback.classic.Logger root = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        root.setLevel(Level.INFO);
    }

    public static ObjectMapper newObjectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES, true);
        SimpleModule module = new SimpleModule();
        module.addDeserializer(Date.class, new LongDateDeserializer());
        objectMapper.registerModule(module);
        JodaModule jodaModule = new JodaModule();
        objectMapper.registerModule(jodaModule);
        return objectMapper;
    }

    static DynamodbEvent.DynamodbStreamRecord extractDynamoDbStreamRecord(ObjectMapper objectMapper, SNS sns) {
        return JsonSupport.fromJson(objectMapper, sns.getMessage(), DynamodbEvent.DynamodbStreamRecord.class);
    }

    static SNS extractSns(ObjectMapper objectMapper, SQSMessage sqsMessage) {
        return JsonSupport.fromJson(objectMapper, sqsMessage.getBody(), SNS.class);
    }

    public static BLDynamoDao newBLDao() {
        String dynamoDbEnvironment = System.getenv(DYNAMODB_ENVIRONMENT_PROPERTY);
        if (!StringUtils.isBlank(dynamoDbEnvironment)) {
            AmazonDynamoDB client = DynamoSupport.newClient();
            DynamoDbConfig dynamoDbConfig = new DynamoDbConfig();
            dynamoDbConfig.setEnvironment(dynamoDbEnvironment);
            DynamoDBMapperConfig mapperConfig = DynamoSupport.newDynamoDBMapperConfig(dynamoDbConfig);
            DynamoDBMapper mapper = DynamoSupport.newMapper(client, dynamoDbConfig);
            return new BLDynamoDao(mapper, mapperConfig);
        } else {
            throw new IllegalArgumentException(String.format("Environment setting for '%s' is missing", DYNAMODB_ENVIRONMENT_PROPERTY));
        }
    }
}
