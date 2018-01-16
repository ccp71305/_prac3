package com.inttra.mercury.cam.bookingnotice.service;

import com.google.inject.Inject;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.core.service.ContainerTypeService;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static com.inttra.mercury.cam.bookingnotice.service.BookingAllocationStateType.Confirmed;

public class ExternalConfirmRequestBookingAllocationRule extends AbstractActivatingStateBookingAllocationRule {
    @Inject
    public ExternalConfirmRequestBookingAllocationRule(ContainerTypeService containerTypeService) {
        super(containerTypeService);
    }

    @Override
    public Optional<BookingAllocation> getBookingAllocation(List<BookingNotice> bookingNotices) {
        Optional<BookingNotice> bookingNotice = bookingNotices.stream()
                .filter(this::isExternalSource)
                .filter(this::isConfirm)
                .findFirst();

        if (bookingNotice.isPresent()) {
            return bookingNotices.stream()
                    .filter(this::isExternalSource)
                    .filter(this::isRequest)
                    .filter(bkNotice -> Objects.nonNull(bkNotice.getAllocationId()))
                    .findFirst()
                    .map(bNotice -> new BookingAllocation(super.calculateTotalTEU(bNotice.getContainers()), Confirmed));
        }
        return Optional.empty();
    }
}
