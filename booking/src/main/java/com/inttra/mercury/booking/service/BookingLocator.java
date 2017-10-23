package com.inttra.mercury.booking.service;

import java.util.Optional;

import com.inttra.mercury.booking.dao.BookingDao;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.Input;

/**
 * Examine received input and determine the Booking object, if any, associated with it.
 */
public class BookingLocator {

	private PlatformService ps;
	
	private BookingDao bd;
	
	public BookingLocator(PlatformService ps, BookingDao bd) {
		this.ps = ps;
		this.bd = bd;
	}
	
	public Optional<Booking> getBooking(Input i) {
		return Optional.empty();
	}
	
}
