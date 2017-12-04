package com.inttra.mercury.cam.bookingnotice.service;

import com.google.inject.Inject;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.core.service.ContainerTypeService;

import java.util.List;
import java.util.Optional;

import static com.inttra.mercury.cam.bookingnotice.service.BookingAllocationStateType.Confirmed;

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
                .map(bNotice -> new BookingAllocation(super.calculateTotalTEU(bNotice.getContainers()), Confirmed));
    }

}
