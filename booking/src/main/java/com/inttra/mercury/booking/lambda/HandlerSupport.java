package com.inttra.mercury.booking.lambda;

import ch.qos.logback.classic.Level;
import com.amazonaws.ClientConfiguration;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.SNSEvent.SNS;
import com.amazonaws.services.lambda.runtime.events.SQSEvent.SQSMessage;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.joda.JodaModule;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.dynamodb.DynamoSupport;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.util.JsonSupport;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Date;
import java.util.function.Function;

public class HandlerSupport {

	private static final String DYNAMODB_ENVIRONMENT_PROPERTY = "dynamoDbEnvironment";
	private static final String TOKEN_ENV = "tokenEnv";
	private static final String TNT_API = "tntAPI";
	private static final String TNT_ENABLED = "tntEnabled";

	/**
	 * Get an environment property and convert it to the desired type, with a
	 * default value if the property is not set.
	 */
	public static <T> T getenv(String key, Function<String, T> convert, T ifMissing) {
		String value = System.getenv(key);
		if (!StringUtils.isBlank(value)) {
			return convert.apply(value);
		} else {
			return ifMissing;
		}
	}

	/**
	 * Get an environment property and convert it to the desired type. Will raise
	 * an IllegalArgumentException if the property is not set.
	 */
	public static <T> T getenv(String key, Function<String, T> convert) {
		String value = System.getenv(key);
		if (!StringUtils.isBlank(value)) {
			return convert.apply(value);
		} else {
			throw new IllegalArgumentException(String.format("Environment setting for '%s' is missing", key));
		}
	}

	/**
	 * Set up logging to INFO and silence some especially noisy loggers.
	 */
	public static void configureLogging() {
		ch.qos.logback.classic.Logger apache = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger("org.apache.http");
		ch.qos.logback.classic.Logger aws = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger("com.amazonaws");
		apache.setLevel(Level.ERROR);
		aws.setLevel(Level.ERROR);
		ch.qos.logback.classic.Logger root = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
		root.setLevel(Level.INFO);
	}

	/**
	 * Create an ObjectMapper that deals with some of the idiosyncracies of AWS JSON
	 * (e.g. mixed lower and upper camel case, dates as floats and longs, etc.)
	 */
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

	/**
	 * Extract a DynamoDB event from an SNS event using the supplied ObjectMapper to
	 * parse the data.
	 */
	static DynamodbEvent extractDynamoDbEvent(ObjectMapper objectMapper, SNS sns) {
		return JsonSupport.fromJson(objectMapper, sns.getMessage(), DynamodbEvent.class);
	}

	/**
	 * Extract a SNS event from a SQS event using the supplied ObjectMapper to
	 * parse the data.
	 */
	static SNS extractSns(ObjectMapper objectMapper, SQSMessage sqsMessage) {
		return JsonSupport.fromJson(objectMapper, sqsMessage.getBody(), SNS.class);
	}

	public static BookingDetailDao newBookingDetailDao() {
		String dynamoDbEnvironment = System.getenv(DYNAMODB_ENVIRONMENT_PROPERTY);
		if (!StringUtils.isBlank(dynamoDbEnvironment)) {
			AmazonDynamoDB client = DynamoSupport.newClient();
			DynamoDbConfig dynamoDbConfig = new DynamoDbConfig();
			dynamoDbConfig.setEnvironment(dynamoDbEnvironment);
			DynamoDBMapperConfig mapperConfig = DynamoSupport.newDynamoDBMapperConfig(dynamoDbConfig);
			DynamoDBMapper mapper = DynamoSupport.newMapper(client, dynamoDbConfig);
			return new BookingDetailDao(mapper, mapperConfig);
		} else {
			throw new IllegalArgumentException(String.format("Environment setting for '%s' is missing", DYNAMODB_ENVIRONMENT_PROPERTY));
		}
	}

	public static String getTokenEnv() {
		return System.getenv(TOKEN_ENV);
	}

	public static String getTNTApi() {
		return System.getenv(TNT_API);
	}

	public static String getTntEnabled() {
		return System.getenv(TNT_ENABLED);
	}

	public static AmazonS3 getDefaultS3Client(int maxRetry) {
		return AmazonS3ClientBuilder.standard()
				.withClientConfiguration(new ClientConfiguration().withMaxErrorRetry(maxRetry)).build();
	}

}
