package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;

import java.util.List;
import java.util.Optional;

@FunctionalInterface
public interface BookingAllocationRule {
    Optional<BookingAllocation> getBookingAllocation(List<BookingNotice> bookingNotices);
}