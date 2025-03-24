package com.inttra.mercury.bl.service.booking;

import com.google.inject.Singleton;
import com.inttra.mercury.bl.service.booking.model.BookingDetail;
import com.inttra.mercury.bl.service.booking.model.BookingForBillOfLading;
import com.inttra.mercury.bl.service.booking.model.BookingState;
import com.inttra.mercury.client.ServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.ws.rs.core.GenericType;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Singleton
public class BookingService {
    private final ServiceDefinition serviceDefinition;
    private final ServiceClient client;

    @Inject
    public BookingService(@Named("booking4bl")ServiceDefinition serviceDefinition, ServiceClient client) {
        this.serviceDefinition = serviceDefinition;
        this.client = client;
    }

    public Optional<BookingForBillOfLading> getBooking4BillOfLading(String carrierScac, String blNumber, BookingState state) {

        try {
            log.info("Calling Booking Service to get SI information for Carrier Scac# {} and BL# {} and state {}", carrierScac,  blNumber, state.name());
            List<BookingDetail> bookingDetailList = client.get(String.format("%s?carrierscac=%s&billofladingnumber=%s&bookingstate=%s", serviceDefinition.getUri(), carrierScac, blNumber, state.name()),
                    null,
                            new GenericType<List<BookingDetail>>(){}).orElse(Collections.emptyList());
            return Optional.of(BookingForBillOfLading.builder().bookingDetailList(bookingDetailList).build());
        }
        catch (Exception e) {
            log.error("Exception occurred while calling Shipping Instruction Service to get SI information for CarrierScac# {} and BL# {} and State {}", carrierScac,  blNumber, state.name(), e);
        }
        return Optional.empty();
    }
}
