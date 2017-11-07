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

	public Optional<Booking> findBySubmitterIdAndShipmentId(String submitterId, String shipmentId) throws Exception {
		List<Booking> bookings = bookingDao.findBySubmitterIdAndShipmentId(submitterId, shipmentId);
		if (bookings.isEmpty()) {
			return Optional.empty();
		}
		else if (bookings.size() == 1) {
			return Optional.of(bookings.get(0));
		}
		else {
			List<Booking> active = bookings.stream().filter(x -> x.getState().isActive()).collect(Collectors.toList());
			if (active.size() == 1) {
				return Optional.of(active.get(0));
			}
			else {
				throw new IllegalStateException(String.format("Multiple bookings (%d) found for submitter %s, shipment id %s", bookings.size(), submitterId, shipmentId));
			}
		}
	}
	
	public Optional<Booking> findByCarrierIdAndCarrierReferenceNumber(String carrierId, String carrierReferenceNumber) throws Exception {
		List<Booking> bookings = bookingDao.findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber);
		if (bookings.isEmpty()) {
			return Optional.empty();
		}
		else if (bookings.size() == 1) {
			return Optional.of(bookings.get(0));
		}
		else {
			throw new IllegalStateException(String.format("Multiple bookings (%d) found for carrier %s, carrier reference number %s", bookings.size(), carrierId, carrierReferenceNumber));
		}
	}
	
	public Optional<Booking> getBooking(Optional<String> carrierId, Optional<String> submitterId, Input input) throws Exception {

		Optional<String> bookingId = input.getBookingId();

		if (bookingId.isPresent()) {
			return bookingDao.findOne(bookingId.get());
		}
		else if (BookingAction.CARRIER_ACTIONS.contains(input.getAction())) {
			Optional<String> carrierReferenceNumber = input.getCarrierReferenceNumber();
			if (carrierId.isPresent() && carrierReferenceNumber.isPresent()) {
				return findByCarrierIdAndCarrierReferenceNumber(carrierId.get(), carrierReferenceNumber.get());
			}
			else {
				return Optional.empty();
			}
		}
		else {
			Optional<String> shipmentId = input.getShipmentId();
			if (submitterId.isPresent() && shipmentId.isPresent()) {
				return findBySubmitterIdAndShipmentId(shipmentId.get(), submitterId.get());
			}
			else {
				return Optional.empty();
			}
		}
	}
	
}
