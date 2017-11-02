package com.inttra.mercury.booking.resources;

import java.util.List;

import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;

public class BookingView {

	private Booking b;
	
	private List<BookingDetail> details;
	
	public BookingView() {
		super();
	}
	
	public BookingView(Booking b, List<BookingDetail> details) {
		this.b = b;
		this.details = details;
	}

	public Booking getB() {
		return b;
	}

	public void setB(Booking b) {
		this.b = b;
	}

	public List<BookingDetail> getDetails() {
		return details;
	}

	public void setDetails(List<BookingDetail> details) {
		this.details = details;
	}

}
