package com.inttra.mercury.sefeed.dao;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.common.base.Strings;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.ListIterator;

@Slf4j
public class BookingDao extends DynamoDBCrudRepository<BookingDetail, DynamoHashAndSortKey<String, String>> {
    private static final String SPLIT_CHAR = "_";

    @Inject
    public BookingDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
                dynamoDBMapperConfig,
                DynamoRepositoryConfig
                        .builder()
                        .domainType(BookingDetail.class)
                        .build()
        );
    }

    public List<BookingDetail> findByCarrierIdAndCarrierReferenceNumber(String carrierId,
                                                                        String carrierReferenceNumber) {
        List<BookingDetail> result = new ArrayList<>();
        List<BookingDetail> carIdxBkDetails = query(BookingDetail.CARRIER_ID_CARRIER_REFERENCE_NUMBER_INDEX, carrierId,
                carrierReferenceNumber, "carrierId = :hashKeyValue and carrierReferenceNumber = :sortKeyValue");
        if (carIdxBkDetails != null && carIdxBkDetails.size() >= 1 && carIdxBkDetails.get(0) != null) {
            String inttraRef = getInttraReferenceNumberFromSequenceNumber(carIdxBkDetails.get(0).getSequenceNumber());
            String bookingId = carIdxBkDetails.get(0).getBookingId();

            List<BookingDetail> inttraRefIdxBkDetails = findByInttraReferenceNumber(inttraRef);
            Collections.sort(inttraRefIdxBkDetails, new Comparator<BookingDetail>() {
                public int compare(BookingDetail bookingDetail1, BookingDetail bookingDetail2) {
                    long sequenceNumber1 = Long.parseLong(bookingDetail1.getSequenceNumber().split("_")[1]);
                    long sequenceNumber2 = Long.parseLong(bookingDetail2.getSequenceNumber().split("_")[1]);
                    return Long.compare(sequenceNumber1, sequenceNumber2);
                }
            });

            String lastCarrierVersionSequence = lastCarrierVersionSequence(inttraRefIdxBkDetails);
            String lastCustomerVersionSequence = lastCustomerVersionSequence(inttraRefIdxBkDetails);

            if (lastCarrierVersionSequence != null) {
                BookingDetail bookingDetail = findBookingDetail(bookingId, lastCarrierVersionSequence);
                if (bookingDetail != null) {
                    log.debug("Found Carrier Booking [Hash: {}, Seq: {}]", bookingDetail.getHashKey(), bookingDetail.getSequenceNumber() );
                    result.add(bookingDetail);
                } else {
                    log.warn("Did not find Carrier Booking for Booking Id: {}, Carrier Version: {}", bookingId, lastCarrierVersionSequence );
                }
            }
            if (lastCustomerVersionSequence != null) {
                BookingDetail bookingDetail = findBookingDetail(bookingId, lastCustomerVersionSequence);
                if (bookingDetail != null) {
                    log.debug("Found Customer Booking [Hash: {}, Seq: {}]", bookingDetail.getHashKey(), bookingDetail.getSequenceNumber() );
                    result.add(bookingDetail);
                } else {
                    log.warn("Did not find Customer Booking for Booking Id: {}, Customer Version: {}", bookingId, lastCustomerVersionSequence );
                }
            }
        }
        return result;
    }

    private String getInttraReferenceNumberFromSequenceNumber(String sequencNumber) {
        if (!Strings.isNullOrEmpty(sequencNumber)) {
            String[] splitArr = sequencNumber.split(SPLIT_CHAR);
            if (splitArr.length > 3) {
                return splitArr[3];
            }
        }
        return null;
    }

    private String lastCarrierVersionSequence(List<BookingDetail> details) {
        ListIterator<BookingDetail> listIterator = details.listIterator(details.size());
        while (listIterator.hasPrevious()) {
            BookingDetail bookingDetail = listIterator.previous();
            if (bookingDetail.getSequenceNumber().contains("CONFIRM"))
                return bookingDetail.getSequenceNumber();
        }
        return null;
    }

    private String lastCustomerVersionSequence(List<BookingDetail> details) {
        ListIterator<BookingDetail> listIterator = details.listIterator(details.size());
        while (listIterator.hasPrevious()) {
            BookingDetail bookingDetail = listIterator.previous();
            if (bookingDetail.getSequenceNumber().contains("REQUEST") || bookingDetail.getSequenceNumber().contains("AMEND"))
                return bookingDetail.getSequenceNumber();
        }
        return null;
    }

    public List<BookingDetail> findByInttraReferenceNumber(String inttraReferenceNumber) {
        return (Strings.isNullOrEmpty(inttraReferenceNumber))
                ? Collections.emptyList()
                : query(BookingDetail.INTTRA_REFERENCE_NUMBER_INDEX, inttraReferenceNumber,
                null, "inttraReferenceNumber = :hashKeyValue");
    }

    public BookingDetail findBookingDetail(String bookingId, String sequenceNumber) {
        List<BookingDetail> bookingDetails =
                query(bookingId, sequenceNumber, "bookingId = :hashKeyValue and sequenceNumber = :sortKeyValue");
        if (bookingDetails != null && bookingDetails.size() > 0)
            return bookingDetails.get(0);
        return null;
    }
}
