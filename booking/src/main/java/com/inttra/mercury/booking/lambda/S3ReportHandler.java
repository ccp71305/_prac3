package com.inttra.mercury.booking.lambda;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.OperationType;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.amazonaws.services.s3.AmazonS3;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.reporting.ReportBookingDetail;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.OffsetDateTime;
import java.time.temporal.ChronoField;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static com.inttra.mercury.booking.lambda.HandlerSupport.configureLogging;
import static com.inttra.mercury.booking.lambda.HandlerSupport.extractDynamoDbEvent;
import static com.inttra.mercury.booking.lambda.HandlerSupport.extractSns;
import static com.inttra.mercury.booking.lambda.HandlerSupport.getDefaultS3Client;
import static com.inttra.mercury.booking.lambda.HandlerSupport.getenv;
import static com.inttra.mercury.booking.lambda.HandlerSupport.newBookingDetailDao;
import static com.inttra.mercury.booking.lambda.HandlerSupport.newObjectMapper;
import static com.inttra.mercury.util.JsonSupport.toS3Json;

public class S3ReportHandler {

    private static final Logger logger = LoggerFactory.getLogger(S3ArchiveHandler.class);

    static {
        configureLogging();
    }

    public static final String BK_S3_REPORT_BUCKET_PROPERTY = "bkS3ReportBucket";

    public static final String MAX_RETRIES_PROPERTY = "maxRetries";

    private ObjectMapper objectMapper;

    private String bkS3ReportBucket;

    private AmazonS3 s3;

    private BookingDetailDao bookingDetailDao;

    public S3ReportHandler() {
        this(newBookingDetailDao(), getenv(BK_S3_REPORT_BUCKET_PROPERTY, Function.identity())
            , getDefaultS3Client(getenv(MAX_RETRIES_PROPERTY, Integer::parseInt, 5)));
    }

    public S3ReportHandler(BookingDetailDao bookingDetailDao, String bkS3ReportBucket, AmazonS3 s3) {
        this.objectMapper = newObjectMapper();
        this.bkS3ReportBucket = bkS3ReportBucket;
        this.s3 = s3;
        this.bookingDetailDao = bookingDetailDao;
    }

    public boolean handle(SQSEvent sqsEvent) {
        for (SQSEvent.SQSMessage sqsMessage : sqsEvent.getRecords()) {
            SNSEvent.SNS sns = extractSns(objectMapper, sqsMessage);
            DynamodbEvent dynamoDbEvent = extractDynamoDbEvent(objectMapper, sns);
            for (DynamodbEvent.DynamodbStreamRecord dynamoDbRecord : dynamoDbEvent.getRecords()) {
                if (OperationType.INSERT.equals(OperationType.fromValue(dynamoDbRecord.getEventName()))) {
                    Map<String, AttributeValue> keys = dynamoDbRecord.getDynamodb().getKeys();
                    String bookingId = keys.get("bookingId").getS();
                    String sequenceNumber = keys.get("sequenceNumber").getS();
                    Booking booking = getBooking(bookingId);
                    ReportBookingDetail reportBookingDetail = new ReportBookingDetail(booking, sequenceNumber);
                    writeToS3(reportBookingDetail);
                }
            }
        }
        return true;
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

    private final String calcKey(OffsetDateTime instant, String bookingId, String sequenceNumber) {
        return String.format("%d/%02d/%02d/%02d/%s_%s",
                instant.get(ChronoField.YEAR),
                instant.get(ChronoField.MONTH_OF_YEAR),
                instant.get(ChronoField.DAY_OF_MONTH),
                instant.get(ChronoField.HOUR_OF_DAY),
                bookingId,
                sequenceNumber);
    }

    private void writeToS3(ReportBookingDetail bookingDetail) {
        if (bookingDetail != null && bookingDetail.getAudit() != null ) {
            String key = calcKey(bookingDetail.getAudit().getCreatedDateUtc(), bookingDetail.getBookingId(), bookingDetail.getSequenceNumber());
            s3.putObject(bkS3ReportBucket, key, toS3Json(bookingDetail));
            String url = String.format("s3://%s/%s", bkS3ReportBucket, key);
            logger.info(String.format("Wrote %s", url));
        }
    }
}
