package com.inttra.mercury.booking.lambda;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.OperationType;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent.DynamodbStreamRecord;
import com.amazonaws.services.lambda.runtime.events.SNSEvent.SNS;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.amazonaws.services.lambda.runtime.events.SQSEvent.SQSMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.elasticsearch.ElasticsearchSupport;
import com.inttra.mercury.booking.elasticsearch.IndexedBooking;
import com.inttra.mercury.booking.elasticsearch.Indexer;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.module.JestModule;
import io.searchbox.client.JestClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class IndexerHandler {

    private static final Logger logger = LoggerFactory.getLogger(IndexerHandler.class);

    static {
        HandlerSupport.configureLogging();
    }

    public static final String MAX_RETRIES_PROPERTY = "maxRetries";

    public static final String CONN_TIMEOUT_MILLIS_PROPERTY = "connTimeoutMillis";

    public static final String READ_TIMEOUT_MILLIS_PROPERTY = "readTimeoutMillis";

    public static final String AWS_DEFAULT_REGION_PROPERTY = "AWS_DEFAULT_REGION";

    public static final String ELASTICSEARCH_ENDPOINT_URL_PROPERTY = "elasticsearchEndpointUrl";

    public static final String DYNAMODB_ENVIRONMENT_PROPERTY = "dynamoDbEnvironment";

    public static final String ENABLE_CORE_BOOKING_SEARCH = "enableCoreBookingSearch";

    private static final String SPLIT_CHAR = "_";

    private ObjectMapper objectMapper = HandlerSupport.newObjectMapper();

    private Indexer indexer;

    private BookingDetailDao bookingDetailDao;

    private int maxRetries = 5;

    public IndexerHandler() {
        this(HandlerSupport.newBookingDetailDao(), new Indexer(newJestClient()));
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
        return JestModule.newAwsSigningClient(endpointUrl, region, ElasticsearchSupport.AWS_SERVICE_NAME, connTimeoutMillis, readTimeoutMillis, null); // no retryHandler as this code has its own mechanism
    }

    public boolean handle(SQSEvent sqsEvent) {
        boolean enableCoreBookingSearch = HandlerSupport.getenv(ENABLE_CORE_BOOKING_SEARCH, str -> Boolean.valueOf(str), false);
        for (SQSMessage sqsMessage : sqsEvent.getRecords()) {
            SNS sns = HandlerSupport.extractSns(objectMapper, sqsMessage);
            DynamodbEvent dynamoDbEvent = HandlerSupport.extractDynamoDbEvent(objectMapper, sns);
            for (DynamodbStreamRecord dynamoDbRecord : dynamoDbEvent.getRecords()) {
                Map<String, AttributeValue> keys = dynamoDbRecord.getDynamodb().getKeys();
                String bookingId = keys.get("bookingId").getS();
                String sequenceNumber = keys.get("sequenceNumber").getS();

                switch (OperationType.fromValue(dynamoDbRecord.getEventName())) {
                    case INSERT:
                    case MODIFY:
                        Retry<String, Booking> bookingRetry = new Retry<String, Booking>(maxRetries, this::getBooking);
                        Booking booking = bookingRetry.apply(bookingId);

                        // Do not Index if booking source is core and flag not enabled.
                        if (booking.isCoreBooking() && !enableCoreBookingSearch) {
                            return true;
                        }

                        new Retry<Booking, IndexedBooking>(maxRetries, new Function<Booking, IndexedBooking>() {
                            public IndexedBooking apply(Booking booking) {
                                return indexer.index(booking);
                            }
                        }).apply(booking);
                        break;
                    case REMOVE:
                        new Retry<String, Boolean>(maxRetries, new Function<String, Boolean>() {
                            public Boolean apply(String inttraReferenceNumber) {
                                if (!Strings.isNullOrEmpty(inttraReferenceNumber)) {
                                    indexer.delete(inttraReferenceNumber);
                                }
                                return true;
                            }
                        }).apply(getInttraReferenceNumberFromSequenceNumber(sequenceNumber));
                        break;
                }
            }
        }
        return true;
    }

    private String getInttraReferenceNumberFromSequenceNumber(String sequencNumber) {
        if (!Strings.isNullOrEmpty(sequencNumber)) {
            String[] splitArr = sequencNumber.split(SPLIT_CHAR);
            if (splitArr != null && splitArr.length > 3) {
                return splitArr[3];
            }
        }
        return null;
    }

    Booking getBooking(String bookingId) {
        List<BookingDetail> details = bookingDetailDao.findByBookingId(bookingId);
        if (details != null && !details.isEmpty()) {
            return new Booking(details);
        } else {
            throw new IllegalArgumentException(String.format("Can't find details for booking %s", bookingId));
        }
    }

}
