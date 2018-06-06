package com.inttra.mercury.cam.bookingnotice.service.rules;

import com.google.inject.Inject;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingProjection;
import com.inttra.mercury.cam.core.service.external.ContainerTypeServiceClient;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static com.inttra.mercury.cam.bookingnotice.service.BookingAllocationStateType.Confirmed;

public class ExternalConfirmAmendBookingProjectionRule extends AbstractActivatingStateBookingProjectionRule {
    @Inject
    public ExternalConfirmAmendBookingProjectionRule(ContainerTypeServiceClient containerTypeService) {
        super(containerTypeService);
    }

    @Override
    public Optional<BookingProjection> getBookingProjection(List<BookingNotice> bookingNotices) {
        Optional<BookingNotice> bookingNoticeConfirm = bookingNotices.stream()
                .filter(BookingNotice::isValid)
                .filter(this::isExternalSource)
                .filter(this::isConfirm)
                .max(Comparator.comparing(BookingNotice::getCreatedDateTimeUTC));

        if (bookingNoticeConfirm.isPresent()) {
            return bookingNotices.stream()
                    .filter(BookingNotice::isValid)
                    .filter(this::isExternalSource)
                    .filter(this::isAmend)
                    .filter(bookingNoticeAmend ->  (bookingNoticeAmend.getCreatedDateTimeUTC().isBefore(bookingNoticeConfirm.get().getCreatedDateTimeUTC()) ||
                                         bookingNoticeAmend.getCreatedDateTimeUTC().isEqual(bookingNoticeConfirm.get().getCreatedDateTimeUTC())))
                    .max(Comparator.comparing(BookingNotice::getCreatedDateTimeUTC))
                    .map(amend -> new BookingProjection(calculateTotalTEU(amend.getContainers()), Confirmed));
        }
        return Optional.empty();
    }
}
