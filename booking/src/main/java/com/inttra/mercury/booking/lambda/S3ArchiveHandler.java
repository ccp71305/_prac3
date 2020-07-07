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
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.google.common.base.Strings;
import com.inttra.mercury.booking.common.messaging.SNSClient;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.SOBookingRequestContract;
import com.inttra.mercury.booking.model.SOCancelContract;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.util.JsonSupport;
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
import static com.inttra.mercury.booking.lambda.HandlerSupport.getSNSClient;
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

	public static final String SO_S3_ARCHIVE_BUCKET_PROPERTY = "soS3ArchiveBucket";

	public static final String REPORT_BRIDGE_SNS_TOPIC_ARN = "reportbridgeSNSTopicArn";

	public static final String MAX_RETRIES_PROPERTY = "maxRetries";

	public static final String ENABLE_CORE_BOOKING_ARCHIVE = "enableCoreBookingArchive";

	private BookingDetailDao bookingDetailDao;

	private String tntAPI;

	private String tokenEnv;

	private String tntEnabled;

	private ObjectMapper objectMapper;

	@Getter
	private String s3ArchiveBucket;

	@Getter
	private String soS3ArchiveBucket;

	private AmazonS3 s3;

	private String reportbridgeSNSTopicArn;

	private XmlMapper xmlMapper = new XmlMapper();

	private SNSClient snsClient;

	public S3ArchiveHandler() {
		this(newBookingDetailDao(),
				getenv(S3_ARCHIVE_BUCKET_PROPERTY, x -> x),
				getenv(SO_S3_ARCHIVE_BUCKET_PROPERTY, x -> x),
				AmazonS3ClientBuilder.standard()
						.withClientConfiguration(new ClientConfiguration()
								.withMaxErrorRetry(getenv(MAX_RETRIES_PROPERTY, Integer::parseInt, 5)))
						.build(),
				getTNTApi(),
				getTokenEnv(),
				getTntEnabled(),
				getenv(REPORT_BRIDGE_SNS_TOPIC_ARN, Function.identity(), null),
				getSNSClient());
	}

	public S3ArchiveHandler(BookingDetailDao bookingDetailDao, String s3ArchiveBucket, AmazonS3 s3) {
		this.objectMapper = newObjectMapper();
		this.s3ArchiveBucket = s3ArchiveBucket;
		this.s3 = s3;
		this.bookingDetailDao = bookingDetailDao;
		this.snsClient = getSNSClient();
	}

	public S3ArchiveHandler(BookingDetailDao bookingDetailDao, String s3ArchiveBucket, String soS3ArchiveBucket, AmazonS3 s3
			, String tntAPI, String tokenEnv, String tntEnabled, String reportbridgeSNSTopicArn, SNSClient  snsClient) {
		this.objectMapper = newObjectMapper();
		this.s3ArchiveBucket = s3ArchiveBucket;
		this.soS3ArchiveBucket = soS3ArchiveBucket;
		this.s3 = s3;
		this.bookingDetailDao = bookingDetailDao;
		this.tntAPI = tntAPI;
		this.tokenEnv = tokenEnv;
		this.tntEnabled = tntEnabled;
		this.reportbridgeSNSTopicArn = reportbridgeSNSTopicArn;
		this.snsClient = snsClient;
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

		String key = calcKey(bookingDetail.getAudit().getCreatedDateUtc(), bookingDetail.getBookingId(), bookingDetail.getSequenceNumber());
		convertXMLPayloadToJSON(bookingDetail);
		if(bookingDetail.getPayload() instanceof SOBookingRequestContract
				|| bookingDetail.getPayload() instanceof SOCancelContract){
			writeToS3(soS3ArchiveBucket, key, bookingDetail);
		}else {
			writeToS3(s3ArchiveBucket, key, bookingDetail);
		}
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
		if (!Strings.isNullOrEmpty(reportbridgeSNSTopicArn) && !bookingDetail.isCoreBooking() && !bookingDetail.isSOBooking()) {
			String key = calcKey(bookingDetail.getAudit().getCreatedDateUtc(), bookingDetail.getBookingId(), bookingDetail.getSequenceNumber());
			ReportBridgeMessage bridgeMessage = ReportBridgeMessage.builder()
					.bookingId(bookingDetail.getBookingId())
					.sequenceNumber(bookingDetail.getSequenceNumber())
					.s3FileKey(key)
					.build();
			String snsMessage = JsonSupport.toJson(bridgeMessage);
			snsClient.sendMessage(reportbridgeSNSTopicArn, snsMessage);
			logger.info(String.format("Message with BookingId: %s, SequenceNumber: %s, key: %s published to SNS", bridgeMessage.getBookingId(), bridgeMessage.getSequenceNumber(), bridgeMessage.getS3FileKey()));
		}
	}

	private void convertXMLPayloadToJSON(BookingDetail bookingDetail) {
		if(bookingDetail.getPayload() instanceof SOBookingRequestContract
				|| bookingDetail.getPayload() instanceof SOCancelContract){
			try {
				if (bookingDetail.getPayload() instanceof SOBookingRequestContract) {
					SOBookingRequestContract contract = (SOBookingRequestContract)
							bookingDetail.getPayload();
					if (contract.getXmlPayload() != null){
						JsonNode jsonNode = xmlMapper.readTree(contract.getXmlPayload());
						String value = objectMapper.writeValueAsString(jsonNode);
						contract.setXmlPayload(value);
						bookingDetail.setPayload(contract);
					}
				} else {
					SOCancelContract contract = (SOCancelContract) bookingDetail.getPayload();
					if(contract.getXmlPayload() != null) {
						JsonNode jsonNode = xmlMapper.readTree(contract.getXmlPayload());
						String value = objectMapper.writeValueAsString(jsonNode);
						contract.setXmlPayload(value);
						bookingDetail.setPayload(contract);
					}
				}
			}catch (Exception ex) {
				logger.error("Exception during XML to JSON conversion"+ex.getMessage());
			}
		}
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
				String key = calcKey(detail.getAudit().getCreatedDateUtc(), detail.getBookingId(), detail.getSequenceNumber());
				if(detail.getPayload() instanceof SOBookingRequestContract
						|| detail.getPayload() instanceof SOCancelContract){
					keys.add(writeToS3(soS3ArchiveBucket, key, detail));
				}else {
					keys.add(writeToS3(s3ArchiveBucket, key, detail));
				}
			}
		}
		else {
			logger.warn(String.format("No details found for booking"));
		}
		return keys;
	}

	private String writeToS3(String s3BucketName, String key, Object contentObject) {
		String convertedPayload = toS3Json(contentObject);
		s3.putObject(s3BucketName, key, convertedPayload);
		String url = String.format("s3://%s/%s", s3BucketName, key);
		logger.info(String.format("wrote content to location: %s", url));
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
		return enrichedAttributes != null && enrichedAttributes.isBookingWithMigratedParties();
	}

}
