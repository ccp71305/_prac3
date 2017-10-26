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
	
	private BookingDao bd;
	
	@Inject
	public BookingLocator(BookingDao bd) {
		this.bd = bd;
	}

	public Optional<Booking> findBySubmitterIdAndShipmentId(String submitterId, String shipmentId) throws Exception {
		List<Booking> bs = bd.findBySubmitterIdAndShipmentId(submitterId, shipmentId);
		if (bs.isEmpty()) {
			return Optional.empty();
		}
		else if (bs.size() == 1) {
			return Optional.of(bs.get(0));
		}
		else {
			List<Booking> active = bs.stream().filter(x -> x.calcState().isActive()).collect(Collectors.toList());
			if (active.size() == 1) {
				return Optional.of(active.get(0));
			}
			else {
				throw new IllegalStateException(String.format("Multiple bookings (%d) found for submitter %s, shipment id %s", bs.size(), submitterId, shipmentId));
			}
		}
	}
	
	public Optional<Booking> findByCarrierIdAndCarrierReferenceNumber(String carrierId, String carrierReferenceNumber) throws Exception {
		List<Booking> bs = bd.findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber);
		if (bs.isEmpty()) {
			return Optional.empty();
		}
		else if (bs.size() == 1) {
			return Optional.of(bs.get(0));
		}
		else {
			throw new IllegalStateException(String.format("Multiple bookings (%d) found for carrier %s, carrier reference number %s", bs.size(), carrierId, carrierReferenceNumber));
		}
	}
	
	public Optional<Booking> getBooking(Optional<String> carrierId, Optional<String> submitterId, Input i) throws Exception {

		Optional<String> bookingId = i.getBookingId();

		if (bookingId.isPresent()) {
			return bd.findOne(bookingId.get());
		}
		else if (BookingAction.CARRIER_ACTIONS.contains(i.getAction())) {
			Optional<String> carrierReferenceNumber = i.getCarrierReferenceNumber();
			if (carrierId.isPresent() && carrierReferenceNumber.isPresent()) {
				return findByCarrierIdAndCarrierReferenceNumber(carrierId.get(), carrierReferenceNumber.get());
			}
			else {
				return Optional.empty();
			}
		}
		else {
			Optional<String> shipmentId = i.getShipmentId();
			if (submitterId.isPresent() && shipmentId.isPresent()) {
				return findBySubmitterIdAndShipmentId(shipmentId.get(), submitterId.get());
			}
			else {
				return Optional.empty();
			}
		}
	}
	
}
