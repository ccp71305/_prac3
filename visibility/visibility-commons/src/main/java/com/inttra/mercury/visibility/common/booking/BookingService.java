package com.inttra.mercury.visibility.common.booking;

import com.google.inject.ImplementedBy;
import com.inttra.mercury.visibility.common.model.booking.BookingDetail;

import java.util.List;
import java.util.Optional;

@ImplementedBy(BookingServiceImpl.class)
public interface BookingService {
    Optional<List<BookingDetail>> getBookingByInttraRef(String inttraRef);
}
