package com.inttra.mercury.booking.lambda;

import com.amazonaws.ClientConfiguration;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.OperationType;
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
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.reporting.BookingDetailReport;
import lombok.Getter;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.OffsetDateTime;
import java.time.temporal.ChronoField;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.inttra.mercury.booking.lambda.HandlerSupport.configureLogging;
import static com.inttra.mercury.booking.lambda.HandlerSupport.extractDynamoDbEvent;
import static com.inttra.mercury.booking.lambda.HandlerSupport.extractSns;
import static com.inttra.mercury.booking.lambda.HandlerSupport.getTNTApi;
import static com.inttra.mercury.booking.lambda.HandlerSupport.getTntEnabled;
import static com.inttra.mercury.booking.lambda.HandlerSupport.getTokenEnv;
import static com.inttra.mercury.booking.lambda.HandlerSupport.getenv;
import static com.inttra.mercury.booking.lambda.HandlerSupport.newBookingDetailDao;
import static com.inttra.mercury.booking.lambda.HandlerSupport.newObjectMapper;
import static com.inttra.mercury.util.JsonSupport.toS3Json;

public class S3ArchiveHandler {

	private static final Logger logger = LoggerFactory.getLogger(S3ArchiveHandler.class);

	static {
		configureLogging();
	}

	public static final String S3_ARCHIVE_BUCKET_PROPERTY = "s3ArchiveBucket";

	public static final String S3_REPORT_BUCKET_PROPERTY = "s3ReportBucket";

	public static final String MAX_RETRIES_PROPERTY = "maxRetries";

	public static final String ENABLE_CORE_BOOKING_ARCHIVE = "enableCoreBookingArchive";

	private BookingDetailDao bookingDetailDao;

	private String tntAPI;

	private String tokenEnv;

	private String tntEnabled;

	private ObjectMapper objectMapper;

	@Getter
	private String s3ArchiveBucket;

	private AmazonS3 s3;

	private String s3ReportBucket;

	public S3ArchiveHandler() {
		this(newBookingDetailDao(), getenv(S3_ARCHIVE_BUCKET_PROPERTY, x -> x),
				AmazonS3ClientBuilder.standard()
						.withClientConfiguration(new ClientConfiguration()
								.withMaxErrorRetry(getenv(MAX_RETRIES_PROPERTY, Integer::parseInt, 5)))
						.build(), getTNTApi(), getTokenEnv(), getTntEnabled(), getenv(S3_REPORT_BUCKET_PROPERTY, Function.identity()));
	}

	public S3ArchiveHandler(BookingDetailDao bookingDetailDao, String s3ArchiveBucket, AmazonS3 s3) {
		this.objectMapper = newObjectMapper();
		this.s3ArchiveBucket = s3ArchiveBucket;
		this.s3 = s3;
		this.bookingDetailDao = bookingDetailDao;
	}

	public S3ArchiveHandler(BookingDetailDao bookingDetailDao, String s3ArchiveBucket, AmazonS3 s3
			, String tntAPI, String tokenEnv, String tntEnabled, String s3ReportBucket) {
		this.objectMapper = newObjectMapper();
		this.s3ArchiveBucket = s3ArchiveBucket;
		this.s3 = s3;
		this.bookingDetailDao = bookingDetailDao;
		this.tntAPI = tntAPI;
		this.tokenEnv = tokenEnv;
		this.tntEnabled = tntEnabled;
		this.s3ReportBucket = s3ReportBucket;
	}

	public boolean handle(SQSEvent sqsEvent) {
		for (SQSMessage sqsMessage : sqsEvent.getRecords()) {
			SNS sns = extractSns(objectMapper, sqsMessage);
			DynamodbEvent dynamoDbEvent = extractDynamoDbEvent(objectMapper, sns);
			for (DynamodbStreamRecord dynamoDbRecord : dynamoDbEvent.getRecords()) {
				if (OperationType.INSERT.equals(OperationType.fromValue(dynamoDbRecord.getEventName()))) {
					Map<String, AttributeValue> keys = dynamoDbRecord.getDynamodb().getKeys();
					String bookingId = keys.get("bookingId").getS();
					String sequenceNumber = keys.get("sequenceNumber").getS();
					Booking booking = getBooking(bookingId);
					BookingDetail bookingDetail = booking.getDetails().stream().filter(x -> x.getSequenceNumber().equals(sequenceNumber)).findFirst().orElse(null);
					if (bookingDetail != null) {

						// set versionId and SplitCopy
						prepBookingDetail(bookingDetail, booking);

						processArchive(bookingDetail);
						processTrackNTrace(bookingDetail);
						processReporting(bookingDetail);

					} else {
						throw new IllegalArgumentException(String.format("Can't find detail %s for booking %s", sequenceNumber, bookingId));
					}
				}
			}
		}
		return true;
	}

    private void prepBookingDetail(BookingDetail bookingDetail, Booking booking) {
        // set version Id
        Long versionId = calcUniqueVersionId(booking, bookingDetail.getSequenceNumber());
        bookingDetail.setUniqueVersionId(versionId);

        // check split hierarchy
        if (bookingDetail.getPayload().isSplit()) {
            bookingDetail.setSplitCopy(calcSplitCopy(booking, bookingDetail.getSequenceNumber()));
        }
    }

