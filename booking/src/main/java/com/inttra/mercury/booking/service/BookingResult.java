package com.inttra.mercury.booking.service;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import javax.validation.ConstraintViolation;

import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.Input;
import com.inttra.mercury.util.CollectionSupport;

public class BookingResult {

	private Booking booking;
	
	private List<BookingDetail> details;
	
	private BookingDisposition disposition;
	
	private Set<ConstraintViolation<Input>> errors;
	
	public BookingResult() {
		this(null, Collections.emptyList(), BookingDisposition.IGNORED);
	}
	
	public BookingResult(Booking booking, BookingDetail detail) {
		this(booking, CollectionSupport.list(detail), BookingDisposition.APPLIED);
	}
	
	public BookingResult(Booking booking, List<BookingDetail> details) {
		this(booking, details, BookingDisposition.APPLIED);
	}
	
	public BookingResult(Booking booking, List<BookingDetail> details, BookingDisposition disposition) {
		this.booking = booking;
		this.details = details;
		this.disposition = disposition;
	}
	
	public BookingResult(Set<ConstraintViolation<Input>> errors) {
		this.errors = errors;
		this.disposition = BookingDisposition.REJECTED;
	}
	
	public Booking getBooking() {
		return booking;
	}
	
	public List<BookingDetail> getBookingDetails() {
		return details;
	}

	public BookingDisposition getDisposition() {
		return disposition;
	}
	
	public Set<ConstraintViolation<Input>> getErrors() {
		return errors;
	}
}
