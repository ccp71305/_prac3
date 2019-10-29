package com.inttra.mercury.bkfeed.dao;

import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
public class BookingLocator {

    private BookingDao bookingDao;

    @Inject
    public BookingLocator(BookingDao bookingDao) {
        this.bookingDao = bookingDao;
    }

    public Booking findBookingForRequesterMessage(String bookerId, Contract input) {
        String shipmentId = input.getShipmentId();
        if (bookerId != null && shipmentId != null) {
            List<Booking> bookings = findByBookerIdAndShipmentId(bookerId, shipmentId);

            // Get only active bookings when shipmentId is provided.
            bookings = bookings.stream()
                    .filter(x -> x.calcState().isActive())
                    .collect(Collectors.toList());
            if(bookings.size() > 1) {
                bookings = bookings.stream()
                        .filter(x -> x.getCarrierReferenceNumber().equals(input.getCarrierReferenceNumber()))
                        .collect(Collectors.toList());
            }
            return bookings.stream().findFirst().orElse(null);
        }
        return null;
    }

    public List<Booking> findByBookerIdAndShipmentId(String submitterId, String shipmentId) {
        List<Booking> bookings = bookingDao.findBySubmitterIdAndShipmentId(submitterId, shipmentId)
                .stream()
                .collect(Collectors.groupingBy(x -> x.getBookingId()))
                .values()
                .stream()
                .map(details -> new Booking(details))
                .collect(Collectors.toList());
        return bookings;
    }

    public Booking findBookingForCarrierMessage(String carrierId, Contract input) {
        String carrierReferenceNumber = input.getCarrierReferenceNumber();
        String originalCarrierReferenceNumber = input.calcCarrierSourceBookingNumber();
        String carrierReferenceNumberToUse = input.isSplit() ? originalCarrierReferenceNumber : carrierReferenceNumber;
        if (carrierId != null && carrierReferenceNumberToUse != null) {
            List<Booking> bookings = findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumberToUse);
            if (bookings.isEmpty()) {
                return null;
            } else if (bookings.size() == 1) {
                return bookings.get(0);
            } else {
                // Issue happens when non-inttra booking with the same carrierReferenceNumber is saved, and dynamodb is not able to check uniqueness(Strong consistency) on GSI
                // So basically it is not abel to make sure the one to one relationship between inttraRef and CarrierReferenceNumber when multiple requests come in within a very short time.
                // The temporary solution is to return the latest booking.
                // TODO: how to prevent duplicate happens or remove duplicate?
                bookings.sort(Comparator.comparing(Booking::calcCreatedDateUtc).thenComparing(Booking::getInttraReferenceNumber));
                Booking booking = bookings.get(bookings.size() - 1);
                log.error("Duplicate booking for carrier reference number {}, return the latest booking {}", carrierReferenceNumberToUse, booking.getInttraReferenceNumber());
                return booking;
            }
        }
        return null;
    }

    public List<Booking> findByCarrierIdAndCarrierReferenceNumber(String carrierId, String carrierReferenceNumber) {

        List<Booking> bookings = bookingDao.findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber)
                .stream()
                .collect(Collectors.groupingBy(x -> x.getBookingId()))
                .values()
                .stream()
                .map(details -> new Booking(details))
                .filter(booking -> booking.calcCarrierReferenceNumber() != null && booking.calcCarrierReferenceNumber().equals(carrierReferenceNumber))
                .collect(Collectors.toList());

        return bookings;

    }

    public Booking findByInttraReferenceNumber(String inttraReferenceNumber) {
        List<BookingDetail> details = bookingDao.findByInttraReferenceNumber(inttraReferenceNumber);
        if (details.size() > 0) {
            return new Booking(details);
        }
        return null;
    }

    public Booking getBooking(Contract input) {
        String inttraReference = input.getInttraReference();
        if (inttraReference != null) {
            return findByInttraReferenceNumber(inttraReference);
        } else if (BookingState.CARRIER_STATUSES.contains(input.getBookingStateValue())) {
            return findBookingForCarrierMessage(input.getCarrierId(), input);
        } else {
            return findBookingForRequesterMessage(input.getBookerId(), input);
        }
    }
}
