package com.inttra.mercury.cam.bookingnotice.service.rules;

import com.google.inject.Inject;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingProjection;
import com.inttra.mercury.cam.core.service.external.ContainerTypeServiceClient;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static com.inttra.mercury.cam.bookingnotice.service.BookingAllocationStateType.Confirmed;

public class ExternalConfirmRequestBookingProjectionRule extends AbstractActivatingStateBookingProjectionRule {
    @Inject
    public ExternalConfirmRequestBookingProjectionRule(ContainerTypeServiceClient containerTypeService) {
        super(containerTypeService);
    }

    @Override
    public Optional<BookingProjection> getBookingProjection(List<BookingNotice> bookingNotices) {
        Optional<BookingNotice> bookingNotice = bookingNotices.stream()
                .filter(this::isExternalSource)
                .filter(this::isConfirm)
                .findFirst();

        if (bookingNotice.isPresent()) {
            return bookingNotices.stream()
                    .filter(this::isExternalSource)
                    .filter(this::isRequest)
                    .filter(bkNotice -> Objects.nonNull(bkNotice.getAllocationId()) || Objects.nonNull(bkNotice.getSupplyId()))
                    .findFirst()
                    .map(bNotice -> new BookingProjection(super.calculateTotalTEU(bNotice.getContainers()), Confirmed));
        }
        return Optional.empty();
    }
}
