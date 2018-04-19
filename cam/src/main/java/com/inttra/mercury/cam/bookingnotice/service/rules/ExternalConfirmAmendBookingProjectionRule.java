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
        Optional<BookingNotice> bookingNotice = bookingNotices.stream()
                .filter(this::isExternalSource)
                .filter(this::isConfirm)
                .max(Comparator.comparing(BookingNotice::getCreatedDateTimeUTC));

        if (bookingNotice.isPresent()) {
            return bookingNotices.stream()
                    .filter(this::isExternalSource)
                    .filter(this::isAmend)
                    .filter(bNotice ->  (bNotice.getCreatedDateTimeUTC().isBefore(bookingNotice.get().getCreatedDateTimeUTC()) ||
                                         bNotice.getCreatedDateTimeUTC().isEqual(bookingNotice.get().getCreatedDateTimeUTC())))
                    .max(Comparator.comparing(BookingNotice::getCreatedDateTimeUTC))
                    .map(bNotice -> new BookingProjection(calculateTotalTEU(bNotice.getContainers()), Confirmed));
        }
        return Optional.empty();
    }
}
