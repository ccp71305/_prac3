package com.inttra.mercury.booking.service;

import com.inttra.mercury.booking.dao.BookingDao;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.util.MessageSupport;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.inject.Inject;
import javax.inject.Singleton;

/** Logic for deriving booking records from inputs. */
@Singleton
public class BookingLocator {

    private static final MessageSupport messages = new MessageSupport("BookingLocator");

    private BookingDao bookingDao;

    @Inject
    public BookingLocator(BookingDao bookingDao) {
        this.bookingDao = bookingDao;
    }

    public Booking findByBookerIdAndShipmentId(String submitterId, String shipmentId, Contract input)
        throws Exception {
        List<Booking> bookings = bookingDao.findBySubmitterIdAndShipmentId(submitterId, shipmentId);
        if (bookings.isEmpty()) {
            return null;
        } else if (bookings.size() == 1) {
            return bookings.get(0);
        } else {
            List<Booking> active =
                bookings.stream().filter(x -> x.getState().isActive()).collect(Collectors.toList());
            if (active.size() == 1) {
                return active.get(0);
            } else {
                // UR-1: For Bookings, Shipment ID must be Unique among all Active bookings for the booking
                // Submitter company.
                throw new IllegalStateException(
                    messages.resolveMessage(
                        "UR-1", MessageSupport.newELContext("bookerId", submitterId, "input", input)));
            }
        }
    }

    public Booking findByCarrierIdAndCarrierReferenceNumber(
        String carrierId, String carrierReferenceNumber, Contract input) throws Exception {
        List<Booking> bookings =
            bookingDao.findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber);
        if (bookings.isEmpty()) {
            return null;
        } else if (bookings.size() == 1) {
            return bookings.get(0);
        } else {
            // UR-3: The combination of Carrier ID and Booking Number must resolve to no more than one
            // booking record.
            throw new IllegalStateException(
                messages.resolveMessage(
                    "UR-2", MessageSupport.newELContext("carrierId", carrierId, "input", input)));
        }
    }

    /**
     * Gets the booking referenced by the supplied input and resolved carrier/submitter IDs, if
     * present.
     */
    public Booking getBooking(String carrierId, String submitterId, Contract input) throws Exception {

        String bookingId = input.getBookingId();

        if (bookingId != null) {
            Optional<Booking> booking = bookingDao.findOne(bookingId);
            if (booking.isPresent()) {
                return booking.get();
            } else {
                // UR-3: INTTRA Ref provided must reference a single booking assigned to the carrier.
                throw new IllegalArgumentException(
                    messages.resolveMessage(
                        "UR-3",
                        MessageSupport.newELContext(
                            "carrierId", carrierId, "bookerId", submitterId, "input", input)));
            }
        } else if (BookingState.CARRIER_STATUSES.contains(input.getBookingStateValue())) {
            String carrierReferenceNumber = input.getCarrierReferenceNumber();
            if (carrierId != null && carrierReferenceNumber != null) {
                return findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber, input);
            } else {
                return null;
            }
        } else {
            String shipmentId = input.getShipmentId();
            if (submitterId != null && shipmentId != null) {
                return findByBookerIdAndShipmentId(submitterId, shipmentId, input);
            } else {
                return null;
            }
        }
    }
}
