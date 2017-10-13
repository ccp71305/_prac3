package com.inttra.mercury.cam.bookingnotice.service;

import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeSubmitResponse;

import javax.inject.Inject;
import java.util.List;
import java.util.UUID;

@Singleton
public class BookingNoticeService {

    @Inject
    public BookingNoticeService() {
    }

    public BookingNoticeSubmitResponse submitBookings(List<BookingNotice> bookingNotices, final User user) {
        BookingNoticeSubmitResponse response = new BookingNoticeSubmitResponse();
        response.setTrackingId(UUID.randomUUID().toString());
        response.setMessage("Request Validated and Accepted.");
        return response;
    }
}
