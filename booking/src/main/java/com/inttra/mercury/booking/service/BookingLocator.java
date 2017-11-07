package com.inttra.mercury.booking.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.inject.Inject;

import com.inttra.mercury.booking.dao.BookingDao;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingAction;
import com.inttra.mercury.booking.model.Input;

/**
 * Logic for deriving booking records from inputs.
 */
public class BookingLocator {
	
	private BookingDao bookingDao;
	
	@Inject
	public BookingLocator(BookingDao bookingDao) {
		this.bookingDao = bookingDao;
	}

	public Booking findBySubmitterIdAndShipmentId(String submitterId, String shipmentId) throws Exception {
		List<Booking> bookings = bookingDao.findBySubmitterIdAndShipmentId(submitterId, shipmentId);
		if (bookings.isEmpty()) {
			return null;
		}
		else if (bookings.size() == 1) {
			return bookings.get(0);
		}
		else {
			List<Booking> active = bookings.stream().filter(x -> x.getState().isActive()).collect(Collectors.toList());
			if (active.size() == 1) {
				return active.get(0);
			}
			else {
				throw new IllegalStateException(String.format("Multiple bookings (%d) found for submitter %s, shipment id %s", bookings.size(), submitterId, shipmentId));
			}
		}
	}
	
	public Booking findByCarrierIdAndCarrierReferenceNumber(String carrierId, String carrierReferenceNumber) throws Exception {
		List<Booking> bookings = bookingDao.findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber);
		if (bookings.isEmpty()) {
			return null;
		}
		else if (bookings.size() == 1) {
			return bookings.get(0);
		}
		else {
			throw new IllegalStateException(String.format("Multiple bookings (%d) found for carrier %s, carrier reference number %s", bookings.size(), carrierId, carrierReferenceNumber));
		}
	}
	
	public Booking getBooking(String carrierId, String submitterId, Input input) throws Exception {

		String bookingId = input.getBookingId();

		if (bookingId != null) {
			Optional<Booking> booking = bookingDao.findOne(bookingId);
			if (booking.isPresent()) {
				return booking.get();
			}
			else {
				return null;
			}
		}
		else if (BookingAction.CARRIER_ACTIONS.contains(input.getAction())) {
			String carrierReferenceNumber = input.getCarrierReferenceNumber();
			if (carrierId != null && carrierReferenceNumber != null) {
				return findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber);
			}
			else {
				return null;
			}
		}
		else {
			String shipmentId = input.getShipmentId();
			if (submitterId != null && shipmentId != null) {
				return findBySubmitterIdAndShipmentId(shipmentId, submitterId);
			}
			else {
				return null;
			}
		}
	}
	
}
