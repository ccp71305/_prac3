package com.inttra.mercury.cargo.visibility.dao;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.common.base.Strings;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.cargo.visibility.model.BookingDetailVisibility;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.ListIterator;
import java.util.Optional;

@Slf4j
public class BookingDao extends DynamoDBCrudRepository<BookingDetailVisibility, DynamoHashAndSortKey<String, String>> {

    @Inject
    public BookingDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper, dynamoDBMapperConfig, DynamoRepositoryConfig.builder().domainType(BookingDetailVisibility.class).build());
    }

    public List<BookingDetail> findByInttraReferenceNumber(String inttraReferenceNumber) {
        List<BookingDetail> result = new ArrayList<>();
        if (inttraReferenceNumber != null) {
            List<BookingDetailVisibility> inttraRefIdxBkDetails = findByInttraReferenceNumberFromInttraRefIndex(inttraReferenceNumber);
            sortBookingDetailsDynamo(inttraRefIdxBkDetails);

            BookingDetail lastCarrierVersion = lastCarrierVersion(inttraRefIdxBkDetails);
            BookingDetail lastCustomerVersion = lastCustomerVersion(inttraRefIdxBkDetails);

            if (lastCarrierVersion != null) {
                BookingDetail bookingDetail = findBookingDetail(lastCarrierVersion.getBookingId(),
                        lastCarrierVersion.getSequenceNumber());
                if (bookingDetail != null) {
                    log.debug("Found Carrier Booking [Hash: {}, Seq: {}]", bookingDetail.getHashKey(), bookingDetail.getSequenceNumber() );
                    result.add(bookingDetail);
                } else {
                    log.warn("Did not find Carrier Booking for Booking Id: {}, Carrier Version: {}", lastCarrierVersion.getBookingId(), lastCarrierVersion.getSequenceNumber() );
                }
            }
            if (lastCustomerVersion != null) {
                BookingDetail bookingDetail = findBookingDetail(lastCustomerVersion.getBookingId(),
                        lastCustomerVersion.getSequenceNumber());
                if (bookingDetail != null) {
                    log.debug("Found Customer Booking [Hash: {}, Seq: {}]", bookingDetail.getHashKey(), bookingDetail.getSequenceNumber() );
                    result.add(bookingDetail);
                } else {
                    log.warn("Did not find Customer Booking for Booking Id: {}, Customer Version: {}", lastCustomerVersion.getBookingId(),
                            lastCustomerVersion.getSequenceNumber());
                }
            }
        }
        sortBookingDetails(result);
        return result;
    }

    private static void sortBookingDetailsDynamo(List<BookingDetailVisibility> inttraRefIdxBkDetails) {
        inttraRefIdxBkDetails.sort((bookingDetail1, bookingDetail2) -> {
            long sequenceNumber1 = Long.parseLong(bookingDetail1.getSequenceNumber().split("_")[1]);
            long sequenceNumber2 = Long.parseLong(bookingDetail2.getSequenceNumber().split("_")[1]);
            return Long.compare(sequenceNumber1, sequenceNumber2);
        });
    }

    private static void sortBookingDetails(List<BookingDetail> inttraRefIdxBkDetails) {
        inttraRefIdxBkDetails.sort((bookingDetail1, bookingDetail2) -> {
            long sequenceNumber1 = Long.parseLong(bookingDetail1.getSequenceNumber().split("_")[1]);
            long sequenceNumber2 = Long.parseLong(bookingDetail2.getSequenceNumber().split("_")[1]);
            return Long.compare(sequenceNumber1, sequenceNumber2);
        });
    }

    public Optional<Booking> findBookingByInttraReference(String inttraReference) {
        List<BookingDetail> details = findByInttraReferenceNumber(inttraReference);
        if (details != null && !details.isEmpty()) {
            return Optional.of(new Booking(details));
        } else {
            return Optional.empty();
        }
    }

    private List<BookingDetailVisibility> findByInttraReferenceNumberFromInttraRefIndex(String inttraReferenceNumber) {
        return (Strings.isNullOrEmpty(inttraReferenceNumber))
                ? Collections.emptyList()
                : query(BookingDetail.INTTRA_REFERENCE_NUMBER_INDEX, inttraReferenceNumber,
                null, "inttraReferenceNumber = :hashKeyValue");
    }

    private BookingDetail lastCarrierVersion(List<BookingDetailVisibility> details) {
        ListIterator<BookingDetailVisibility> listIterator = details.listIterator(details.size());
        while (listIterator.hasPrevious()) {
            BookingDetailVisibility bookingDetail = listIterator.previous();
            if (bookingDetail.getSequenceNumber().contains("CONFIRM"))
                return bookingDetail;
        }
        return null;
    }

    private BookingDetail lastCustomerVersion(List<BookingDetailVisibility> details) {
        ListIterator<BookingDetailVisibility> listIterator = details.listIterator(details.size());
        while (listIterator.hasPrevious()) {
            BookingDetailVisibility bookingDetail = listIterator.previous();
            if (bookingDetail.getSequenceNumber().contains("REQUEST") || bookingDetail.getSequenceNumber().contains("AMEND"))
                return bookingDetail;
        }
        return null;
    }

    private BookingDetailVisibility findBookingDetail(String bookingId, String sequenceNumber) {
        List<BookingDetailVisibility> bookingDetails =
                query(bookingId, sequenceNumber, "bookingId = :hashKeyValue and sequenceNumber = :sortKeyValue");
        if (bookingDetails != null && !bookingDetails.isEmpty())
            return bookingDetails.get(0);
        return null;
    }
}