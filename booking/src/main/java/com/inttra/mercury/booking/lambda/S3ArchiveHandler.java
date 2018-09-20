package com.inttra.mercury.booking.lambda;

import com.amazonaws.ClientConfiguration;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperTableModel;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent.DynamodbStreamRecord;
import com.amazonaws.services.lambda.runtime.events.SNSEvent.SNS;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.amazonaws.services.lambda.runtime.events.SQSEvent.SQSMessage;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.util.JsonSupport;

import java.time.OffsetDateTime;
import java.time.temporal.ChronoField;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import lombok.Getter;

public class S3ArchiveHandler {
	
	private static final Logger logger = LoggerFactory.getLogger(S3ArchiveHandler.class);

	static {
		HandlerSupport.configureLogging();
	}

	public static final String S3_ARCHIVE_BUCKET_PROPERTY = "s3ArchiveBucket";
	
	public static final String MAX_RETRIES_PROPERTY = "maxRetries";

	private BookingDetailDao bookingDetailDao;

	private ObjectMapper objectMapper;
	
	@Getter
	private String s3ArchiveBucket;
	
	private AmazonS3 s3;

	public S3ArchiveHandler() {
		this(HandlerSupport.newBookingDetailDao(), HandlerSupport.getenv(S3_ARCHIVE_BUCKET_PROPERTY, x -> x),
				AmazonS3ClientBuilder.standard()
				.withClientConfiguration(new ClientConfiguration()
						.withMaxErrorRetry(HandlerSupport.getenv(MAX_RETRIES_PROPERTY, Integer::parseInt, 5)))
				.build());
	}
	
	public S3ArchiveHandler(BookingDetailDao bookingDetailDao, String s3ArchiveBucket, AmazonS3 s3) {
		this.objectMapper = HandlerSupport.newObjectMapper();
		this.s3ArchiveBucket = s3ArchiveBucket;
		this.s3 = s3;
		this.bookingDetailDao = bookingDetailDao;
	}
	
	public boolean handle(SQSEvent sqsEvent) {
		for (SQSMessage sqsMessage : sqsEvent.getRecords()) {
			SNS sns = HandlerSupport.extractSns(objectMapper, sqsMessage);
			DynamodbEvent dynamoDbEvent = HandlerSupport.extractDynamoDbEvent(objectMapper, sns);
			for (DynamodbStreamRecord dynamoDbRecord : dynamoDbEvent.getRecords()) {
				Map<String, AttributeValue> keys = dynamoDbRecord.getDynamodb().getNewImage();
				DynamoDBMapper mapper = new DynamoDBMapper(null);
				DynamoDBMapperTableModel<BookingDetail> tableModel = mapper.getTableModel(BookingDetail.class);
				BookingDetail bookingDetail = tableModel.unconvert(keys);
				bookingDetail.setUniqueVersionId(calcUniqueVersionId(bookingDetail.getInttraReferenceNumber(), bookingDetail.getSequenceNumber()));
				writeToS3(bookingDetail);
			}
		}
		return true;
	}
	
	public List<String> writeToS3(List<BookingDetail> details) {
		List<String> keys = new ArrayList<String>();
		if (details != null && !details.isEmpty()) {
			for (BookingDetail detail : details) {
				keys.add(writeToS3(detail));
			}
		}
		else {
			logger.warn(String.format("No details found for booking"));
		}
		return keys;
	}
	
	public String writeToS3(BookingDetail bookingDetail) {
		String key = calcKey(bookingDetail.getAudit().getCreatedDateUtc(), bookingDetail.getInttraReferenceNumber(), bookingDetail.getBookingId(), bookingDetail.getSequenceNumber());
		String convertedPayload = JsonSupport.toJson(objectMapper, bookingDetail);
		return writeToS3(key, convertedPayload);
	}
	
	public String writeToS3(String key, String convertedPayload) {
		s3.putObject(s3ArchiveBucket, key, convertedPayload);
		String url = String.format("s3://%s/%s", s3ArchiveBucket, key);
		logger.info(String.format("Wrote %s", url));
		return url;
	}
	
	public static final String calcKey(OffsetDateTime instant, String inttraReferenceNumber, String bookingId, String sequenceNumber) {
		return String.format("%d/%02d/%02d/%02d/%s/%s_%s", 
				instant.get(ChronoField.YEAR),
				instant.get(ChronoField.MONTH_OF_YEAR),
				instant.get(ChronoField.DAY_OF_MONTH),
				instant.get(ChronoField.HOUR_OF_DAY),
				inttraReferenceNumber,
				bookingId,
				sequenceNumber);
	}

	Booking getBooking(String inttraRef) {
		List<BookingDetail> details = bookingDetailDao.findByInttraReferenceNumber(inttraRef);
		if (details != null && !details.isEmpty()) {
			return new Booking(details);
		}
		else {
			throw new IllegalArgumentException(String.format("Can't find details for booking %s", inttraRef));
		}
	}

	public Long calcUniqueVersionId(String inttraRef, String sequenceNumber) {
		Booking booking = getBooking(inttraRef);
		// use default version as zero
		int index = 0;
		if (booking != null) {
			logger.info(String.format("found booking %d details for %s", booking.getDetails().size(), inttraRef));
			for (int i = booking.getDetails().size(); i > 0; i--) {
				logger.info(String.format("sequence number %s", sequenceNumber));
				if (booking.getDetails() != null &&
						booking.getDetails().get(i - 1).getSequenceNumber().equals(sequenceNumber)) {
					logger.info(String.format("matched at index %d", i));
					index = i;
					break;
				}
			}
		}
		return Long.valueOf(String.format("%s%03d", inttraRef, index));
	}
}
