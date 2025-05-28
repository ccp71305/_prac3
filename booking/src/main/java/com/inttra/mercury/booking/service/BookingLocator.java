package com.inttra.mercury.booking.service;

import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.exceptions.BookingNotFoundException;
import com.inttra.mercury.booking.exceptions.ResolutionException;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.util.MessageSupport;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Logic for deriving booking records from inputs.
 */
@Singleton
@Slf4j
public class BookingLocator {

    static final String CODE_206084 = "206084";
    static final String CODE_224002 = "224002";
    static final String CODE_224160 = "224160";
    static final String CODE_224003 = "224003";
    static final String CODE_221005 = "221005";
    
    private static final MessageSupport messages = new MessageSupport("BookingLocator");
    private BookingDetailDao bookingDetailDao;

    @Inject
    public BookingLocator(BookingDetailDao bookingDetailDao) {
        this.bookingDetailDao = bookingDetailDao;
    }

    public Booking findByBookingId(String bookingId) {
        List<BookingDetail> details = bookingDetailDao.findByBookingId(bookingId);
        if (details.size() > 0) {
            return new Booking(details);
        } else {
            return null;
        }
    }


    public List<Booking> findByBookerIdAndShipmentId(String submitterId, String shipmentId) {

        List<Booking> bookings = bookingDetailDao.findBySubmitterIdAndShipmentId(submitterId, shipmentId)
                .stream()
                .collect(Collectors.groupingBy(x -> x.getBookingId()))
                .values()
                .stream()
                .map(details -> new Booking(details))
                .filter(booking -> !booking.isCoreBooking())
                .collect(Collectors.toList());

        return bookings;

    }

    public List<Booking> findByBookerIdAndShipmentIdIncludeCoreBooking(String submitterId, String shipmentId) {
        return bookingDetailDao.findBySubmitterIdAndShipmentId(submitterId, shipmentId)
                .stream()
                .collect(Collectors.groupingBy(BookingDetail::getBookingId))
                .values()
                .stream()
                .map(Booking::new)
                .collect(Collectors.toList());
    }

    public List<Booking> findByCarrierIdAndCarrierReferenceNumber(String carrierId, String carrierReferenceNumber) {

        List<Booking> bookings = bookingDetailDao.findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber)
                .stream()
                .collect(Collectors.groupingBy(x -> x.getBookingId()))
                .values()
                .stream()
                .map(details -> new Booking(details))
                .filter(booking -> booking.calcCarrierReferenceNumber() != null && booking.calcCarrierReferenceNumber().equals(carrierReferenceNumber))                
                .collect(Collectors.toList());

