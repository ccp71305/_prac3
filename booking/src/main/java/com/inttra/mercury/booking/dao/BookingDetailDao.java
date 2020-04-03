package com.inttra.mercury.booking.dao;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.Comparator;
import java.util.List;
import java.util.ListIterator;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Slf4j
public class BookingDetailDao extends DynamoDBCrudRepository<BookingDetail, DynamoHashAndSortKey<String, String>> {

    public final static int NO_OF_CONFIRMATIONS_TO_RETAIN = 10;

    @Inject
    public BookingDetailDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
                dynamoDBMapperConfig,
                DynamoRepositoryConfig
                        .builder()
                        .domainType(BookingDetail.class)
                        .build()
        );
    }

    public List<BookingDetail> findByBookingIds(Set<String> bookingIds) {
        return bookingIds.stream()
                .flatMap(bookingId -> findByBookingId(bookingId).stream())
                .collect(Collectors.toList());
    }

    public List<BookingDetail> findByBookingId(String bookingId) {
        List<BookingDetail> bookingDetails = query(bookingId, "bookingId = :hashKeyValue", DYNAMO_READ_BEHAVIOUR.CONSISTENT);
        return trimBookingVersionsList(bookingDetails);
    }


    public BookingDetail findBookingDetail(String bookingId, String sequenceNumber) {
        List<BookingDetail> bookingDetails =
                query(bookingId, sequenceNumber, "bookingId = :hashKeyValue and sequenceNumber = :sortKeyValue"
                        , DYNAMO_READ_BEHAVIOUR.CONSISTENT);
        if (bookingDetails != null && bookingDetails.size() > 0)
            return bookingDetails.get(0);
        return null;
    }

    public List<BookingDetail> findByInttraReferenceNumber(String inttraReferenceNumber) {
        List<BookingDetail> details = query(BookingDetail.INTTRA_REFERENCE_NUMBER_INDEX, inttraReferenceNumber,
                null, "inttraReferenceNumber = :hashKeyValue", DYNAMO_READ_BEHAVIOUR.NOT_CONSISTENT);
        details.sort(Comparator.comparing(BookingDetail::getSequenceNumber));
        details = trimBookingVersionsList(details);
        return details.stream()
                .map(booking -> findBookingDetail(booking.getBookingId(), booking.getSequenceNumber()))
                .collect(Collectors.toList());
    }

    public List<BookingDetail> findByCarrierIdAndCarrierReferenceNumber(String carrierId,
                                                                        String carrierReferenceNumber) {

        List<BookingDetail> details = query(BookingDetail.CARRIER_ID_CARRIER_REFERENCE_NUMBER_INDEX, carrierId,
                carrierReferenceNumber, "carrierId = :hashKeyValue and carrierReferenceNumber = :sortKeyValue", DYNAMO_READ_BEHAVIOUR.NOT_CONSISTENT);
        return findByBookingIds(details.stream().map(BookingDetail::getBookingId).collect(Collectors.toSet()));
    }

    public List<BookingDetail> findBySubmitterIdAndShipmentId(String bookerId, String shipmentId) {

        List<BookingDetail> details = query(BookingDetail.BOOKER_ID_SHIPMENT_ID_INDEX, bookerId,
                shipmentId, "bookerId = :hashKeyValue and shipmentId = :sortKeyValue", DYNAMO_READ_BEHAVIOUR.NOT_CONSISTENT);
        return findByBookingIds(details.stream().map(BookingDetail::getBookingId).collect(Collectors.toSet()));
    }

    public List<BookingDetail> findByCarrierScacAndCarrierReferenceNumber(String carrierScac, String carrierReferenceNumber) {
        List<BookingDetail> details = query(BookingDetail.CARRIER_SCAC_CARRIER_REFERENCE_NUMBER_INDEX, carrierScac,
                carrierReferenceNumber, "carrierScac = :hashKeyValue and carrierReferenceNumber = :sortKeyValue", DYNAMO_READ_BEHAVIOUR.NOT_CONSISTENT);
        return findByBookingIds(details.stream().map(BookingDetail::getBookingId).collect(Collectors.toSet()));
    }

    private int getLastNonConfirmIndex(List<BookingDetail> bookingDetails) {
        ListIterator listIterator = bookingDetails.listIterator(bookingDetails.size());
        while (listIterator.hasPrevious()) {
            if (!((BookingDetail) listIterator.previous()).getSequenceNumber().contains(BookingState.CONFIRM.toString())) {
                return listIterator.nextIndex();
            }
        }
        return -1;
    }

    /**
     * Returns the trimmed list of booking details
     * For some bookings we receive hundreds of confirmations. The large number of versions lead to
     * memory and performance issues. This method trims the booking detail list.
     * This method identifies the latest set of confirmations, and only keeps the
     * first (NO_OF_CONFIRMATIONS_TO_RETAIN / 2) and last (NO_OF_CONFIRMATIONS_TO_RETAIN / 2)
     *
     * @param bookingDetails original list of booking details.
     * @return the trimmed list of booking details
     */
    protected List<BookingDetail> trimBookingVersionsList(List<BookingDetail> bookingDetails) {
        try {
            if (bookingDetails != null && bookingDetails.size() > NO_OF_CONFIRMATIONS_TO_RETAIN) {
                final int lastNotConfirmIndex = getLastNonConfirmIndex(bookingDetails);

                if ((bookingDetails.size() - 1 - lastNotConfirmIndex) > NO_OF_CONFIRMATIONS_TO_RETAIN) {
                    return IntStream.range(0, bookingDetails.size())
                            .filter(index -> (index <= lastNotConfirmIndex + (NO_OF_CONFIRMATIONS_TO_RETAIN / 2))
                                    || (index >= bookingDetails.size() - ((NO_OF_CONFIRMATIONS_TO_RETAIN / 2))))
                            .mapToObj(bookingDetails::get)
                            .collect(Collectors.toList());
                }
            }
        } catch (Exception ex) {
            log.error("Ignoring -  Exception while trimming booking version list ", ex);
        }
        return bookingDetails;
    }
}
