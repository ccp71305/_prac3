package com.inttra.mercury.visibility.common.booking;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.model.booking.BookingDetail;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import jakarta.ws.rs.core.GenericType;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;

@Slf4j
@Singleton
public class BookingServiceImpl implements BookingService {
    private static final String BOOKING_SERVICE_KEY = "booking";
    private final NetworkServiceClient client;
    private final ServiceDefinition bookingsServiceDefinition;

    @Inject
    public BookingServiceImpl(@Named(BOOKING_SERVICE_KEY) ServiceDefinition bookingsServiceDefinition,
                              NetworkServiceClient client) {
        this.client = client;
        this.bookingsServiceDefinition = bookingsServiceDefinition;
    }

    @Override
    public Optional<List<BookingDetail>> getBookingByInttraRef(String inttraRef)
    {
        return client.get(bookingsServiceDefinition.getUri() + "/" + inttraRef,null,new GenericType<List<BookingDetail>>(){});
    }
}
