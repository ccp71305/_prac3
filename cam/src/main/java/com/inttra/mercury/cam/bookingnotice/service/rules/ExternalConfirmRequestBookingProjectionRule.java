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
                .filter(BookingNotice::isValid)
                .filter(this::isExternalSource)
                .filter(this::isConfirm)
                .findFirst();

        if (bookingNotice.isPresent()) {
            return bookingNotices.stream()
                    .filter(BookingNotice::isValid)
                    .filter(this::isExternalSource)
                    .filter(this::isRequest)
                    .filter(bookingNoticeRequest -> Objects.nonNull(bookingNoticeRequest.getAllocationRefs()) || Objects.nonNull(bookingNoticeRequest.getSupplyId()))
                    .findFirst()
                    .map(bookingNoticeRequest -> new BookingProjection(super.calculateTotalTEU(bookingNoticeRequest.getContainers()), Confirmed));
        }
        return Optional.empty();
    }
}
