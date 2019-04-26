package com.inttra.mercury.bkfeed.service;

import com.google.inject.Inject;
import com.inttra.mercury.bkfeed.dao.BookingDao;
import com.inttra.mercury.booking.model.BookingDetail;

public class BookingPersistanceService {
    private final BookingDao bookingDao;

    @Inject
    public BookingPersistanceService(BookingDao bookingDao) {
        this.bookingDao = bookingDao;
    }

    public void save(BookingDetail bookingDetail) {
        bookingDao.save(bookingDetail);
    }
}