	private void processArchive(BookingDetail bookingDetail) {
		boolean enableCoreBookingArchive = HandlerSupport.getenv(ENABLE_CORE_BOOKING_ARCHIVE, str ->  Boolean.valueOf(str), false);
		// do not send booking to archive if the flag is not enabled.
		if (bookingDetail.isCoreBooking() && !enableCoreBookingArchive) {
			return;
		}

		writeToS3(bookingDetail);
	}

	private void processTrackNTrace(BookingDetail bookingDetail) {
		if (Boolean.valueOf(tntEnabled)) {
			if (!StringUtils.isBlank(tntAPI) && !StringUtils.isBlank(tokenEnv)) {
				writeToTrackAndTrace(bookingDetail, tntAPI, tokenEnv);
			} else {
				logger.info(String.format("tntAPI: %s , tokenEnv: %s .", tntAPI, tokenEnv));
				logger.error("Please configure environment variables for track and trace");
			}
		}
	}

	private void processReporting(BookingDetail bookingDetail) {
		writeToReportS3(new BookingDetailReport(bookingDetail));
	}

	private void writeToTrackAndTrace(BookingDetail bookingDetail, String tntAPI, String token) {
		// process all inttra Bookings and process non Inttra with migrated parties only
		if (!bookingDetail.isNonInttraBooking() || isNonInttraWithMigratedParty(bookingDetail)) {
			String convertedPayload = toS3Json(bookingDetail);
			try {
				TrackAndTraceService.sendToTNT(convertedPayload, tntAPI, token);
			} catch (Exception e) {
				logger.error(String.format("Unexpected exception occurred  in track and trace call, %s", e.getMessage()));
			}
		}
	}

	public List<String> writeToS3(List<BookingDetail> details) {
		List<String> keys = new ArrayList<String>();
		if (details != null && !details.isEmpty()) {
			for (BookingDetail detail : details) {
				Booking booking = getBooking(detail.getBookingId());
				prepBookingDetail(detail, booking);
				keys.add(writeToS3(detail));
			}
		}
		else {
			logger.warn(String.format("No details found for booking"));
		}
		return keys;
	}

	public String writeToS3(BookingDetail bookingDetail) {
		String url = null;
		if (bookingDetail.getAudit() != null ) {
			String key = calcKey(bookingDetail.getAudit().getCreatedDateUtc(), bookingDetail.getBookingId(), bookingDetail.getSequenceNumber());
			String convertedPayload = toS3Json(bookingDetail);
			s3.putObject(s3ArchiveBucket, key, convertedPayload);
			url = String.format("s3://%s/%s", s3ArchiveBucket, key);
			logger.info(String.format("wrote content to location: %s", url));
		}
		return url;
	}

	public void writeToReportS3(BookingDetailReport bookingDetail) {
		if (bookingDetail.getAudit() != null ) {
			String key = calcKey(bookingDetail.getAudit().getCreatedDateUtc(), bookingDetail.getBookingId(), bookingDetail.getSequenceNumber());
			String convertedPayload = toS3Json(bookingDetail);
			s3.putObject(s3ReportBucket, key, convertedPayload);
			logger.info(String.format(String.format("wrote content to s3://%s/%s", s3ReportBucket, key)));
		}
	}

	public static final String calcKey(OffsetDateTime instant, String bookingId, String sequenceNumber) {
		return String.format("%d/%02d/%02d/%02d/%s_%s",
				instant.get(ChronoField.YEAR),
				instant.get(ChronoField.MONTH_OF_YEAR),
				instant.get(ChronoField.DAY_OF_MONTH),
				instant.get(ChronoField.HOUR_OF_DAY),
				bookingId,
				sequenceNumber);
	}

	private Booking getBooking(String bookingId) {
		List<BookingDetail> details = bookingDetailDao.findByBookingId(bookingId);
		if (details != null && !details.isEmpty()) {
			return new Booking(details);
		}
		else {
			throw new IllegalArgumentException(String.format("Can't find booking %s", bookingId));
		}
	}

	private Long calcUniqueVersionId(Booking booking, String sequenceNumber) {
		// use default version as zero
		int index = 0;
		if (booking != null && booking.getDetails() != null) {
			for (int i = booking.getDetails().size(); i > 0; i--) {
				if (booking.getDetails().get(i - 1).getSequenceNumber().equals(sequenceNumber)) {
					index = i;
					break;
				}
			}
		}
		return Long.valueOf(String.format("%s%03d", booking.getInttraReferenceNumber(), index));
	}

	private boolean calcSplitCopy(Booking booking, String sequenceNumber) {

		List<BookingDetail> allSplits = booking.getDetails().stream()
				.filter(bookingDetail -> bookingDetail.getState().isCarrierStatus())
				.filter(bookingDetail -> bookingDetail.getPayload().isSplit())
				.collect(Collectors.toList());

		String sequenceNumberOfLastSplit = allSplits.get(allSplits.size() - 1).getSequenceNumber();

		// if current version is split but not the last split then its a split copy
		return !sequenceNumberOfLastSplit.equals(sequenceNumber);
	}

	public boolean isNonInttraWithMigratedParty(BookingDetail bookingDetail) {
		return bookingDetail.isNonInttraBooking() && hasMigratedParty(bookingDetail.getEnrichedAttributes());
	}

	private boolean hasMigratedParty(EnrichedAttributes enrichedAttributes) {
		return enrichedAttributes != null && enrichedAttributes.isBookingWithMigratedParties();
	}

}
