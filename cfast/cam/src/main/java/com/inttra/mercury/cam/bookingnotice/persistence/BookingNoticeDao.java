package com.inttra.mercury.cam.bookingnotice.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.QueryResultPage;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.google.common.collect.ImmutableMap;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.ExceptionIndexKeyFactory;
import com.inttra.mercury.cam.core.converter.LocalDateTimeConverters;
import com.inttra.mercury.cam.core.repository.AbstractDynamoDBRepository;
import com.inttra.mercury.cam.core.tenant.TenantContext;

import javax.inject.Inject;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

class BookingNoticeDao extends AbstractDynamoDBRepository<BookingNotice, String> {
    private final ExceptionIndexKeyFactory exceptionIndexKeyFactory;
    private final PageCursorEncoder pageCursorEncoder;

    private final LocalDateTimeConverters.OptionalTimeTypeConverter localDateTimeConverter =
            new LocalDateTimeConverters.OptionalTimeTypeConverter();

    @Inject
    public BookingNoticeDao(
            DynamoDBMapper dynamoDBMapper,
            ExceptionIndexKeyFactory exceptionIndexKeyFactory, PageCursorEncoder pageCursorEncoder) {
        super(dynamoDBMapper.newTableMapper(BookingNotice.class));
        this.exceptionIndexKeyFactory = exceptionIndexKeyFactory;
        this.pageCursorEncoder = pageCursorEncoder;
    }

    List<BookingNotice> getBookingNoticesByFreightForwarderRef(String freightForwarderReference) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":freightForwarderReference", new AttributeValue().withS(freightForwarderReference));

        final DynamoDBQueryExpression<BookingNotice> queryExpression = new DynamoDBQueryExpression<BookingNotice>()
                .withIndexName("globalFreightForwarderReference-index")
                .withConsistentRead(false)
                .withKeyConditionExpression("freightForwarderReference = :freightForwarderReference")
                .withExpressionAttributeValues(eav);

        return query(queryExpression);
    }

    List<BookingNotice> getBookingNoticesByINTTRARef(String inttraReference) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":inttraReference", new AttributeValue().withS(inttraReference));

        final DynamoDBQueryExpression<BookingNotice> queryExpression = new DynamoDBQueryExpression<BookingNotice>()
                .withIndexName("globalInttraReference-index")
                .withConsistentRead(false)
                .withKeyConditionExpression("inttraReference = :inttraReference")
                .withExpressionAttributeValues(eav);

        return query(queryExpression);
    }

    List<BookingNotice> getBookingNoticesByCarrierBookingNumber(String carrierBookingNumber) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":carrierBookingNumber", new AttributeValue().withS(carrierBookingNumber));

        final DynamoDBQueryExpression<BookingNotice> queryExpression = new DynamoDBQueryExpression<BookingNotice>()
                .withIndexName("globalCarrierBookingNumber-index")
                .withConsistentRead(false)
                .withKeyConditionExpression("carrierBookingNumber = :carrierBookingNumber")
                .withExpressionAttributeValues(eav);

        return query(queryExpression);
    }

    List<BookingNotice> getBookingNoticesByTrackingId(String trackingId) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":trackingId", new AttributeValue().withS(trackingId));

        final DynamoDBQueryExpression<BookingNotice> queryExpression = new DynamoDBQueryExpression<BookingNotice>()
                .withIndexName("trackingId-index")
                .withConsistentRead(false)
                .withKeyConditionExpression("trackingId = :trackingId")
                .withExpressionAttributeValues(eav);

        return query(queryExpression);
    }

    PaginatedResult<List<BookingNotice>> findExceptionsByYearAndWeek(
            TenantContext tenantContext, LocalDate from, LocalDate to,
            Optional<Integer> pageSize, Optional<String> pageCursor) {
        String exceptionsHashKey = exceptionIndexKeyFactory.createHashKeyForNonDismissedExceptions(tenantContext);

        DynamoDBQueryExpression<BookingNotice> queryExpression = new DynamoDBQueryExpression<BookingNotice>()
                .withIndexName(BookingNotice.EXCEPTIONS_INDEX)
                .withConsistentRead(false)
                .withScanIndexForward(false)
                .withLimit(pageSize.orElse(null))
                .withExclusiveStartKey(pageCursor.map(pageCursorEncoder::decode).orElse(null))
                .withKeyConditionExpression("exceptionsIndexHashKey = :hashKey and submittedDateUtc between :rangeKeyFrom and :rangeKeyTo")
                .withExpressionAttributeValues(
                        ImmutableMap.of(
                                ":hashKey", new AttributeValue().withS(exceptionsHashKey),
                                ":rangeKeyFrom", new AttributeValue().withS(
                                        localDateTimeConverter.convert(from.atStartOfDay())),
                                ":rangeKeyTo", new AttributeValue().withS(
                                        localDateTimeConverter.convert(to.plusDays(1).atStartOfDay()))
                        )
                );

        QueryResultPage<BookingNotice> queryResultPage = tableMapper.queryPage(queryExpression);

        boolean hasNextPage = queryResultPage.getLastEvaluatedKey() != null;
        return PaginatedResult.<List<BookingNotice>>builder()
                .cursorNextPage(hasNextPage ? pageCursorEncoder.encode(queryResultPage.getLastEvaluatedKey()) : null)
                .hasNextPage(hasNextPage)
                .result(tableMapper.batchLoad(queryResultPage.getResults()))
                .build();
    }
}
