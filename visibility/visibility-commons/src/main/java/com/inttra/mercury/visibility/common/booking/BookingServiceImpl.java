package com.inttra.mercury.visibility.common.booking;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.model.Booking;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

@Slf4j
@Singleton
public class BookingServiceImpl implements BookingService {
    private final BookingDao bookingDao;

    @Inject
    public BookingServiceImpl(BookingDao bookingDao) {
        this.bookingDao = bookingDao;
    }

    @Override
    public Optional<Booking> getBookingByInttraRef(String inttraRef) {
        return bookingDao.findBookingByInttraReference(inttraRef);
    }
}
