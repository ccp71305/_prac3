package com.inttra.mercury.cam.bookingnotice.service.rules;

import com.google.inject.Inject;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingProjection;
import com.inttra.mercury.cam.core.service.external.ContainerTypeServiceClient;
import lombok.extern.slf4j.Slf4j;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static com.inttra.mercury.cam.bookingnotice.service.BookingAllocationStateType.Confirmed;

@Slf4j
public class INTTRAConfirmBookingProjectionRule extends AbstractActivatingStateBookingProjectionRule {
    @Inject
    public INTTRAConfirmBookingProjectionRule(ContainerTypeServiceClient containerTypeService) {
        super(containerTypeService);
    }

    @Override
    public Optional<BookingProjection> getBookingProjection(List<BookingNotice> bookingNotices) {
        return bookingNotices.stream()
                .filter(BookingNotice::isValid)
                .filter(this::isINTTRASource)
                .filter(this::isConfirm)
                .max(Comparator.comparing(BookingNotice::getCreatedDateTimeUTC))
                .flatMap(this::createBookingAllocation);
    }

    public Optional<BookingProjection> createBookingAllocation(BookingNotice bookingNotice) {
        try {
            int teu = calculateTotalTEU(bookingNotice.getContainers());
            return Optional.of(new BookingProjection(teu, Confirmed));
        } catch (Exception ex) {
            log.error("Error in Container TEU calculation -", ex);
        }
        return Optional.empty();
    }
}
