package com.inttra.mercury.cam.bookingnotice.service;

import com.google.inject.Inject;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.core.service.ContainerTypeService;

import java.util.List;
import java.util.Optional;

import static com.inttra.mercury.cam.bookingnotice.service.BookingAllocationStateType.Confirmed;

public class ExternalConfirmAmendBookingAllocationRule extends AbstractActivatingStateBookingAllocationRule {
    @Inject
    public ExternalConfirmAmendBookingAllocationRule(ContainerTypeService containerTypeService) {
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
                    .filter(this::isAmend)
                    .max((x1, x2) -> x1.getCreatedDateTimeUTC().compareTo(x2.getCreatedDateTimeUTC()))
                    .map(bNotice -> new BookingAllocation(super.calculateTotalTEU(bNotice.getContainers()), Confirmed));
        }
        return Optional.empty();
    }
}
