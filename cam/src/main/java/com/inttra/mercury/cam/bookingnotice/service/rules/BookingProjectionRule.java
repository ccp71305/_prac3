package com.inttra.mercury.cam.bookingnotice.service.rules;

import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingProjection;

import java.util.List;
import java.util.Optional;

@FunctionalInterface
public interface BookingProjectionRule {
    Optional<BookingProjection> getBookingProjection(List<BookingNotice> bookingNotices);
}