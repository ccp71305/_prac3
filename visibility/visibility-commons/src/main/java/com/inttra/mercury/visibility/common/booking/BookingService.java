package com.inttra.mercury.visibility.common.booking;

import com.google.inject.ImplementedBy;
import com.inttra.mercury.booking.model.Booking;

import java.util.Optional;

@ImplementedBy(BookingServiceImpl.class)
public interface BookingService {
    Optional<Booking> getBookingByInttraRef(String inttraRef);
}
