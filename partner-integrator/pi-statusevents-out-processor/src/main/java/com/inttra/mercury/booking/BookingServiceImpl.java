package com.inttra.mercury.booking;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import java.util.List;
import java.util.Optional;

@Slf4j
@Singleton
public class BookingServiceImpl implements  BookingService {

    private static final String BOOKING_SERVICE_KEY = "booking-service";
    private final ServiceDefinition bookingServiceDefinition;
    private final NetworkServiceClient client;


    @Inject
    public BookingServiceImpl(@Named(BOOKING_SERVICE_KEY) final ServiceDefinition bookingServiceDefinition,
                              final NetworkServiceClient client) {
        this.bookingServiceDefinition = bookingServiceDefinition;
        this.client = client;

    }

    public Optional<Booking> getBookingByInttraReference(String inttraRef) {
        if (StringUtils.isNotBlank(inttraRef)) {
            Optional<List<BookingDetail>> bookingDetailList =
                    client.get(bookingServiceDefinition.getUri() + "/" + inttraRef,
                            new MultivaluedHashMap<>(), new GenericType<List<BookingDetail>>() {
                            });
            if (bookingDetailList.isPresent()) {
                return Optional.of(new Booking(bookingDetailList.get()));
            }

        }
        return Optional.empty();
    }
}
