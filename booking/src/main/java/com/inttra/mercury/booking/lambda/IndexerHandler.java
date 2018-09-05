package com.inttra.mercury.booking.lambda;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.apache.commons.lang3.StringUtils;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.OperationType;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent.DynamodbStreamRecord;
import com.amazonaws.services.lambda.runtime.events.SNSEvent.SNS;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.amazonaws.services.lambda.runtime.events.SQSEvent.SQSMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.dynamodb.DynamoSupport;
import com.inttra.mercury.booking.elasticsearch.ElasticsearchSupport;
import com.inttra.mercury.booking.elasticsearch.IndexedBooking;
import com.inttra.mercury.booking.elasticsearch.Indexer;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.module.JestModule;

import io.searchbox.client.JestClient;

public class IndexerHandler {

	static {
		HandlerSupport.configureLogging();
	}
	
	public static final String MAX_RETRIES_PROPERTY = "maxRetries";
	
	public static final String CONN_TIMEOUT_MILLIS_PROPERTY = "connTimeoutMillis";
	
	public static final String READ_TIMEOUT_MILLIS_PROPERTY = "readTimeoutMillis";
	
	public static final String AWS_DEFAULT_REGION_PROPERTY = "AWS_DEFAULT_REGION";
	
	public static final String ELASTICSEARCH_ENDPOINT_URL_PROPERTY = "elasticsearchEndpointUrl";
	
	public static final String DYNAMODB_ENVIRONMENT_PROPERTY = "dynamoDbEnvironment";
	
	private ObjectMapper objectMapper = HandlerSupport.newObjectMapper();
	
	private Indexer indexer;
	
	private BookingDetailDao bookingDetailDao;
	
	private int maxRetries = 5;
	
	public IndexerHandler() {
		this(newBookingDetailDao(), new Indexer(newJestClient()));
	}
	
	public IndexerHandler(BookingDetailDao bookingDetailDao, Indexer indexer) {
		this.bookingDetailDao = bookingDetailDao;
		this.indexer = indexer;
		this.maxRetries = HandlerSupport.getenv(MAX_RETRIES_PROPERTY, Integer::parseInt, 5);
	}
	
	static final JestClient newJestClient() {
		String endpointUrl = HandlerSupport.getenv(ELASTICSEARCH_ENDPOINT_URL_PROPERTY, x -> x);
		String region = HandlerSupport.getenv(AWS_DEFAULT_REGION_PROPERTY, x -> x);
		int connTimeoutMillis = HandlerSupport.getenv(CONN_TIMEOUT_MILLIS_PROPERTY, Integer::parseInt, 5000);
		int readTimeoutMillis = HandlerSupport.getenv(READ_TIMEOUT_MILLIS_PROPERTY, Integer::parseInt, 10000);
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
	
	public boolean handle(SQSEvent sqsEvent) {
		for (SQSMessage sqsMessage : sqsEvent.getRecords()) {
			SNS sns = HandlerSupport.extractSns(objectMapper, sqsMessage);
			DynamodbEvent dynamoDbEvent = HandlerSupport.extractDynamoDbEvent(objectMapper, sns);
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
