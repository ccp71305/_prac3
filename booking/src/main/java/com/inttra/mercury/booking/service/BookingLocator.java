package com.inttra.mercury.booking.service;

import java.util.List;
import java.util.stream.Collectors;

import javax.inject.Inject;
import javax.inject.Singleton;

import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.exceptions.AuthorizationException;
import com.inttra.mercury.booking.exceptions.ResolutionException;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.util.MessageSupport;
import org.apache.commons.lang.StringUtils;

/** Logic for deriving booking records from inputs. */
@Singleton
public class BookingLocator {

    private static final MessageSupport messages = new MessageSupport("BookingLocator");

    static final String CODE_206084 = "206084";
    static final String CODE_224002 = "224002";

    private BookingDetailDao bookingDetailDao;

    @Inject
    public BookingLocator(BookingDetailDao bookingDetailDao) {
        this.bookingDetailDao = bookingDetailDao;
    }

    public Booking findByBookingId(String bookingId) {
        List<BookingDetail> details = bookingDetailDao.findByBookingId(bookingId);
        if (details.size() > 0) {
            return new Booking(details);
        }
        else{
        	return null;
        }
    }

    public Booking findByInttraReferenceNumber(String inttraReferenceNumber) {
        List<BookingDetail> details = bookingDetailDao.findByInttraReferenceNumber(inttraReferenceNumber);
        if (details.size() > 0) {
            return new Booking(details);
        }
        return null;
    }

    public List<Booking> findByBookerIdAndShipmentId(String submitterId, String shipmentId) {

    	List<Booking> bookings = bookingDetailDao.findBySubmitterIdAndShipmentId(submitterId, shipmentId)
    			.stream()
    			.collect(Collectors.groupingBy(x -> x.getBookingId()))
    			.values()
    			.stream()
    			.map(details -> new Booking(details))
    			.collect(Collectors.toList());

    	return bookings;

    }

    public List<Booking> findByCarrierIdAndCarrierReferenceNumber(String carrierId, String carrierReferenceNumber) {

    	List<Booking> bookings = bookingDetailDao.findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber)
    			.stream()
    			.collect(Collectors.groupingBy(x -> x.getBookingId()))
        		.values()
        		.stream()
        		.map(details -> new Booking(details))
        		.collect(Collectors.toList());

    	return bookings;

    }

    /**
     * Gets the booking referenced by the supplied input and resolved carrier/submitter IDs, if
     * present.
     */
    public Booking getBooking(String carrierId, String bookerId, Contract input) {

        String inttraReference = input.getInttraReference();

    if (inttraReference != null) {
      Booking booking = findByInttraReferenceNumber(inttraReference);
      if (booking != null) {
        return booking;
      } else {
        // UR-3: INTTRA Ref provided must reference a single booking assigned to the carrier.
        throw new AuthorizationException(
            CODE_206084,
            messages.resolveMessage(
                CODE_206084,
                MessageSupport.newELContext("inttraReference", input.getInttraReference())));
      }
    } else if (BookingState.CARRIER_STATUSES.contains(input.getBookingStateValue())) {
            String carrierReferenceNumber = input.getCarrierReferenceNumber();
            if (carrierId != null && carrierReferenceNumber != null) {
            	List<Booking> bookings = findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber);
            	if (bookings.isEmpty()) {
                    return null;
                } else if (bookings.size() == 1) {
                    //return bookings.get(0);
                    throw new ResolutionException(
                            CODE_224002,
                            messages.resolveMessage(
                                    CODE_224002, MessageSupport.newELContext("bookingState", input.getBookingStateValue().name())));
                } else {
                    // UR-3: The combination of Carrier ID and Booking Number must resolve to no more than one
                    // booking record.
                    throw new IllegalStateException(
                        messages.resolveMessage(
                            "UR-2", MessageSupport.newELContext("carrierId", carrierId, "input", input)));
                }
            } else {
                return null;
            }
        } else {
            String shipmentId = input.getShipmentId();
            if (bookerId != null && shipmentId != null) {
            	List<Booking> bookings = findByBookerIdAndShipmentId(bookerId, shipmentId);

                // Get only active bookings when shipmentId is provided.
            	bookings = bookings.stream()
                    .filter(x -> x.calcState().isActive())
                    .collect(Collectors.toList());

            	if (bookings.isEmpty()) {
                    return null;
                } else if (bookings.size() == 1) {
                    return bookings.get(0);
                } else {
                    List<Booking> active = bookings.stream().filter(x -> x.calcState().isActive()).collect(Collectors.toList());
                    if (active.size() == 1) {
                        return active.get(0);
                    } else {
                        // UR-1: For Bookings, Shipment ID must be Unique among all Active bookings for the booking
                        // Submitter company.
                        throw new IllegalStateException(
                            messages.resolveMessage(
                                "UR-1", MessageSupport.newELContext("bookerId", bookerId, "input", input)));
                    }
                }
            } else {
                return null;
            }
        }
    }

    public Booking getBooking(String inttraReference) {
        Booking booking = findByInttraReferenceNumber(inttraReference);
        if (booking != null) {
            return booking;
        } else {
            // UR-3: INTTRA Ref provided must reference a single booking assigned to the carrier.
            throw new AuthorizationException(
                    CODE_206084,
                    messages.resolveMessage(
                            CODE_206084,
                            MessageSupport.newELContext("inttraReference", inttraReference)));
        }
    }
}