        return bookings;

    }

    public List<Booking> findActiveBookingsByCarrierIdAndCarrierReferenceNumber(String carrierId, String carrierReferenceNumber) {
        List<Booking> bookings = bookingDetailDao.findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber)
            .stream()
            .collect(Collectors.groupingBy(x -> x.getBookingId()))
            .values()
            .stream()
            .map(details -> new Booking(details))
            .filter(booking -> booking.calcState().isActive())
            .filter(booking -> !booking.isCoreBooking())
            .collect(Collectors.toList());
        return bookings;
    }

    public Booking  findByInttraReferenceNumber(String inttraReferenceNumber) {
        List<BookingDetail> details = bookingDetailDao.findByInttraReferenceNumber(inttraReferenceNumber);
        if (details.size() > 0) {
            return new Booking(details);
        }
        // UR-3: INTTRA Ref provided must reference a single booking assigned to the carrier.
        throw new BookingNotFoundException(CODE_206084, messages.resolveMessage(CODE_206084,
                MessageSupport.newELContext("inttraReference", inttraReferenceNumber)),
                null, null);
    }

    /**
     * Gets the booking referenced by the supplied input and resolved carrier/submitter IDs, if
     * present.
     */
    public Booking getBooking(String carrierId, String bookerId, Contract input) {

        String inttraReference = input.getInttraReference();
        if (inttraReference != null) {
            // if INTTRA ref is provided, use it to unambigously locate the booking.
            // Fail if the supplied reference doesn't match an existing booking.
            List<BookingDetail> details = bookingDetailDao.findByInttraReferenceNumber(inttraReference);
            if (details != null && details.size() > 0) {
                return new Booking(details);
            } else {
                throw new BookingNotFoundException(CODE_206084, messages.resolveMessage(CODE_206084,
                        MessageSupport.newELContext("inttraReference", inttraReference)),
                        input, null);
            }
        } else if (BookingState.CARRIER_STATUSES.contains(input.getBookingStateValue())) {
            return findBookingForCarrierMessage(carrierId, input);
        } else {
            return findBookingForRequesterMessage(bookerId, input);
        }
    }

    public Booking findBookingForRequesterMessage(String bookerId, Contract input) {
        String shipmentId = input.getShipmentId();
        if (bookerId != null && shipmentId != null) {
            List<Booking> bookings = findByBookerIdAndShipmentId(bookerId, shipmentId);

            // Get only active bookings when shipmentId is provided.
            bookings = bookings.stream()
                    .filter(x -> x.calcState().isActive())
                    .collect(Collectors.toList());

            if (bookings.isEmpty()) {
                if (input.getBookingStateValue() == BookingState.REQUEST) {
                    return null;
                } else {
                    throw new BookingNotFoundException(CODE_221005, messages.resolveMessage(CODE_221005,
                            MessageSupport.newELContext("action",
                                    input.getBookingStateValue() == null ? "" : input.getBookingStateValue().getEmailTitle(),
                                    "shipmentId", shipmentId)),
                            input, null);
                }
            } else {
                if (input.getBookingStateValue() == BookingState.REQUEST) {
                    throw new ResolutionException("221001", messages.resolveMessage("221001",
                            MessageSupport.newELContext("bookerId", bookerId, "input", input)), input, null);
                }
                if (bookings.size() == 1) {
                    return bookings.get(0);
                } else {
                    List<Booking> active = bookings.stream().filter(x -> x.calcState().isActive()).collect(Collectors.toList());
                    if (active.size() == 1) {
                        return active.get(0);
                    } else {
                        // 221006: For Bookings, if Shipment ID is not Unique among all Active bookings for the booking
                        // Submitter company, OCBN or INTTRA Ref# must be provided
                        if (StringUtils.isBlank(input.getCarrierReferenceNumber())) {
                            throw new ResolutionException("221006", messages.resolveMessage("221006",
                                    MessageSupport.newELContext("bookingState", input.getBookingStateValue().getEmailTitle(),
                                            "bookingState1", input.getBookingStateValue().getDisplayCode(),
                                            "shipmentId", shipmentId)), input, null);
                        }  else {
                            List<Booking> activeFiltered = active.stream()
                                    .filter(Objects::nonNull)
                                    .filter(x -> x.getCarrierReferenceNumber() != null && x.getCarrierReferenceNumber().equals(input.getCarrierReferenceNumber()))
                                    .collect(Collectors.toList());

                            if (activeFiltered.size() == 1) {
                                return activeFiltered.get(0);
                            } else {
                                throw new ResolutionException("221103", messages.resolveMessage("221103",
                                        MessageSupport.newELContext("bookingState", input.getBookingStateValue().getEmailTitle(),
                                                "bookingNumber", input.getCarrierReferenceNumber(),
                                                "shipmentId", shipmentId)), input, null);

                            }
                        }
                    }
                }
            }
        } else {
            if (BookingState.REQUEST == input.getBookingStateValue()) {
                return null;
            } else {
                throw new ResolutionException(CODE_224003, messages.resolveMessage(
                        CODE_224003, MessageSupport.newELContext()),
                        input, null);
            }
        }
    }

    public Booking findBookingForCarrierMessage(String carrierId, Contract input) {

        // TODO: need to revisit this once the specs for non-INTTRA are
        // more fully developed; for now (8/2018) bookings w/o INTTRA ref are suppressed
        // by the BookingProcessorTask.

        // if no INTTRA ref is provided, and we're processing a carrier message, try to
        // locate a booking by the carrier reference number, or in the case of splits,
        // the original carrier reference number. Fail unless the supplied reference
        // matches exactly one booking.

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
        } else {
            if (BookingState.CONFIRM == input.getBookingStateValue()) {
                throw new ResolutionException(CODE_224160, messages.resolveMessage(
                        CODE_224160, MessageSupport.newELContext()),
                        input, null);
            } else {
                throw new ResolutionException(CODE_224002, messages.resolveMessage(
                        CODE_224002, MessageSupport.newELContext("bookingState", input.getBookingStateValue().getDisplayCode())),
                        input, null);
            }
        }
    }

    public List<BookingDetail> findLatestCarrierAndCustomerVersions(String inttraReferenceNumber) {
        return Optional.ofNullable(bookingDetailDao.findLatestCarrierAndCustomerVersions(inttraReferenceNumber))
                .orElseThrow(() -> new BookingNotFoundException(CODE_206084,
                        messages.resolveMessage(CODE_206084, MessageSupport.newELContext("inttraReference", inttraReferenceNumber)))
                );
    }
}
