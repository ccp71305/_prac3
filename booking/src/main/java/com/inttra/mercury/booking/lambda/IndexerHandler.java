package com.inttra.mercury.booking.lambda;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.OperationType;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent.DynamodbStreamRecord;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.amazonaws.services.lambda.runtime.events.SNSEvent.SNSRecord;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.dynamodb.DynamoSupport;
import com.inttra.mercury.booking.elasticsearch.ElasticsearchSupport;
import com.inttra.mercury.booking.elasticsearch.IndexedBooking;
import com.inttra.mercury.booking.elasticsearch.Indexer;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.module.JestModule;
import com.inttra.mercury.util.JsonSupport;

import ch.qos.logback.classic.Level;
import io.searchbox.client.JestClient;

public class IndexerHandler {

	private static final Logger logger = LoggerFactory.getLogger(IndexerHandler.class);
	static {
		ch.qos.logback.classic.Logger apache = (ch.qos.logback.classic.Logger)LoggerFactory.getLogger("org.apache.http");
		ch.qos.logback.classic.Logger aws = (ch.qos.logback.classic.Logger)LoggerFactory.getLogger("com.amazonaws");
		apache.setLevel(Level.ERROR);
		aws.setLevel(Level.ERROR);
		ch.qos.logback.classic.Logger root = (ch.qos.logback.classic.Logger)LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
		root.setLevel(Level.INFO);
	}
	
	public static final String MAX_RETRIES_PROPERTY = "maxRetries";
	
	public static final String CONN_TIMEOUT_MILLIS_PROPERTY = "connTimeoutMillis";
	
	public static final String READ_TIMEOUT_MILLIS_PROPERTY = "readTimeoutMillis";
	
	public static final String AWS_DEFAULT_REGION_PROPERTY = "AWS_DEFAULT_REGION";
	
	public static final String ELASTICSEARCH_ENDPOINT_URL_PROPERTY = "elasticsearchEndpointUrl";
	
	public static final String DYNAMODB_ENVIRONMENT_PROPERTY = "dynamoDbEnvironment";
	
	private ObjectMapper objectMapper = new ObjectMapper();
	
	private Indexer indexer;
	
	private BookingDetailDao bookingDetailDao;
	
	private int maxRetries = 5;
	
	public IndexerHandler() {
		this(newBookingDetailDao(), new Indexer(newJestClient()));
	}
	
	public IndexerHandler(BookingDetailDao bookingDetailDao, Indexer indexer) {
		this.bookingDetailDao = bookingDetailDao;
		this.indexer = indexer;

		objectMapper.configure(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES, true);
		SimpleModule module = new SimpleModule();
		module.addDeserializer(Date.class, new LongDateDeserializer());
		objectMapper.registerModule(module);

		this.maxRetries = getenv(MAX_RETRIES_PROPERTY, Integer::parseInt, 5);
	}
	
	static <T> T getenv(String key, Function<String, T> convert, T ifMissing) {
		String value = System.getenv(key);
		if (!StringUtils.isBlank(value)) {
			return convert.apply(value);
		}
		else {
			return ifMissing;
		}
	}
	
	static <T> T getenv(String key, Function<String, T> convert) {
		String value = System.getenv(ELASTICSEARCH_ENDPOINT_URL_PROPERTY);
		if (!StringUtils.isBlank(value)) {
			return convert.apply(value);
		}
		else {
			throw new IllegalArgumentException(String.format("Environment setting for '%s' is missing", key));
		}
	}
	
	static final JestClient newJestClient() {
		String endpointUrl = getenv(ELASTICSEARCH_ENDPOINT_URL_PROPERTY, x -> x);
		String region = getenv(AWS_DEFAULT_REGION_PROPERTY, x -> x);
		int connTimeoutMillis = getenv(CONN_TIMEOUT_MILLIS_PROPERTY, Integer::parseInt, 5000);
		int readTimeoutMillis = getenv(READ_TIMEOUT_MILLIS_PROPERTY, Integer::parseInt, 10000);
		return JestModule.newAwsSigningClient(endpointUrl, region, ElasticsearchSupport.AWS_SERVICE_NAME, connTimeoutMillis, readTimeoutMillis);
	}
	
	static final BookingDetailDao newBookingDetailDao() {
		String dynamoDbEnvironment = System.getenv(DYNAMODB_ENVIRONMENT_PROPERTY);
		if (!StringUtils.isBlank(dynamoDbEnvironment)) {
			AmazonDynamoDB client = DynamoSupport.newClient();
			DynamoDbConfig dynamoDbConfig = new DynamoDbConfig();
			dynamoDbConfig.setEnvironment(dynamoDbEnvironment);
			DynamoDBMapperConfig mapperConfig = DynamoSupport.newDynamoDBMapperConfig(dynamoDbConfig);
			DynamoDBMapper mapper = DynamoSupport.newMapper(client, dynamoDbConfig);
			return new BookingDetailDao(mapper, mapperConfig);
		}
		else {
			throw new IllegalArgumentException(String.format("Environment setting for '%s' is missing", DYNAMODB_ENVIRONMENT_PROPERTY));
		}
	}
	
	ObjectMapper getObjectMapper() {
		return objectMapper;
	}
	
	DynamodbEvent extractEvent(SNSRecord snsRecord) {
		return JsonSupport.fromJson(objectMapper, snsRecord.getSNS().getMessage(), DynamodbEvent.class);
	}
	
	int getMaxRetries() {
		return maxRetries;
	}
	
	public boolean handle(SNSEvent snsEvent) {
		for (SNSRecord snsRecord : snsEvent.getRecords()) {
			DynamodbEvent dynamoDbEvent = extractEvent(snsRecord);
			for (DynamodbStreamRecord dynamoDbRecord : dynamoDbEvent.getRecords()) {
				Map<String, AttributeValue> keys = dynamoDbRecord.getDynamodb().getKeys();
				String bookingId = keys.get("bookingId").getS();
				switch (OperationType.fromValue(dynamoDbRecord.getEventName())) {
				case INSERT:
				case MODIFY:
					new Retry<String, IndexedBooking>(maxRetries, new Function<String, IndexedBooking>() {
						public IndexedBooking apply(String bookingId) {
							Booking booking = getBooking(bookingId);
							return indexer.index(booking);
						}
					}).apply(bookingId);
					break;
				case REMOVE:
					new Retry<String, Boolean>(maxRetries, new Function<String, Boolean>() {
						public Boolean apply(String bookingId) {
							Booking booking = getBooking(bookingId);
							indexer.delete(booking.getInttraReferenceNumber());
							return true;
						}
					}).apply(bookingId);
					break;
				}
			}
		}
		return true;
	}
	
	Booking getBooking(String bookingId) {
		List<BookingDetail> details = bookingDetailDao.findByBookingId(bookingId);
		if (details != null && !details.isEmpty()) {
			return new Booking(details);
		}
		else {
			throw new IllegalArgumentException(String.format("Can't find details for booking %s", bookingId));
		}
	}
	
}
