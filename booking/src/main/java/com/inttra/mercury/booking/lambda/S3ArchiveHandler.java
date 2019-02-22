package com.inttra.mercury.booking.lambda;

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
import com.google.inject.Inject;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.inbound.MigrationLogic;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.util.JsonSupport;

import java.time.OffsetDateTime;
import java.time.temporal.ChronoField;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import lombok.Getter;

public class S3ArchiveHandler {
	
	private static final Logger logger = LoggerFactory.getLogger(S3ArchiveHandler.class);
	private static final boolean TNT_ENABLED = true;

	static {
		HandlerSupport.configureLogging();
	}

	public static final String S3_ARCHIVE_BUCKET_PROPERTY = "s3ArchiveBucket";
	
	public static final String MAX_RETRIES_PROPERTY = "maxRetries";

	private BookingDetailDao bookingDetailDao;

	private MigrationLogic migrationLogic;

	private String tntAPI;

	private String tokenEnv;

	private ObjectMapper objectMapper;
	
	@Getter
	private String s3ArchiveBucket;
	
	private AmazonS3 s3;

	@Inject
	public S3ArchiveHandler(MigrationLogic migrationLogic) {
		this(HandlerSupport.newBookingDetailDao(), HandlerSupport.getenv(S3_ARCHIVE_BUCKET_PROPERTY, x -> x),
				AmazonS3ClientBuilder.standard()
				.withClientConfiguration(new ClientConfiguration()
						.withMaxErrorRetry(HandlerSupport.getenv(MAX_RETRIES_PROPERTY, Integer::parseInt, 5)))
				.build(), HandlerSupport.getTNTApi(), HandlerSupport.getTokenEnv(), migrationLogic);
	}

	public S3ArchiveHandler(BookingDetailDao bookingDetailDao, String s3ArchiveBucket, AmazonS3 s3) {
		this.objectMapper = HandlerSupport.newObjectMapper();
		this.s3ArchiveBucket = s3ArchiveBucket;
		this.s3 = s3;
		this.bookingDetailDao = bookingDetailDao;
	}

	public S3ArchiveHandler(BookingDetailDao bookingDetailDao, String s3ArchiveBucket, AmazonS3 s3, String tntAPI, String tokenEnv, MigrationLogic migrationLogic) {
		this.objectMapper = HandlerSupport.newObjectMapper();
		this.s3ArchiveBucket = s3ArchiveBucket;
		this.s3 = s3;
		this.bookingDetailDao = bookingDetailDao;
		this.tntAPI = tntAPI;
		this.tokenEnv = tokenEnv;
		this.migrationLogic = migrationLogic;
	}

	public boolean handle(SQSEvent sqsEvent) {
		for (SQSMessage sqsMessage : sqsEvent.getRecords()) {
			SNS sns = HandlerSupport.extractSns(objectMapper, sqsMessage);
			DynamodbEvent dynamoDbEvent = HandlerSupport.extractDynamoDbEvent(objectMapper, sns);
			for (DynamodbStreamRecord dynamoDbRecord : dynamoDbEvent.getRecords()) {
				Map<String, AttributeValue> keys = dynamoDbRecord.getDynamodb().getKeys();
				String bookingId = keys.get("bookingId").getS();
				String sequenceNumber = keys.get("sequenceNumber").getS();
				Booking booking = getBooking(bookingId);
				BookingDetail bookingDetail = booking.getDetails().stream().filter(x -> x.getSequenceNumber().equals(sequenceNumber)).findFirst().orElse(null);
				if (bookingDetail != null) {
					Long versionId = calcUniqueVersionId(booking, sequenceNumber);
					logger.debug(String.format("versionId for this record is %d", versionId));
					bookingDetail.setUniqueVersionId(versionId);
					// check split hierarchy
					if (bookingDetail.getPayload().isSplit()) {
						bookingDetail.setSplitCopy(calcSplitCopy(booking, sequenceNumber));
					}
					writeToS3(bookingDetail);
					if (TNT_ENABLED) {
						if (!StringUtils.isBlank(tntAPI) && !StringUtils.isBlank(tokenEnv)) {
							writeToTrackAndTrace(bookingDetail, tntAPI, tokenEnv);
							logger.debug(String.format("Sent booking version %d to track and trace", versionId));
						} else {
							logger.info(String.format("tntAPI: %s , tokenEnv: %s .", tntAPI, tokenEnv));
							logger.error("Please configure environment variables for track and trace");
						}
					}
				} else {
					throw new IllegalArgumentException(String.format("Can't find detail %s for booking %s", sequenceNumber, bookingId));
				}
			}
		}
		return true;
	}

	public void writeToTrackAndTrace(BookingDetail bookingDetail, String tntAPI, String tokenEnv) {

		// process all inttra Bookings and process non Inttra with migrated parties only
		if (!bookingDetail.isNonInttraBooking() || isNonInttraWithMigratedParty(bookingDetail)) {
			String convertedPayload = JsonSupport.toS3Json(bookingDetail);
			try {
				TrackAndTraceService.sendToTNT(convertedPayload, tntAPI, tokenEnv);
			} catch (Exception e) {
				logger.error(String.format("Unexpected exception occurred  in track and trace call, %s", e.getMessage()));
			}
		}
	}

	public List<String> writeToS3(List<BookingDetail> details) {
		List<String> keys = new ArrayList<String>();
		if (details != null && !details.isEmpty()) {
			for (BookingDetail detail : details) {
				String bookingId = detail.getBookingId();
				String sequenceNumber = detail.getSequenceNumber();
				Booking booking = getBooking(bookingId);
				Long versionId = calcUniqueVersionId(booking, sequenceNumber);
				detail.setUniqueVersionId(versionId);
				keys.add(writeToS3(detail));
			}
		}
		else {
			logger.warn(String.format("No details found for booking"));
		}
		return keys;
	}
	
	public String writeToS3(BookingDetail bookingDetail) {
		String key = calcKey(bookingDetail.getAudit().getCreatedDateUtc(), bookingDetail.getBookingId(), bookingDetail.getSequenceNumber());
		String convertedPayload = JsonSupport.toS3Json(bookingDetail);
		return writeToS3(key, convertedPayload);
	}
	
	public String writeToS3(String key, String convertedPayload) {
		s3.putObject(s3ArchiveBucket, key, convertedPayload);
		String url = String.format("s3://%s/%s", s3ArchiveBucket, key);
		logger.info(String.format("Wrote %s", url));
		return url;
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
		if (enrichedAttributes != null && enrichedAttributes.getTransactionPartyList() != null) {
			 List<TransactionParty> filteredParties = enrichedAttributes.getTransactionPartyList().stream()
					.filter(transactionParty -> !transactionParty.getPartyRole().equals(PartyRole.Carrier.name()))// a non-carrier party must exist
					 .collect(Collectors.toList());
			 logger.info(migrationLogic == null ? "Could not find migration logic" : migrationLogic.toString());
			return	filteredParties.stream().anyMatch(migrationLogic::isParticipantMigrated);
		}
		return false;
	}
}
