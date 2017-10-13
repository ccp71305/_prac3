package com.inttra.mercury.cam.bookingNotice.service;

import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.bookingNotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingNotice.model.BookingNoticeSubmitResponse;

import javax.inject.Inject;
import java.util.List;
import java.util.UUID;

@Singleton
public class BookingNoticeService {
    @Inject
    public BookingNoticeService() {
    }

    public BookingNoticeSubmitResponse submitBookings(List<BookingNotice> bkNotices, final User user) {
        BookingNoticeSubmitResponse response = new BookingNoticeSubmitResponse();
        response.setTrackingId(UUID.randomUUID().toString());
        response.setMessage("Request Validated and Accepted.");
        return response;
    }
}
