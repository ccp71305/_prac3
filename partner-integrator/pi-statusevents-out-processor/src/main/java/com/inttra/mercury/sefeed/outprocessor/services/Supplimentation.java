package com.inttra.mercury.sefeed.outprocessor.services;

import com.google.inject.Inject;
import com.inttra.mercury.sefeed.outprocessor.dao.BookingDao;

public class Supplimentation {

    private BookingDao bookingDao;

    @Inject
    public Supplimentation(BookingDao bookingDao) {
        this.bookingDao = bookingDao;
    }
}
