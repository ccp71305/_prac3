package com.inttra.mercury.bkfeed.dao;

import com.inttra.mercury.booking.model.BookingDetail;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Inject;

@Slf4j
public class BookingLocator {

    private BookingDao bookingDao;

    @Inject
    public BookingLocator(BookingDao bookingDao) {
        this.bookingDao = bookingDao;
    }

    public String getBookingId(String inttraReference) {
        return bookingDao.findBookingId(inttraReference);
    }

    public BookingDetail getLastestVersion(String inttraReferenceNumber) {
        return bookingDao.findLatestVersion(inttraReferenceNumber);
    }
}
