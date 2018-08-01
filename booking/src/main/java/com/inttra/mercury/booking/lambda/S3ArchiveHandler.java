package com.inttra.mercury.booking.lambda;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoField;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.amazonaws.ClientConfiguration;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent.DynamodbStreamRecord;
import com.amazonaws.services.lambda.runtime.events.SNSEvent.SNS;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.amazonaws.services.lambda.runtime.events.SQSEvent.SQSMessage;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.booking.util.IdGenerator;
import com.inttra.mercury.util.JsonSupport;

public class S3ArchiveHandler {
	
	private static final Logger logger = LoggerFactory.getLogger(S3ArchiveHandler.class);
	
	static {
		HandlerSupport.configureLogging();
	}

	public static final String S3_ARCHIVE_BUCKET_PROPERTY = "s3ArchiveBucket";
	
	public static final String MAX_RETRIES_PROPERTY = "maxRetries";
	
	private ObjectMapper objectMapper;
	
	private String s3ArchiveBucket;
	
	private AmazonS3 s3;
	
	public S3ArchiveHandler() {
		this(HandlerSupport.getenv(S3_ARCHIVE_BUCKET_PROPERTY, x -> x),
				AmazonS3ClientBuilder.standard()
				.withClientConfiguration(new ClientConfiguration()
						.withMaxErrorRetry(HandlerSupport.getenv(MAX_RETRIES_PROPERTY, Integer::parseInt, 5)))
				.build());
	}
	
	public S3ArchiveHandler(String s3ArchiveBucket, AmazonS3 s3) {
		this.objectMapper = HandlerSupport.newObjectMapper();
		this.s3ArchiveBucket = s3ArchiveBucket;
		this.s3 = s3;
	}
	
	public boolean handle(SQSEvent sqsEvent) {
		for (SQSMessage sqsMessage : sqsEvent.getRecords()) {
			SNS sns = HandlerSupport.extractSns(objectMapper, sqsMessage);
			DynamodbEvent dynamoDbEvent = HandlerSupport.extractDynamoDbEvent(objectMapper, sns);
			for (DynamodbStreamRecord dynamoDbRecord : dynamoDbEvent.getRecords()) {
				Map<String, AttributeValue> keys = dynamoDbRecord.getDynamodb().getKeys();
				String bookingId = keys.get("bookingId").getS();
				String sequenceNumber = keys.get("sequenceNumber").getS();
				String inttraReferenceNumber = dynamoDbRecord.getDynamodb().getNewImage().get("inttraReferenceNumber").getS();
				String key = calcKey(inttraReferenceNumber, bookingId, sequenceNumber);
				String convertedPayload = HandlerSupport.extractPayload(JsonSupport.OBJECT_MAPPER, dynamoDbRecord);
				s3.putObject(s3ArchiveBucket, key, convertedPayload);
				logger.info(String.format("Wrote s3://%s/%s", s3ArchiveBucket, key));
			}
		}
		return true;
	}
	
	public static final String calcKey(String inttraReferenceNumber, String bookingId, String sequenceNumber) {
		OffsetDateTime instant = Instant.ofEpochMilli(IdGenerator.extractTimestamp(inttraReferenceNumber)).atOffset(ZoneOffset.UTC);
		return String.format("%d/%02d/%02d/%s/%s_%s", 
				instant.get(ChronoField.YEAR),
				instant.get(ChronoField.MONTH_OF_YEAR),
				instant.get(ChronoField.DAY_OF_MONTH),
				inttraReferenceNumber,
				bookingId,
				sequenceNumber);
	}
}
