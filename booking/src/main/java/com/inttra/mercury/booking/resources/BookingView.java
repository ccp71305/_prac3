package com.inttra.mercury.booking.resources;

import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import java.util.List;

public class BookingView {

    private Booking booking;

    private List<BookingDetail> details;

    public BookingView() {
        super();
    }

    public BookingView(Booking booking, List<BookingDetail> details) {
        this.booking = booking;
        this.details = details;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking b) {
        this.booking = b;
    }

    public List<BookingDetail> getDetails() {
        return details;
    }

    public void setDetails(List<BookingDetail> details) {
        this.details = details;
    }
}
