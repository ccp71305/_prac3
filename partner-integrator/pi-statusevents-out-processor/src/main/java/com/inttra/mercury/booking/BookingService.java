package com.inttra.mercury.booking;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.inttra.mercury.booking.model.Booking;

import java.util.Optional;

public interface BookingService {

    Optional<Booking> getBookingByInttraReference(String inttraRef) throws JsonProcessingException;
}
