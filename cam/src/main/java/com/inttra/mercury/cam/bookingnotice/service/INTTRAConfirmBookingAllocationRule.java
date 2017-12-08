package com.inttra.mercury.cam.bookingnotice.service;

import com.google.inject.Inject;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.core.service.ContainerTypeService;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;

import static com.inttra.mercury.cam.bookingnotice.service.BookingAllocationStateType.Confirmed;

@Slf4j
public class INTTRAConfirmBookingAllocationRule extends AbstractActivatingStateBookingAllocationRule {
    @Inject
    public INTTRAConfirmBookingAllocationRule(ContainerTypeService containerTypeService) {
        super(containerTypeService);
    }

    @Override
    public Optional<BookingAllocation> getBookingAllocation(List<BookingNotice> bookingNotices) {
        return bookingNotices.stream()
                .filter(this::isINTTRASource)
                .filter(this::isConfirm)
                .max((x1, x2) -> x1.getCreatedDateTimeUTC().compareTo(x2.getCreatedDateTimeUTC()))
                .flatMap(bookingNotice -> createBookingAllocation(bookingNotice));
    }

    public Optional<BookingAllocation> createBookingAllocation(BookingNotice bookingNotice) {
        try {
            double teu = super.calculateTotalTEU(bookingNotice.getContainers());
            return Optional.of(new BookingAllocation(teu, Confirmed));
        } catch (Exception ex) {
            log.error("Error in Container TEU calculation -", ex);
        }
        return Optional.empty();
    }
}
